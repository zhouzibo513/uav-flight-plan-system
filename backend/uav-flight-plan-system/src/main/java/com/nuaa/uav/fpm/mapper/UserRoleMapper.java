package com.nuaa.uav.fpm.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserRoleMapper {
    int insertIfNotExists(@Param("userId") Long userId, @Param("roleId") Integer roleId);

    // 删除用户所有角色关联
    int deleteByUserId(@Param("userId") Long userId);

    // 直接插入（用于替换现有关联）
    int insert(@Param("userId") Long userId, @Param("roleId") Integer roleId);

    // 更新用户的角色（返回受影响行数）
    int updateRoleByUserId(@Param("userId") Long userId, @Param("roleId") Integer roleId);
}
