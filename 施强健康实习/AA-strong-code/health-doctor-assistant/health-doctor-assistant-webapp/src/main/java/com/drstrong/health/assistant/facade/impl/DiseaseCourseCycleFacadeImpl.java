package com.drstrong.health.assistant.facade.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.assistant.cycle.enums.DiseaseCourseCycleBusinessTypeEnum;
import com.drstrong.health.assistant.cycle.msg.StartDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.cycle.msg.StopDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.entity.DiseaseCourseCycleEntity;
import com.drstrong.health.assistant.facade.DiseaseCourseCycleFacade;
import com.drstrong.health.assistant.feign.pro.FinanceFeignPlus;
import com.drstrong.health.assistant.service.DiseaseCourseCycleService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.DiseaseCourseCycleQueryReq;
import com.drstrong.health.common.vo.fullcourseservices.DiseaseCourseCycleResponse;
import com.drstrong.health.finance.model.request.UpdateEffectiveScanDiseaseCourseCycleIdRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/11/12 15:49
 */
@Slf4j
@Component
public class DiseaseCourseCycleFacadeImpl implements DiseaseCourseCycleFacade {

    @Resource
    DiseaseCourseCycleService diseaseCourseCycleService;

    @Resource
    FinanceFeignPlus financeFeignPlus;

    /**
     * 开启全病程周期
     *
     * @param startDiseaseCourseCycleMqMsg 开启全病程周期的消息体
     * @author liuqiuyi
     * @date 2024/11/13 10:50
     */
    @Override
    public void startDiseaseCourseCycle(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg) {
        log.info("开始全病程周期,请求的参数为:{}", JSONUtil.toJsonStr(startDiseaseCourseCycleMqMsg));
        // 1.参数校验
        checkStartDiseaseCourseCycleParam(startDiseaseCourseCycleMqMsg);
        Long diseaseCourseCycleId = diseaseCourseCycleService.startCycleAsLock(startDiseaseCourseCycleMqMsg, startDiseaseCourseCycleMqMsg.getUcDoctorId() + "_" + startDiseaseCourseCycleMqMsg.getUcPatientId());
        if (Objects.isNull(diseaseCourseCycleId)) {
            return;
        }
        // 2.将全病程周期id和医患扫码记录进行关联
        UpdateEffectiveScanDiseaseCourseCycleIdRequest updateEffectiveScanDiseaseCourseCycleIdRequest = UpdateEffectiveScanDiseaseCourseCycleIdRequest.builder()
                .ucDoctorId(startDiseaseCourseCycleMqMsg.getUcDoctorId())
                .ucPatientId(startDiseaseCourseCycleMqMsg.getUcPatientId())
                .diseaseCourseCycleId(diseaseCourseCycleId)
                .diseaseCourseCycleStartTime(LocalDateTimeUtil.of(startDiseaseCourseCycleMqMsg.getBusinessTime()))
                .build();
        financeFeignPlus.updateScanDiseaseCourseCycleId(updateEffectiveScanDiseaseCourseCycleIdRequest);
    }

    /**
     * 停止全病程周期
     *
     * @param stopDiseaseCourseCycleMqMsg 停止全病程周期的参数
     * @author liuqiuyi
     * @date 2024/11/13 15:05
     */
    @Override
    public void stopDiseaseCourseCycle(StopDiseaseCourseCycleMqMsg stopDiseaseCourseCycleMqMsg) {
        log.info("停止全病程周期,请求的参数为:{}", JSONUtil.toJsonStr(stopDiseaseCourseCycleMqMsg));
        diseaseCourseCycleService.stopCycleAsLock(stopDiseaseCourseCycleMqMsg, stopDiseaseCourseCycleMqMsg.getUcDoctorId() + "_" + stopDiseaseCourseCycleMqMsg.getUcPatientId());
    }

    /**
     * 最近一次已闭环(结束)的全病程周期记录
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    @Override
    public DiseaseCourseCycleResponse lastClosedLoopDiseaseCourseCycle(Long ucDoctorId, Long ucPatientId) {
        DiseaseCourseCycleEntity diseaseCourseCycleEntity = diseaseCourseCycleService.queryLastClosedLoopCycle(ucDoctorId, ucPatientId);
        if (ObjectUtil.isNotNull(diseaseCourseCycleEntity)) {
            return BeanUtil.copyProperties(diseaseCourseCycleEntity, DiseaseCourseCycleResponse.class);
        }
        return null;
    }

    /**
     * 查询当前有效的全病程周期
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @author liuqiuyi
     * @date 2024/11/21 14:59
     */
    @Override
    public DiseaseCourseCycleResponse queryEffectiveCycle(Long ucDoctorId, Long ucPatientId) {
        Assert.isTrue(Objects.nonNull(ucDoctorId) && Objects.nonNull(ucPatientId), () -> new BusinessException("请求参数不能为空"));
        log.info("查询医患有效的全病程周期，ucDoctorId：{}，ucPatientId：{}", ucDoctorId, ucPatientId);
        DiseaseCourseCycleEntity diseaseCourseCycleEntity = diseaseCourseCycleService.queryEffectiveCycle(ucPatientId, ucDoctorId);
        if (Objects.isNull(diseaseCourseCycleEntity)) {
            return null;
        }
        return BeanUtil.copyProperties(diseaseCourseCycleEntity, DiseaseCourseCycleResponse.class);
    }

    /**
     * 查询指定时间的全病程周期
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param specifyTime
     * @author liuqiuyi
     * @date 2024/11/21 16:00
     */
    @Override
    public DiseaseCourseCycleResponse querySpecifyTimeCycle(Long ucDoctorId, Long ucPatientId, LocalDateTime specifyTime) {
        Assert.isTrue(Objects.nonNull(ucDoctorId) && Objects.nonNull(ucPatientId) && Objects.nonNull(specifyTime), () -> new BusinessException("请求参数不能为空"));
        log.info("查询指定时间的全病程周期，ucDoctorId：{}，ucPatientId：{}，specifyTime：{}", ucDoctorId, ucPatientId, specifyTime);
        DiseaseCourseCycleEntity diseaseCourseCycleEntity = diseaseCourseCycleService.querySpecifyTimeCycle(ucDoctorId, ucPatientId, specifyTime);
        if (Objects.isNull(diseaseCourseCycleEntity)) {
            return null;
        }
        return BeanUtil.copyProperties(diseaseCourseCycleEntity, DiseaseCourseCycleResponse.class);
    }

    @Override
    public List<DiseaseCourseCycleResponse> queryCycleByCycleStartTime(LocalDateTime startTime, LocalDateTime endTime) {
        Assert.isTrue(Objects.nonNull(startTime), () -> new BusinessException("请求参数不能为空"));
        log.info("查询开始时间查询全病程周期，startTime：{}", startTime);
        List<DiseaseCourseCycleEntity> diseaseCourseCycleEntities = diseaseCourseCycleService.queryCourseCycleByCycleTime(startTime, endTime);
        if (CollUtil.isEmpty(diseaseCourseCycleEntities)) {
            return Collections.emptyList();
        }
        return BeanUtil.copyToList(diseaseCourseCycleEntities, DiseaseCourseCycleResponse.class);
    }

    @Override
    public DiseaseCourseCycleResponse queryDiseaseCourseCycleById(Long id) {
        DiseaseCourseCycleEntity diseaseCourseCycleEntity = diseaseCourseCycleService.getById(id);
        if (ObjectUtil.isNotNull(diseaseCourseCycleEntity)) {
            return BeanUtil.copyProperties(diseaseCourseCycleEntity, DiseaseCourseCycleResponse.class);
        }
        return null;
    }

    @Override
    public List<DiseaseCourseCycleResponse> queryDiseaseCourseCycleList(DiseaseCourseCycleQueryReq req) {
        LambdaQueryWrapper<DiseaseCourseCycleEntity> queryWrapper = new LambdaQueryWrapper<DiseaseCourseCycleEntity>()
                .eq(DiseaseCourseCycleEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .in(CollUtil.isNotEmpty(req.getDiseaseCourseCycleIds()), DiseaseCourseCycleEntity::getId, req.getDiseaseCourseCycleIds())
                .eq(ObjectUtil.isNotNull(req.getUcDoctorId()), DiseaseCourseCycleEntity::getUcDoctorId, req.getUcDoctorId())
                .eq(ObjectUtil.isNotNull(req.getUcPatientId()), DiseaseCourseCycleEntity::getUcPatientId, req.getUcPatientId())
                .eq(ObjectUtil.isNotNull(req.getCycleStatus()), DiseaseCourseCycleEntity::getCycleStatus, req.getCycleStatus())
                .ge(ObjectUtil.isNotNull(req.getCycleStartBeginTime()), DiseaseCourseCycleEntity::getCycleStartTime, req.getCycleStartBeginTime())
                .le(ObjectUtil.isNotNull(req.getCycleStartEndTime()), DiseaseCourseCycleEntity::getCycleStartTime, req.getCycleStartEndTime())
                .ge(ObjectUtil.isNotNull(req.getCycleEndBeginTime()), DiseaseCourseCycleEntity::getCycleEndTime, req.getCycleEndBeginTime())
                .le(ObjectUtil.isNotNull(req.getCycleEndEndTime()), DiseaseCourseCycleEntity::getCycleEndTime, req.getCycleEndEndTime());
        List<DiseaseCourseCycleEntity> list = diseaseCourseCycleService.list(queryWrapper);
        return CollUtil.isEmpty(list) ? Collections.emptyList() : BeanUtil.copyToList(list, DiseaseCourseCycleResponse.class);
    }

    private void checkStartDiseaseCourseCycleParam(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg) {
        if (ObjectUtil.equals(startDiseaseCourseCycleMqMsg.getBusinessType(), DiseaseCourseCycleBusinessTypeEnum.ADD_PRESCRIPTION.getCode())) {
            Assert.notNull(startDiseaseCourseCycleMqMsg.getCyclePrescriptionInfoMsg(), () -> new BusinessException("处方信息不能为空"));
        } else if (ObjectUtil.equals(startDiseaseCourseCycleMqMsg.getBusinessType(), DiseaseCourseCycleBusinessTypeEnum.ADD_MEDICAL_RECORDS.getCode())) {
            Assert.notNull(startDiseaseCourseCycleMqMsg.getMedicalRecordsInfoMsg(), () -> new BusinessException("补充诊疗记录信息不能为空"));
        }
    }

    /**
     * 根据医生ID和患者ID查询全病程周期列表
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    @Override
    public List<DiseaseCourseCycleResponse> queryDiseaseCourseCycleListById(Long ucDoctorId, Long ucPatientId) {
        List<DiseaseCourseCycleEntity> diseaseCourseCycleEntities = diseaseCourseCycleService.queryCourseCycleById(ucDoctorId, ucPatientId);
        if (CollUtil.isEmpty(diseaseCourseCycleEntities)) {
            return CollectionUtil.newArrayList();
        }
        return BeanUtil.copyToList(diseaseCourseCycleEntities, DiseaseCourseCycleResponse.class);
    }
}
