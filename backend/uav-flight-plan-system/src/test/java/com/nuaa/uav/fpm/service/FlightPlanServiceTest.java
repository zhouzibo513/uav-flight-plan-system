package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.CreateFlightPlanRequest;
import com.nuaa.uav.fpm.dto.ValidateAirspaceResponse;
import com.nuaa.uav.fpm.entity.FlightPlan;
import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.mapper.FlightPlanInsertMapper;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlightPlanServiceTest {

    @Mock
    private FlightPlanInsertMapper flightPlanInsertMapper;

    @Mock
    private PilotMapper pilotMapper;

    @Mock
    private NoFlyZoneService noFlyZoneService;

    @Mock
    private UavService uavService;

    @InjectMocks
    private FlightPlanService flightPlanService;

    @Test
    void createPlan_shouldPersistApprovedPlanWhenAirspaceAllowed() {
        Pilot pilot = new Pilot();
        pilot.setPilotId(11L);
        when(pilotMapper.findByUserId(100L)).thenReturn(pilot);

        ValidateAirspaceResponse response = new ValidateAirspaceResponse();
        response.setAllowed(true);
        response.setConflicts(List.of());
        when(noFlyZoneService.validateAirspace(anyString(), any(BigDecimal.class))).thenReturn(response);
        when(uavService.isUavBoundToUser(100L, 900L)).thenReturn(true);
        when(flightPlanInsertMapper.insert(any(FlightPlan.class), eq("POLYGON((0 0, 1 0, 1 1, 0 0))"))).thenAnswer(invocation -> {
            FlightPlan plan = invocation.getArgument(0);
            plan.setPlanId(1L);
            return 1;
        });

        CreateFlightPlanRequest request = buildRequest();
        Long planId = flightPlanService.createPlan(100L, request);

        assertEquals(1L, planId);

        ArgumentCaptor<FlightPlan> planCaptor = ArgumentCaptor.forClass(FlightPlan.class);
        verify(flightPlanInsertMapper).insert(planCaptor.capture(), eq(request.getFlightArea()));
        FlightPlan plan = planCaptor.getValue();
        assertEquals(Integer.valueOf(1), plan.getStatus());
        assertEquals(Integer.valueOf(0), plan.getAirspaceCheckResult());
        assertNull(plan.getAirspaceRejectReason());
        verify(pilotMapper).incrementCounts(11L, 1, 1, 0, 1);
    }

    @Test
    void createPlan_shouldPersistRejectedPlanWhenAirspaceDenied() {
        Pilot pilot = new Pilot();
        pilot.setPilotId(12L);
        when(pilotMapper.findByUserId(101L)).thenReturn(pilot);

        ValidateAirspaceResponse response = new ValidateAirspaceResponse();
        response.setAllowed(false);
        ValidateAirspaceResponse.ConflictZone conflict = new ValidateAirspaceResponse.ConflictZone();
        conflict.setZoneName("测试禁飞区");
        response.setConflicts(List.of(conflict));
        when(noFlyZoneService.validateAirspace(anyString(), any(BigDecimal.class))).thenReturn(response);
        when(uavService.isUavBoundToUser(101L, 900L)).thenReturn(true);
        when(flightPlanInsertMapper.insert(any(FlightPlan.class), eq("POLYGON((0 0, 1 0, 1 1, 0 0))"))).thenAnswer(invocation -> {
            FlightPlan plan = invocation.getArgument(0);
            plan.setPlanId(1L);
            return 1;
        });

        CreateFlightPlanRequest request = buildRequest();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> flightPlanService.createPlan(101L, request));

        assertEquals("空域校验不通过，飞行计划已驳回：与禁飞区冲突：测试禁飞区", ex.getMessage());

        ArgumentCaptor<FlightPlan> planCaptor = ArgumentCaptor.forClass(FlightPlan.class);
        verify(flightPlanInsertMapper).insert(planCaptor.capture(), eq(request.getFlightArea()));
        FlightPlan plan = planCaptor.getValue();
        assertEquals(Integer.valueOf(3), plan.getStatus());
        assertEquals(Integer.valueOf(1), plan.getAirspaceCheckResult());
        assertEquals("与禁飞区冲突：测试禁飞区", plan.getAirspaceRejectReason());
        verify(pilotMapper).incrementCounts(12L, 1, 0, 0, 1);
    }

    private CreateFlightPlanRequest buildRequest() {
        CreateFlightPlanRequest request = new CreateFlightPlanRequest();
        request.setPlanName("测试计划");
        request.setTaskType(0);
        request.setFlightHeight(BigDecimal.valueOf(120));
        request.setStartTime(LocalDateTime.of(2026, 1, 1, 8, 0));
        request.setEndTime(LocalDateTime.of(2026, 1, 1, 9, 0));
        request.setUavId(900L);
        request.setTaskRemark("remark");
        request.setStatus(1);
        request.setFlightArea("POLYGON((0 0, 1 0, 1 1, 0 0))");
        return request;
    }
}