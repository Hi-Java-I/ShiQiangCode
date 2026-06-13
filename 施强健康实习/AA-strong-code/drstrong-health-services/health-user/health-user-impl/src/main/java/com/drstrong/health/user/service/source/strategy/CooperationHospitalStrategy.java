package com.drstrong.health.user.service.source.strategy;

import com.drstrong.health.user.dto.request.source.payload.CooperationHospitalRequest;
import com.drstrong.health.user.service.source.strategy.scan.CooperationHospitalSourceStrategy;
import com.drstrong.health.user.vo.source.ScanQrPayloadResponse;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * @author: wuheng
 * @decription:
 * @date: 2025/4/14 16:47
 */
@Service
public class CooperationHospitalStrategy {

    @Resource
    private CooperationHospitalSourceStrategy cooperationHospitalSourceStrategy;

    public Map<Predicate<CooperationHospitalRequest>, Function<CooperationHospitalRequest, ScanQrPayloadResponse>> getPredicateFunctionMap() {
        Map<Predicate<CooperationHospitalRequest>, Function<CooperationHospitalRequest, ScanQrPayloadResponse>> strategies = new LinkedHashMap<>();
        // 按原条件顺序添加策略（重要！）
        strategies.put(
                CooperationHospitalRequest::isCooperationDoctor,
                req -> cooperationHospitalSourceStrategy.getDoctorInfo(req.getDoctorId(), req.getUcDoctorId())
        );
        strategies.put(
                CooperationHospitalRequest::isCooperationDepartment,
                req -> cooperationHospitalSourceStrategy.getCooperationDepartmentResponse(req.getHospitalId(), req.getDepartmentId())
        );
        strategies.put(
                CooperationHospitalRequest::isCooperationHospital,
                req -> cooperationHospitalSourceStrategy.getCooperationHospitalResponse(req.getHospitalId())
        );
        strategies.put(
                CooperationHospitalRequest::isCooperationDepartmentPage,
                req -> cooperationHospitalSourceStrategy.getCooperationDepartmentPage(req.getCooperationDepartmentPage())
        );
        return strategies;
    }
}
