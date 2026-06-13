package com.drstrong.health.user.service.source.strategy.scan;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.cooperationhospital.CooperationHospitalInfoDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.dto.request.source.payload.CooperationHospitalRequest;
import com.drstrong.health.user.remote.DoctorRemotePlus;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.source.strategy.CooperationHospitalStrategy;
import com.drstrong.health.user.service.source.strategy.SourceStrategy;
import com.drstrong.health.user.vo.cooperationhospital.CooperateionDeparmentVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.source.ScanQrPayloadResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;


/**
 * 合作医院跳转
 * @author wuheng
 */
@Slf4j
@Component("CooperationHospitalSourceStrategy")
public class CooperationHospitalSourceStrategy implements SourceStrategy {

    @Resource
    private DoctorRemotePlus doctorRemotePlus;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private CooperationHospitalStrategy cooperationHospitalStrategy;

    @Value("${cooperation.department.page.config}")
    private String cooperationDepartmentPageConfig;

    @Value("${doctor.img-url}")
    private String doctorUrl;

    @Value("${cooperation.hospital.default.logo}")
    private String coopHospitalDefaultLogo;

    @Override
    public Object execute(SourceCommonRequest sourceCommonRequest) {
        validateParams(sourceCommonRequest.getPayload());
        CooperationHospitalRequest cooperationHospitalRequest = JSON.parseObject(sourceCommonRequest.getPayload(), CooperationHospitalRequest.class);
        // 组装结果
        return handleCooperation(cooperationHospitalRequest);
    }

    public Object handleCooperation(CooperationHospitalRequest request) {
        // 使用LinkedHashMap保持条件判断顺序
        Map<Predicate<CooperationHospitalRequest>, Function<CooperationHospitalRequest, ScanQrPayloadResponse>> strategies = cooperationHospitalStrategy.getPredicateFunctionMap();
        return strategies.entrySet().stream()
                .filter(entry -> entry.getKey().test(request))
                .findFirst()
                .map(entry -> entry.getValue().apply(request))
                .orElse(null);
    }

    public ScanQrPayloadResponse getCooperationDepartmentResponse(Long hospitalId, Long departmentId) {
        CooperationHospitalInfoDTO cooperationDepartment = doctorRemotePlus.getCooperationDepartmentByHospitalIdAndDepartId(hospitalId, departmentId);
        AssertUtils.notNull(cooperationDepartment, "合作科室信息不存在");
        ScanQrPayloadResponse scanQrPayloadResponse = new ScanQrPayloadResponse();
        scanQrPayloadResponse.setHospitalName(cooperationDepartment.getHospitalName());
        scanQrPayloadResponse.setDepartmentName(cooperationDepartment.getDepartmentName());
        scanQrPayloadResponse.setHeadUrl(getHospitalLogoOrDefaultLogo(cooperationDepartment.getHospitalLogo()));
        return scanQrPayloadResponse;
    }

    public String getHospitalLogoOrDefaultLogo(String hospitalLogo) {
        return StringUtils.isNotEmpty(hospitalLogo) ?  hospitalLogo : coopHospitalDefaultLogo;

    }

    public ScanQrPayloadResponse getCooperationHospitalResponse(Long hospitalId) {
        // 1. 数据库查询医院信息
        CooperationHospitalInfoDTO cooperationHospital = doctorRemotePlus.getCooperationHospitalByHospitalId(hospitalId);
        AssertUtils.notNull(cooperationHospital, "合作医院信息不存在");

        // 2. 初始化返回对象
        ScanQrPayloadResponse scanQrPayloadResponse = new ScanQrPayloadResponse();
        scanQrPayloadResponse.setHospitalName(cooperationHospital.getHospitalName());
        scanQrPayloadResponse.setHeadUrl(getHospitalLogoOrDefaultLogo(cooperationHospital.getHospitalLogo()));

        // 3. 调用方法，检查是否有 Apollo 配置并覆盖
        enrichWithApolloConfig(scanQrPayloadResponse);

        return scanQrPayloadResponse;
    }

    /**
     * 检查 Apollo 配置是否有该医院的定制信息，若有则补充科室名称
     */
    private void enrichWithApolloConfig(ScanQrPayloadResponse scanQrPayloadResponse) {
        List<CooperateionDeparmentVO> cooperateionDeparmentPageList = JSON.parseArray(cooperationDepartmentPageConfig, CooperateionDeparmentVO.class);

        cooperateionDeparmentPageList.stream()
                .filter(vo -> vo.getHospitalName().equals(scanQrPayloadResponse.getHospitalName()))
                .findFirst()
                .ifPresent(vo -> {
                    scanQrPayloadResponse.setDepartmentName(vo.getDepartmentName());
                });
    }



    public ScanQrPayloadResponse getDoctorInfo(Long doctorId, Long ucDoctorId) {
        // 兼容前端传的不同参数
        doctorId = getDoctorIdByUcDoctorId(doctorId, ucDoctorId);
        Result<List<DoctorVO>> result = doctorService.selectByIds(Collections.singletonList(doctorId));
        AssertUtils.notTrue(CollectionUtil.isEmpty(result.getData()), "医生信息不存在");
        ScanQrPayloadResponse scanQrPayloadResponse = new ScanQrPayloadResponse();
        DoctorVO doctorVO = result.getData().get(0);
        BeanUtils.copyProperties(doctorVO, scanQrPayloadResponse);
        scanQrPayloadResponse.setHeadUrl(doctorUrl + doctorVO.getHeadUrl());
        return scanQrPayloadResponse;
    }

    public ScanQrPayloadResponse getCooperationDepartmentPage(String cooperationDepartmentPage) {
        List<CooperateionDeparmentVO> cooperateionDeparmentPageList= JSON.parseArray(cooperationDepartmentPageConfig, CooperateionDeparmentVO.class);
        Map<String, CooperateionDeparmentVO> pageMap = cooperateionDeparmentPageList.stream().collect(Collectors.toMap(CooperateionDeparmentVO::getPage, Function.identity(), (a, b) -> a));
        CooperateionDeparmentVO cooperateionDeparmentVO = pageMap.get(cooperationDepartmentPage);
        AssertUtils.notNull(cooperateionDeparmentVO, "定制合作科室不存在");
        ScanQrPayloadResponse scanQrPayloadResponse = new ScanQrPayloadResponse();
        scanQrPayloadResponse.setHospitalName(cooperateionDeparmentVO.getHospitalName());
        scanQrPayloadResponse.setDepartmentName(cooperateionDeparmentVO.getDepartmentName());
        scanQrPayloadResponse.setHeadUrl(cooperateionDeparmentVO.getHospitalLogo());
        return scanQrPayloadResponse;
    }

    private Long getDoctorIdByUcDoctorId(Long doctorId, Long ucDoctorId) {
        if (Objects.nonNull(ucDoctorId)) {
            doctorId = doctorService.getDoctorIdByUcDoctorId(ucDoctorId);
            AssertUtils.notNull(doctorId, "医生不存在");
        }
        return doctorId;
    }

}