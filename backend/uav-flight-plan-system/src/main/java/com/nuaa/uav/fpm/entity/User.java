package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@Schema(description = "用户信息")
public class User {
    @Schema(description = "用户ID", example = "1")
    private Long userId;        // user_id
    
    @Schema(description = "登录账号", example = "admin")
    private String username;    // 登录账号
    
    @Schema(description = "密码（BCrypt加密）", hidden = true)
    private String password;    // 密码（BCrypt加密）

    @Schema(description = "角色编码", example = "OPERATOR")
    private String roleCode;    // role_code
    
    @Schema(description = "真实姓名", example = "张三")
    private String realName;    // real_name 姓名
    
    @Schema(description = "手机号", example = "13800138000")
    private String phone;       // 手机号
    
    @Schema(description = "邮箱", example = "admin@example.com")
    private String email;       // 邮箱
    
    @Schema(description = "头像URL", example = "https://uav-nuaa-2026.oss-cn-shanghai.aliyuncs.com/avatar.jpg")
    private String avatar;      // 头像URL
    
    @Schema(description = "状态：1-正常 0-冻结", example = "1")
    private Integer status;     // 1-正常 0-冻结
    
    @Schema(description = "创建时间", example = "2024-01-01T00:00:00")
    private LocalDateTime createTime;  // create_time
    
    @Schema(description = "最后修改时间", example = "2024-01-01T00:00:00")
    private LocalDateTime updateTime;  // update_time
}
