package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationMapper {
    int insert(Notification notification);

    Notification findById(@Param("notifId") Long notifId);

    List<Notification> findPageByUserId(@Param("userId") Long userId,
                                        @Param("offset") long offset,
                                        @Param("limit") int limit);

    long countByUserId(@Param("userId") Long userId);

    long countUnreadByUserId(@Param("userId") Long userId);

    int markAsRead(@Param("notifId") Long notifId, @Param("userId") Long userId);
}