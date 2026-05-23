package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.Role;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoleMapper {

    Role findByRoleCode(String roleCode);

    Role findById(Integer roleId);
}
