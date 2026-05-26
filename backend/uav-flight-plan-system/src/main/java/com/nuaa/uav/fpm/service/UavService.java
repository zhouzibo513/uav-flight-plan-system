package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.CreateUavRequest;
import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.entity.Uav;
import com.nuaa.uav.fpm.entity.UavPilot;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import com.nuaa.uav.fpm.mapper.UavMapper;
import com.nuaa.uav.fpm.mapper.UavPilotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class UavService {
    @Autowired
    private UavMapper uavMapper;

    @Autowired
    private UavPilotMapper uavPilotMapper;

    @Autowired
    private PilotMapper pilotMapper;

    @Transactional
    public Long createUavAndBindToCurrentUser(Long userId, CreateUavRequest request) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        if (request == null) {
            throw new RuntimeException("请求不能为空");
        }
        if (request.getUavCode() == null || request.getUavCode().isBlank()) {
            throw new RuntimeException("无人机编号不能为空");
        }
        if (request.getModel() == null || request.getModel().isBlank()) {
            throw new RuntimeException("型号不能为空");
        }

        String uavCode = request.getUavCode().trim();
        String model = request.getModel().trim();

        Uav existing = uavMapper.findByCode(uavCode);
        if (existing != null) {
            throw new RuntimeException("无人机编号已存在");
        }

        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            throw new RuntimeException("当前用户未绑定驾驶员档案，无法关联无人机");
        }

        Uav uav = new Uav();
        uav.setUavCode(uavCode);
        uav.setModel(model);
        if (request.getStatus() != null) {
            uav.setStatus(request.getStatus());
        } else {
            uav.setStatus(1);
        }
        uav.setLastInspectDate(request.getLastInspectDate());
        uav.setCreateTime(LocalDateTime.now());

        int uavRows = uavMapper.insert(uav);
        if (uavRows <= 0 || uav.getUavId() == null) {
            throw new RuntimeException("新增无人机失败");
        }

        UavPilot uavPilot = new UavPilot();
        uavPilot.setUavId(uav.getUavId());
        uavPilot.setPilotId(pilot.getPilotId());
        uavPilot.setCreateTime(LocalDateTime.now());

        int bindRows = uavPilotMapper.insert(uavPilot);
        if (bindRows <= 0) {
            throw new RuntimeException("绑定无人机失败");
        }

        return uav.getUavId();
    }

    @Transactional
    public void unbindUavFromCurrentUser(Long userId, Long uavId) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        if (uavId == null) {
            throw new RuntimeException("uavId 不能为空");
        }

        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            throw new RuntimeException("当前用户未绑定驾驶员档案，无法解除绑定");
        }

        int rows = uavPilotMapper.deleteByUavIdAndPilotId(uavId, pilot.getPilotId());
        if (rows <= 0) {
            throw new RuntimeException("解除绑定失败（可能不存在绑定关系）");
        }
    }

    /**
     * 列出当前用户绑定的无人机列表（如果用户为驾驶员）
     * @param userId 当前登录用户ID
     * @return 绑定的无人机列表（可能为空）
     */
    public List<Uav> listUavsBoundToUser(Long userId) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }

        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            return Collections.emptyList();
        }

        var binds = uavPilotMapper.findByPilotId(pilot.getPilotId());
        if (binds == null || binds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Uav> result = new ArrayList<>();
        for (var bind : binds) {
            Uav uav = uavMapper.findById(bind.getUavId());
            if (uav != null) result.add(uav);
        }
        return result;
    }

    /**
     * 检查给定用户是否绑定了指定的无人机
     * @param userId 用户ID
     * @param uavId 无人机ID
     * @return 绑定返回 true，否则 false
     */
    public boolean isUavBoundToUser(Long userId, Long uavId) {
        if (userId == null || uavId == null) return false;
        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) return false;
        var binds = uavPilotMapper.findByPilotId(pilot.getPilotId());
        if (binds == null || binds.isEmpty()) return false;
        for (var b : binds) {
            if (b.getUavId() != null && b.getUavId().equals(uavId)) return true;
        }
        return false;
    }
}