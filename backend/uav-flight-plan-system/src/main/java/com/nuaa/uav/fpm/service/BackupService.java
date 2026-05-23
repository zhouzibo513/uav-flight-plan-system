package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.entity.BackupRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
@Slf4j
public class BackupService {

    private static final Set<String> EXCLUDED_TABLES = Set.of("backup_record");
    private static final DateTimeFormatter FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 执行全量数据备份，生成 SQL 文件并写入备份记录。
     */
    public BackupRecord backupData() {
        DataSource dataSource = Objects.requireNonNull(jdbcTemplate.getDataSource(), "dataSource must not be null");
        LocalDateTime now = LocalDateTime.now();
        Path backupFile = buildBackupFilePath(now);
        BackupRecord record = new BackupRecord();
        record.setBackupType(0);
        record.setBackupTime(now);
        record.setFilePath(backupFile.toAbsolutePath().toString());
        record.setStatus(1);
        record.setFileSize(0L);

        try (Connection connection = dataSource.getConnection()) {
            String script = buildBackupScript(connection);
            Files.createDirectories(backupFile.getParent());
            Files.writeString(backupFile, script, StandardCharsets.UTF_8);
            record.setFileSize(Files.size(backupFile));
            record.setStatus(0);
            record.setBackupId(insertBackupRecord(record));
            return record;
        } catch (Exception ex) {
            persistFailureRecord(record);
            throw new RuntimeException("数据备份失败: " + ex.getMessage(), ex);
        }
    }

    /**
     * 根据备份记录 ID 恢复数据，并回放备份文件中的 SQL 脚本。
     */
    @Transactional(rollbackFor = Exception.class)
    public BackupRecord restoreData(Long backupId) {
        BackupRecord record = findBackupRecord(backupId);
        if (record == null) {
            throw new IllegalArgumentException("备份记录不存在");
        }

        Path backupFile = Paths.get(record.getFilePath());
        if (!Files.exists(backupFile)) {
            throw new IllegalArgumentException("备份文件不存在");
        }

        try {
            String script = Files.readString(backupFile, StandardCharsets.UTF_8);
            List<String> statements = splitSqlStatements(script);
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");
            try {
                for (String statement : statements) {
                    String trimmed = statement.trim();
                    if (!trimmed.isEmpty()) {
                        jdbcTemplate.execute(trimmed);
                    }
                }
            } finally {
                jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
            }
            return record;
        } catch (IOException ex) {
            throw new RuntimeException("读取备份文件失败: " + ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("数据恢复失败: " + ex.getMessage(), ex);
        }
    }

    /**
     * 按备份 ID 查询备份记录。
     */
    public BackupRecord findBackupRecord(Long backupId) {
        List<BackupRecord> records = jdbcTemplate.query(
                "SELECT backup_id, backup_type, backup_time, file_path, file_size, status FROM backup_record WHERE backup_id = ?",
                new BeanPropertyRowMapper<>(BackupRecord.class),
                backupId);
        return records.isEmpty() ? null : records.get(0);
    }

    /**
     * 将备份记录写入数据库，并返回生成的主键 ID。
     */
    private long insertBackupRecord(BackupRecord record) {
        String sql = "INSERT INTO backup_record (backup_type, backup_time, file_path, file_size, status) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setObject(1, record.getBackupType());
            ps.setTimestamp(2, Timestamp.valueOf(record.getBackupTime()));
            ps.setString(3, record.getFilePath());
            ps.setObject(4, record.getFileSize());
            ps.setObject(5, record.getStatus());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key == null ? 0L : key.longValue();
    }

    /**
     * 在备份失败时尽量落一条失败状态的备份记录，方便排查。
     */
    private void persistFailureRecord(BackupRecord record) {
        try {
            record.setBackupId(insertBackupRecord(record));
        } catch (Exception ex) {
            log.warn("记录失败备份日志失败: {}", ex.getMessage());
        }
    }

    /**
     * 生成本次备份文件的保存路径。
     */
    private Path buildBackupFilePath(LocalDateTime now) {
        String fileName = "backup_" + now.format(FILE_TIME_FORMATTER) + ".sql";
        return Paths.get("backup").resolve(fileName);
    }

    /**
     * 构造备份脚本，包含表清理语句和数据插入语句。
     */
    private String buildBackupScript(Connection connection) throws SQLException {
        StringBuilder builder = new StringBuilder();
        builder.append("SET FOREIGN_KEY_CHECKS = 0;\n");

        for (String tableName : loadTableNames(connection)) {
            builder.append("DELETE FROM `").append(tableName).append("`;\n");
            appendTableData(builder, connection, tableName);
        }

        builder.append("SET FOREIGN_KEY_CHECKS = 1;\n");
        return builder.toString();
    }

    /**
     * 读取当前数据库中的所有表名，并排除不需要备份的表。
     */
    private List<String> loadTableNames(Connection connection) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();
        List<String> tables = new ArrayList<>();
        try (ResultSet resultSet = metaData.getTables(connection.getCatalog(), null, "%", new String[]{"TABLE"})) {
            while (resultSet.next()) {
                String tableName = resultSet.getString("TABLE_NAME");
                if (tableName != null && !EXCLUDED_TABLES.contains(tableName.toLowerCase(Locale.ROOT))) {
                    tables.add(tableName);
                }
            }
        }
        return tables;
    }

    /**
     * 将指定表的数据转换为 INSERT 语句追加到备份脚本中。
     */
    private void appendTableData(StringBuilder builder, Connection connection, String tableName) throws SQLException {
        String query = "SELECT * FROM `" + tableName + "`";
        try (ResultSet resultSet = connection.createStatement().executeQuery(query)) {
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            List<String> columnNames = new ArrayList<>(columnCount);
            for (int i = 1; i <= columnCount; i++) {
                columnNames.add("`" + metaData.getColumnLabel(i) + "`");
            }

            while (resultSet.next()) {
                builder.append("INSERT INTO `").append(tableName).append("` (")
                        .append(String.join(", ", columnNames))
                        .append(") VALUES (");
                for (int i = 1; i <= columnCount; i++) {
                    if (i > 1) {
                        builder.append(", ");
                    }
                    builder.append(toSqlLiteral(resultSet.getObject(i)));
                }
                builder.append(");\n");
            }
        }
    }

    /**
     * 将查询结果中的单个字段值转换为可执行的 SQL 字面量。
     */
    private String toSqlLiteral(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof String str) {
            return "'" + escapeSql(str) + "'";
        }
        if (value instanceof Character ch) {
            return "'" + escapeSql(String.valueOf(ch)) + "'";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof Timestamp ts) {
            return "'" + ts.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")) + "'";
        }
        if (value instanceof java.sql.Date date) {
            return "'" + date.toLocalDate().toString() + "'";
        }
        if (value instanceof java.sql.Time time) {
            return "'" + time.toLocalTime().toString() + "'";
        }
        if (value instanceof LocalDateTime localDateTime) {
            return "'" + localDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")) + "'";
        }
        if (value instanceof byte[] bytes) {
            return "0x" + bytesToHex(bytes);
        }
        return "'" + escapeSql(String.valueOf(value)) + "'";
    }

    /**
     * 转义 SQL 字符串中的特殊字符，避免备份脚本失效。
     */
    private String escapeSql(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("'", "''")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }

    /**
     * 将字节数组转换为十六进制字符串，用于二进制字段导出。
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            hex.append(String.format(Locale.ROOT, "%02x", b));
        }
        return hex.toString();
    }

    /**
     * 按分号切分 SQL 语句，同时保留字符串和标识符中的分号。
     */
    private List<String> splitSqlStatements(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inBacktick = false;

        for (int i = 0; i < script.length(); i++) {
            char ch = script.charAt(i);

            if (ch == '\'' && !inDoubleQuote && !inBacktick) {
                if (inSingleQuote && i + 1 < script.length() && script.charAt(i + 1) == '\'') {
                    current.append(ch).append(script.charAt(i + 1));
                    i++;
                    continue;
                }
                inSingleQuote = !inSingleQuote;
                current.append(ch);
                continue;
            }

            if (ch == '"' && !inSingleQuote && !inBacktick) {
                inDoubleQuote = !inDoubleQuote;
                current.append(ch);
                continue;
            }

            if (ch == '`' && !inSingleQuote && !inDoubleQuote) {
                inBacktick = !inBacktick;
                current.append(ch);
                continue;
            }

            if (ch == ';' && !inSingleQuote && !inDoubleQuote && !inBacktick) {
                String statement = current.toString().trim();
                if (!statement.isEmpty()) {
                    statements.add(statement);
                }
                current.setLength(0);
                continue;
            }

            current.append(ch);
        }

        String tail = current.toString().trim();
        if (!tail.isEmpty()) {
            statements.add(tail);
        }
        return statements;
    }
}