package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.entity.NoFlyZone;
import com.nuaa.uav.fpm.mapper.NoFlyZoneMapper;
import com.nuaa.uav.fpm.dto.NoFlyZoneImportResult;
import com.nuaa.uav.fpm.dto.PageResult;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;
import java.math.BigDecimal;
import com.nuaa.uav.fpm.dto.ValidateAirspaceResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NoFlyZoneService {

    @Autowired
    private NoFlyZoneMapper noFlyZoneMapper;

    public Long create(NoFlyZone zone) {
        validateArea(zone.getArea());
        if (zone.getCreateTime() == null) zone.setCreateTime(LocalDateTime.now());
        if (zone.getVersion() == null) zone.setVersion(0);
        int rows = noFlyZoneMapper.insertNoFlyZone(zone);
        if (rows <= 0) throw new RuntimeException("插入禁飞区失败");
        return zone.getZoneId();
    }

    public void update(NoFlyZone zone) {
        if (zone.getZoneId() == null) {
            throw new RuntimeException("更新禁飞区失败：zoneId 不能为空");
        }

        NoFlyZone existing = noFlyZoneMapper.findById(zone.getZoneId());
        if (existing == null) {
            throw new RuntimeException("更新禁飞区失败：记录不存在");
        }

        if (zone.getZoneCode() == null) zone.setZoneCode(existing.getZoneCode());
        if (zone.getZoneName() == null) zone.setZoneName(existing.getZoneName());
        if (zone.getZoneType() == null) zone.setZoneType(existing.getZoneType());
        if (zone.getArea() == null || zone.getArea().isBlank()) {
            zone.setArea(existing.getArea());
        } else {
            validateArea(zone.getArea());
        }
        if (zone.getMinAltitude() == null) zone.setMinAltitude(existing.getMinAltitude());
        if (zone.getMaxAltitude() == null) zone.setMaxAltitude(existing.getMaxAltitude());
        if (zone.getStatus() == null) zone.setStatus(existing.getStatus());
        if (zone.getRemark() == null) zone.setRemark(existing.getRemark());
        if (zone.getCreateBy() == null) zone.setCreateBy(existing.getCreateBy());
        if (zone.getCreateTime() == null) zone.setCreateTime(existing.getCreateTime());
        if (zone.getVersion() == null) zone.setVersion(existing.getVersion());

        zone.setUpdateTime(LocalDateTime.now());
        int rows = noFlyZoneMapper.updateNoFlyZone(zone);
        if (rows <= 0) throw new RuntimeException("更新禁飞区失败或记录不存在");
    }

    public NoFlyZone getById(Long zoneId) {
        return noFlyZoneMapper.findById(zoneId);
    }

    public PageResult<NoFlyZone> pageList(Integer pageNum, Integer pageSize, String zoneCode, String zoneName) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        String safeZoneCode = zoneCode == null ? null : zoneCode.trim();
        String safeZoneName = zoneName == null ? null : zoneName.trim();
        boolean noFilters = (safeZoneCode == null || safeZoneCode.isEmpty())
                && (safeZoneName == null || safeZoneName.isEmpty());
        long total = noFilters
                ? noFlyZoneMapper.countAll()
                : noFlyZoneMapper.countAllWithFilters(safeZoneCode, safeZoneName);
        long offset = (long) (safePageNum - 1) * safePageSize;
        List<NoFlyZone> records = total == 0
                ? java.util.Collections.emptyList()
                : (noFilters
                    ? noFlyZoneMapper.findPage(offset, safePageSize)
                    : noFlyZoneMapper.findPageWithFilters(safeZoneCode, safeZoneName, offset, safePageSize));
        return new PageResult<>(total, safePageNum, safePageSize, records);
    }

    public List<NoFlyZone> listAll() {
        return noFlyZoneMapper.findAll();
    }

    public void deleteById(Long zoneId) {
        int rows = noFlyZoneMapper.deleteById(zoneId);
        if (rows <= 0) throw new RuntimeException("删除禁飞区失败或记录不存在");
    }

    public NoFlyZoneImportResult importFromKmlFiles(MultipartFile controlZoneFile, MultipartFile limitedZoneFile, Long operatorId) {
        if (controlZoneFile == null || controlZoneFile.isEmpty()) {
            throw new RuntimeException("管控区文件不能为空");
        }
        if (limitedZoneFile == null || limitedZoneFile.isEmpty()) {
            throw new RuntimeException("限飞区文件不能为空");
        }

        NoFlyZoneImportResult result = new NoFlyZoneImportResult();
        importSingleKml(controlZoneFile, "管控区", operatorId, result);
        importSingleKml(limitedZoneFile, "限飞区", operatorId, result);
        return result;
    }

    public ValidateAirspaceResponse validateAirspace(String areaWkt, java.math.BigDecimal altitude) {
        if (altitude != null) {
            if (altitude.compareTo(BigDecimal.ZERO) < 0 || altitude.compareTo(new BigDecimal("10000")) > 0) {
                throw new RuntimeException("高度必须在0到10000之间");
            }
        }

        ValidateAirspaceResponse resp = new ValidateAirspaceResponse();
        List<com.nuaa.uav.fpm.entity.NoFlyZone> conflicts = noFlyZoneMapper.findConflicts(areaWkt, altitude);
        if (conflicts == null || conflicts.isEmpty()) {
            resp.setAllowed(true);
            resp.setConflicts(java.util.Collections.emptyList());
            return resp;
        }

        resp.setAllowed(false);
        List<ValidateAirspaceResponse.ConflictZone> cs = new ArrayList<>();
        for (com.nuaa.uav.fpm.entity.NoFlyZone z : conflicts) {
            ValidateAirspaceResponse.ConflictZone cz = new ValidateAirspaceResponse.ConflictZone();
            cz.setZoneId(z.getZoneId());
            cz.setZoneName(z.getZoneName());
            cz.setRemark(z.getRemark());
            cs.add(cz);
        }
        resp.setConflicts(cs);
        return resp;
    }

    private void importSingleKml(MultipartFile file, String sourceLabel, Long operatorId, NoFlyZoneImportResult result) {
        String originalName = file.getOriginalFilename();
        try (InputStream inputStream = file.getInputStream()) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setExpandEntityReferences(false);

            Document document = factory.newDocumentBuilder().parse(inputStream);
            NodeList placemarks = document.getElementsByTagName("Placemark");
            for (int i = 0; i < placemarks.getLength(); i++) {
                Node node = placemarks.item(i);
                if (!(node instanceof Element placemark)) {
                    continue;
                }

                try {
                    String placemarkName = getFirstChildText(placemark, "name");
                    String coordinatesText = getFirstCoordinatesText(placemark);
                    String areaWkt = toPolygonWkt(coordinatesText);

                    NoFlyZone zone = new NoFlyZone();
                    zone.setZoneCode(generateZoneCode());
                    zone.setZoneName(placemarkName == null || placemarkName.isBlank() ? sourceLabel + "-" + (i + 1) : placemarkName.trim());
                    zone.setZoneType(0);
                    zone.setArea(areaWkt);
                    // 尝试从名称中解析限高，例如 "..._限高(120)"，解析到则设置 maxAltitude，minAltitude 默认为 0
                    BigDecimal parsedMax = null;
                    if (placemarkName != null) {
                        Pattern p = Pattern.compile(".*限高\\((\\d+)\\).*?");
                        Matcher m = p.matcher(placemarkName);
                        if (m.find()) {
                            try {
                                parsedMax = BigDecimal.valueOf(Long.parseLong(m.group(1)));
                            } catch (NumberFormatException ignore) {
                                parsedMax = null;
                            }
                        }
                    }
                    if (parsedMax != null) {
                        zone.setMinAltitude(BigDecimal.ZERO);
                        zone.setMaxAltitude(parsedMax);
                    } else {
                        // 未解析到高度时，默认覆盖 0~10000
                        zone.setMinAltitude(BigDecimal.ZERO);
                        zone.setMaxAltitude(new BigDecimal("10000"));
                    }
                    zone.setStatus(1);
                    zone.setRemark("来源类型:" + sourceLabel + "; 来源文件:" + (originalName == null ? "unknown" : originalName));
                    zone.setCreateBy(operatorId);
                    zone.setCreateTime(LocalDateTime.now());
                    // 对于导入的记录，将 updateBy/updateTime 同步为创建者，避免数据库中 update 字段为空
                    zone.setUpdateBy(operatorId);
                    zone.setUpdateTime(zone.getCreateTime());
                    zone.setVersion(0);

                    create(zone);
                    result.addSuccess();
                } catch (RuntimeException ex) {
                    result.addFailure((originalName == null ? "unknown" : originalName) + " 第" + (i + 1) + "个Placemark导入失败: " + ex.getMessage());
                }
            }
        } catch (Exception ex) {
            result.addFailure((originalName == null ? "unknown" : originalName) + " 解析失败: " + ex.getMessage());
        }
    }

    private String getFirstChildText(Element element, String tagName) {
        NodeList nodes = element.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            return null;
        }
        Node node = nodes.item(0);
        return node == null ? null : node.getTextContent();
    }

    private String getFirstCoordinatesText(Element placemark) {
        NodeList polygons = placemark.getElementsByTagName("coordinates");
        if (polygons.getLength() == 0) {
            return null;
        }
        Node node = polygons.item(0);
        return node == null ? null : node.getTextContent();
    }

    private String toPolygonWkt(String coordinatesText) {
        if (coordinatesText == null || coordinatesText.isBlank()) {
            throw new RuntimeException("area不合法");
        }

        String[] tuples = coordinatesText.trim().split("\\s+");
        if (tuples.length < 4) {
            throw new RuntimeException("area不合法");
        }

        List<String> points = new ArrayList<>();
        for (String tuple : tuples) {
            if (tuple == null || tuple.isBlank()) {
                continue;
            }
            String[] parts = tuple.split(",");
            if (parts.length < 2) {
                throw new RuntimeException("area不合法");
            }
            String lon = parts[0].trim();
            String lat = parts[1].trim();
            if (lon.isEmpty() || lat.isEmpty()) {
                throw new RuntimeException("area不合法");
            }
            points.add(lon + " " + lat);
        }

        if (points.size() < 4) {
            throw new RuntimeException("area不合法");
        }

        String firstPoint = normalizePoint(points.get(0));
        String lastPoint = normalizePoint(points.get(points.size() - 1));
        if (!firstPoint.equals(lastPoint)) {
            points.add(firstPoint);
        }

        if (points.size() < 4) {
            throw new RuntimeException("area不合法");
        }

        return "POLYGON ((" + String.join(", ", points) + "))";
    }

    private String generateZoneCode() {
        return "NZ" + UUID.randomUUID().toString().replace("-", "").substring(0, 30).toUpperCase(Locale.ROOT);
    }

    private void validateArea(String area) {
        if (area == null || area.isBlank()) {
            throw new RuntimeException("area不合法");
        }

        String trimmed = area.trim();
        if (!trimmed.regionMatches(true, 0, "POLYGON", 0, "POLYGON".length())) {
            throw new RuntimeException("area不合法");
        }

        int start = trimmed.indexOf("((");
        int end = trimmed.lastIndexOf("))");
        if (start < 0 || end <= start + 2) {
            throw new RuntimeException("area不合法");
        }

        String inner = trimmed.substring(start + 2, end).trim();
        if (inner.isEmpty()) {
            throw new RuntimeException("area不合法");
        }

        String[] points = inner.split("\\s*,\\s*");
        if (points.length < 4) {
            throw new RuntimeException("area不合法");
        }

        String firstPoint = normalizePoint(points[0]);
        String lastPoint = normalizePoint(points[points.length - 1]);
        if (!firstPoint.equals(lastPoint)) {
            throw new RuntimeException("area不合法");
        }
    }

    private String normalizePoint(String point) {
        return point == null ? "" : point.trim().replaceAll("\\s+", " ");
    }
}
