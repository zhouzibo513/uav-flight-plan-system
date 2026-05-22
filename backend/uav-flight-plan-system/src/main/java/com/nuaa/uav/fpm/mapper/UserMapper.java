package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    
    /**
     * 根据用户名查询用户
     */
    User findByUsername(@Param("username") String username);
    
    /**
     * 插入用户
     */
    int insert(User user);
    
    /**
     * 根据ID查询用户
     */
    User findById(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查询角色代码
     */
    String findRoleCodeByUserId(@Param("userId") Long userId);
    
    /**
     * 更新用户头像
     */
    int updateAvatar(@Param("userId") Long userId, @Param("avatar") String avatar);

    /**
     * 修改个人资料
     */
    int updateProfile(@Param("userId") Long userId,
                      @Param("realName") String realName,
                      @Param("phone") String phone,
                      @Param("email") String email);

    /**
     * 更新用户 role_code 字段
     */
    int updateRoleCode(@Param("userId") Long userId, @Param("roleCode") String roleCode);

    /**
     * 修改用户密码
     */
    int updatePassword(@Param("userId") Long userId, @Param("password") String password);
}
