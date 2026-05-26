package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.dto.UserPageItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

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

    /**
     * 更新用户状态
     */
    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 查询用户分页总数
     */
    long countPageUsers(@Param("username") String username,
                        @Param("role") String role,
                        @Param("status") Integer status);

    /**
     * 分页查询用户列表
     */
    List<UserPageItem> findPageUsers(@Param("username") String username,
                                     @Param("role") String role,
                                     @Param("status") Integer status,
                                     @Param("offset") long offset,
                                     @Param("pageSize") int pageSize);

    /**
     * 查询所有活跃用户（id + 姓名 + 角色），供通知发送选择
     */
    List<Map<String, Object>> findAllSimpleUsers();
}
