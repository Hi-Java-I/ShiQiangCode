package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.request.bd.BdAccompanyUpdateReq;
import com.drstrong.health.common.vo.prescription.AdvanceMedicalRecordDetailVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.recommend.bean.AdvanceMedicalRecord;
import com.naiterui.ehp.bs.recommend.bean.AmrRelationPrescription;
import com.naiterui.ehp.bs.recommend.constant.AdvanceMedicalRecordConstant;
import com.naiterui.ehp.bs.recommend.mapper.AmrRelationPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.PatientMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IAdvanceMedicalRecordService;
import com.naiterui.ehp.bs.recommend.service.IAmrRelationPrescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 预病历-治疗方案关联表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-05-14
 */
@Service
@Slf4j
public class AmrRelationPrescriptionServiceImpl extends ServiceImpl<AmrRelationPrescriptionMapper, AmrRelationPrescription> implements IAmrRelationPrescriptionService {


    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Override
    public void saveAmrRelationPrescription(AmrRelationPrescription amrRelationPrescription) {
        if (amrRelationPrescription == null
                || ObjectUtil.isNull(amrRelationPrescription.getAdvanceMedicalRecordId())
                || StrUtil.isEmpty(amrRelationPrescription.getPrescriptionSn())) {
            log.warn("参数非法，amrRelationPrescription: {}", JSONUtil.toJsonStr(amrRelationPrescription));
            return;
        }

        Long advanceMedicalRecordId = amrRelationPrescription.getAdvanceMedicalRecordId();
        String prescriptionSn = amrRelationPrescription.getPrescriptionSn();

        log.info("保存预病历-治疗方案关联, advanceMedicalRecordId={}, prescriptionSn={}",
                advanceMedicalRecordId, prescriptionSn);

        boolean prescriptionExists = this.count(Wrappers.<AmrRelationPrescription>lambdaQuery()
                .eq(AmrRelationPrescription::getPrescriptionSn, prescriptionSn)) > 0;
        if (prescriptionExists) {
            log.warn("治疗方案已关联预病历，prescriptionSn={}", prescriptionSn);
            return;
        }
        boolean advanceRecordExists = this.count(Wrappers.<AmrRelationPrescription>lambdaQuery()
                .eq(AmrRelationPrescription::getAdvanceMedicalRecordId, advanceMedicalRecordId)
                .eq(AmrRelationPrescription::getSendState, AdvanceMedicalRecordConstant.ARM_ALREADY_SEND_STATE)
                .eq(AmrRelationPrescription::getDelFlag, DelFlagEnum.NO.getValue())) > 0;
        if (advanceRecordExists) {
            log.warn("预病历已关联治疗方案，advanceMedicalRecordId={}", advanceMedicalRecordId);
            return;
        }
        this.save(amrRelationPrescription);
    }

    @Override
    public AmrRelationPrescription getByInstanceSn(String prescriptionSn) {
        return this.getOne(Wrappers.<AmrRelationPrescription>lambdaQuery()
                .eq(AmrRelationPrescription::getPrescriptionSn, prescriptionSn)
                .eq(AmrRelationPrescription::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(AmrRelationPrescription::getId).last("limit 1")
        );
    }

    @Override
    public List<AmrRelationPrescription> getListByInstanceSnList(List<String> prescriptionSnList) {
        return this.list(Wrappers.<AmrRelationPrescription>lambdaQuery()
                .in(AmrRelationPrescription::getPrescriptionSn, prescriptionSnList)
                .eq(AmrRelationPrescription::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(AmrRelationPrescription::getId)
        );
    }

    @Override
    public AmrRelationPrescription getByAdvanceMedicalRecordId(Long advanceMedicalRecordId, Integer recordStatus) {
        return this.getOne(
                Wrappers.<AmrRelationPrescription>lambdaQuery()
                        .eq(AmrRelationPrescription::getAdvanceMedicalRecordId, advanceMedicalRecordId)
                        .eq(ObjectUtil.isNotNull(recordStatus), AmrRelationPrescription::getSendState, recordStatus)
                        .eq(AmrRelationPrescription::getDelFlag, DelFlagEnum.NO.getValue())
                        .orderByDesc(AmrRelationPrescription::getId).last("limit 1")
        );
    }

    @Override
    public void update(AmrRelationPrescription amrRelationPrescription) {
        this.update(Wrappers.<AmrRelationPrescription>lambdaUpdate()
                .eq(AmrRelationPrescription::getId, amrRelationPrescription.getId())
                .eq(AmrRelationPrescription::getReceiveState, 0)
                .set(ObjectUtil.isNotNull(amrRelationPrescription.getPatientId()), AmrRelationPrescription::getPatientId, amrRelationPrescription.getPatientId())
                .set(ObjectUtil.isNotNull(amrRelationPrescription.getUcPatientId()), AmrRelationPrescription::getUcPatientId, amrRelationPrescription.getUcPatientId())
                .set(ObjectUtil.isNotNull(amrRelationPrescription.getReceiveState()), AmrRelationPrescription::getReceiveState, amrRelationPrescription.getReceiveState())
                .set(AmrRelationPrescription::getChangedAt, LocalDateTime.now()));
    }

    @Override
    public List<AmrRelationPrescription> getByAdvanceMedicalRecordIds(List<Long> advanceMedicalRecordIds) {
        return this.list(
                Wrappers.<AmrRelationPrescription>lambdaQuery()
                        .in(AmrRelationPrescription::getAdvanceMedicalRecordId, advanceMedicalRecordIds)
                        .eq(AmrRelationPrescription::getSendState, AdvanceMedicalRecordConstant.ARM_ALREADY_SEND_STATE)
                        .eq(AmrRelationPrescription::getDelFlag, DelFlagEnum.NO.getValue())
        );
    }

    @Override
    public Long getAccompanyIdByprescriptionSn(String prescriptionSn) {
        log.info("getAccompanyIdByprescriptionSn param:{}", prescriptionSn);
        if (StrUtil.isBlank(prescriptionSn)) {
            return null;
        }
        AmrRelationPrescription byInstanceSn = this.getByInstanceSn(prescriptionSn);
        if (Objects.isNull(byInstanceSn)) {
            return null;
        }
        LambdaQueryWrapper<AdvanceMedicalRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdvanceMedicalRecord::getId, byInstanceSn.getAdvanceMedicalRecordId())
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue())
                .last("limit 1");
        AdvanceMedicalRecord one = advanceMedicalRecordService.getOne(queryWrapper);
        if (Objects.isNull(one)) {
            return null;
        }
        return one.getAccompanyPatientsRecordId();
    }

    @Override
    public AdvanceMedicalRecordDetailVO getAdvanceMedicalRecordByPrescriptionSn(String prescriptionSn) {
        log.info("getAdvanceMedicalRecordByPrescriptionSn param:{}", prescriptionSn);
        if (StrUtil.isBlank(prescriptionSn)) {
            return null;
        }
        AmrRelationPrescription byInstanceSn = this.getByInstanceSn(prescriptionSn);
        if (Objects.nonNull(byInstanceSn)) {
            return advanceMedicalRecordService.getAdvanceMedicalRecordInfoById(byInstanceSn.getAdvanceMedicalRecordId());
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAmrPatientInfo(BdAccompanyUpdateReq req) {
        log.info("更新陪诊记录患者信息，req：{}", req);
        if (Objects.isNull(req) || Objects.isNull(req.getId()) || Objects.isNull(req.getPatientUcUserId())) {
            return;
        }
        LambdaQueryWrapper<AdvanceMedicalRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdvanceMedicalRecord::getAccompanyPatientsRecordId, req.getId())
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue())
                .last("limit 1");
        AdvanceMedicalRecord one = advanceMedicalRecordService.getOne(queryWrapper);
        if (Objects.isNull(one)) {
            return;
        }
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(req.getPatientUcUserId());
        if (Objects.isNull(patientVO)){
            log.warn("患者不存在,ucUserId:{}", req.getPatientUcUserId());
            return;
        }
        LambdaUpdateWrapper<AmrRelationPrescription> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AmrRelationPrescription::getAdvanceMedicalRecordId, one.getId())
                .eq(AmrRelationPrescription::getDelFlag, DelFlagEnum.NO.getValue())
                .set(AmrRelationPrescription::getPatientId, patientVO.getId())
                .set(AmrRelationPrescription::getUcPatientId, patientVO.getUcUserId())
                .set(AmrRelationPrescription::getChangedAt,new Date());
        this.update(wrapper);
    }
}
