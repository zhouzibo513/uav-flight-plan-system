package com.nuaa.uav.fpm.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
public class User {
    private Long userId;        // user_id
    private String username;    // 登录账号
    private String password;    // 密码（BCrypt加密）
    private String realName;    // real_name 姓名
    private String phone;       // 手机号
    private String email;       // 邮箱
    private Integer status;     // 1-正常 0-冻结
    private LocalDateTime createTime;  // create_time
    private LocalDateTime updateTime;  // update_time
}
