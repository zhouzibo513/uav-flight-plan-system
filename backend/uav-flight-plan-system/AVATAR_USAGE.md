# 用户头像管理功能使用说明

## 功能概述

已完成阿里云OSS集成的用户头像管理功能，支持头像的上传、查看和删除操作。

## 已实现的功能

### 1. 后端API接口

#### 上传头像
- **接口**: `POST /api/avatar/upload`
- **参数**: 
  - `userId`: 用户ID (Long)
  - `file`: 头像文件 (MultipartFile)
- **返回**: 头像URL
- **限制**: 
  - 只能上传图片文件
  - 文件大小不超过5MB
  - 自动删除旧头像

#### 获取头像
- **接口**: `GET /api/avatar/get`
- **参数**: `userId`: 用户ID (Long)
- **返回**: 头像URL（如果没有头像则返回空字符串）

#### 删除头像
- **接口**: `DELETE /api/avatar/delete`
- **参数**: `userId`: 用户ID (Long)
- **返回**: 删除结果

### 2. 数据库变更

已在 `user` 表中添加 `avatar` 字段：
```sql
ALTER TABLE user ADD COLUMN `avatar` varchar(256) DEFAULT NULL COMMENT '头像URL' AFTER `email`;
```

**执行迁移脚本**（如果数据库已存在）：
```bash
mysql -u root -p fpm_uav_system < src/main/resources/db/add_avatar_column.sql
```

或者重新初始化数据库：
```bash
mysql -u root -p < src/main/resources/db/init.sql
```

## 使用示例

### 方式一：通过Swagger UI测试

1. 启动后端服务
2. 访问: http://localhost:8080/swagger-ui.html
3. 找到 "用户头像管理" 模块
4. 测试各个接口

### 方式二：使用cURL命令

#### 上传头像
```bash
curl -X POST "http://localhost:8080/api/avatar/upload" \
  -F "userId=1" \
  -F "file=@/path/to/avatar.jpg"
```

#### 获取头像
```bash
curl -X GET "http://localhost:8080/api/avatar/get?userId=1"
```

#### 删除头像
```bash
curl -X DELETE "http://localhost:8080/api/avatar/delete?userId=1"
```

### 方式三：前端调用示例

```javascript
// 上传头像
async function uploadAvatar(userId, file) {
  const formData = new FormData();
  formData.append('userId', userId);
  formData.append('file', file);
  
  const response = await fetch('/api/avatar/upload', {
    method: 'POST',
    body: formData
  });
  
  const result = await response.json();
  if (result.code === 200) {
    console.log('头像URL:', result.data.avatarUrl);
    return result.data.avatarUrl;
  }
}

// 获取头像
async function getAvatar(userId) {
  const response = await fetch(`/api/avatar/get?userId=${userId}`);
  const result = await response.json();
  if (result.code === 200) {
    return result.data.avatarUrl;
  }
}

// 删除头像
async function deleteAvatar(userId) {
  const response = await fetch(`/api/avatar/delete?userId=${userId}`, {
    method: 'DELETE'
  });
  const result = await response.json();
  return result.code === 200;
}
```

## 文件存储结构

头像文件在OSS中的存储路径：
```
avatar/
  ├── avatar_1_1716000000000.jpg
  ├── avatar_2_1716000001000.png
  └── ...
```

命名规则：`avatar_{userId}_{timestamp}.{extension}`

## 注意事项

1. **首次使用前**需要执行数据库迁移脚本添加avatar字段
2. **确保OSS配置正确**（endpoint、access-key-id、access-key-secret、bucket-name）
3. **头像大小限制**为5MB，超出会上传失败
4. **只允许上传图片**文件（image/*类型）
5. **上传新头像时**会自动删除旧头像文件
6. **删除头像时**会同时删除OSS文件和数据库记录

## OSS配置检查

确保 `application.yml` 中的配置正确：
```yaml
aliyun:
  oss:
    endpoint: oss-cn-shanghai.aliyuncs.com
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    bucket-name: uav-nuaa-2026
    url-prefix: https://uav-nuaa-2026.oss-cn-shanghai.aliyuncs.com/
```

## 常见问题

### Q1: 上传失败提示"只能上传图片文件"
A: 确保上传的文件是图片格式（jpg、png、gif等）

### Q2: 上传失败提示"文件大小不能超过5MB"
A: 压缩图片或选择更小的图片文件

### Q3: 获取头像返回空字符串
A: 该用户尚未设置头像，需要先上传头像

### Q4: OSS连接失败
A: 检查application.yml中的OSS配置是否正确，确认AccessKey有效且Bucket存在
