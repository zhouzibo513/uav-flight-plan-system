package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "修改个人资料请求")
public class UpdateProfileRequest {

    @Schema(description = "真实姓名，最大32个字符")
    @Size(max = 32, message = "真实姓名不能超过32个字符")
    private String realName;

    @Schema(description = "手机号，最大16个字符")
    @Size(max = 16, message = "手机号不能超过16个字符")
    private String phone;

    @Schema(description = "邮箱，最大64个字符")
    @Size(max = 64, message = "邮箱不能超过64个字符")
    private String email;
}