package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.OperationLogPageItem;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.mapper.OperationLogMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OperationLogServiceTest {

    @Mock
    private OperationLogMapper operationLogMapper;

    @InjectMocks
    private OperationLogService operationLogService;

    @Test
    void pageLogs_returnsPageResult() {
        List<OperationLogPageItem> items = new ArrayList<>();
        OperationLogPageItem it = new OperationLogPageItem();
        it.setLogId(1L);
        it.setUserId(2L);
        it.setUsername("alice");
        it.setOperation("USER_LOGIN");
        items.add(it);

        when(operationLogMapper.countPageLogs("USER_LOGIN", "ali")).thenReturn(1L);
        when(operationLogMapper.findPageLogs(0, 10, "USER_LOGIN", "ali")).thenReturn(items);

        PageResult<OperationLogPageItem> res = operationLogService.pageLogs(1, 10, "USER_LOGIN", "ali");

        assertNotNull(res);
        assertEquals(1L, res.getTotal());
        assertEquals(1, res.getRecords().size());
        assertEquals("alice", res.getRecords().get(0).getUsername());
    }

    @Test
    void pageNumLessThan1_usesFirstPage() {
        when(operationLogMapper.countPageLogs(null, null)).thenReturn(0L);
        when(operationLogMapper.findPageLogs(0, 10, null, null)).thenReturn(Collections.emptyList());

        PageResult<OperationLogPageItem> res = operationLogService.pageLogs(0, 10, null, null);

        assertNotNull(res);
        assertEquals(0L, res.getTotal());
        assertTrue(res.getRecords().isEmpty());
        assertEquals(1, res.getPageNum());
    }
}
