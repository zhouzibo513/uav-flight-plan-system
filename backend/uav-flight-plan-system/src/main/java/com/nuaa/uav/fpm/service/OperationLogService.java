package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.OperationLogPageItem;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    public long countLogs(String operation, String username) {
        return operationLogMapper.countPageLogs(operation, username);
    }

    public PageResult<OperationLogPageItem> pageLogs(int pageNum, int pageSize, String operation, String username) {
        int effectivePage = Math.max(1, pageNum);
        int offset = (effectivePage - 1) * pageSize;
        long total = operationLogMapper.countPageLogs(operation, username);
        List<OperationLogPageItem> records = operationLogMapper.findPageLogs(offset, pageSize, operation, username);
        return new PageResult<>(total, effectivePage, pageSize, records);
    }
}
