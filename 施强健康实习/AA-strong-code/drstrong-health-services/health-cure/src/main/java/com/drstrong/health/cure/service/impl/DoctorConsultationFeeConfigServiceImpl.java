package com.drstrong.health.cure.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.request.cure.DoctorConsultationFeeConfigRequest;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.drstrong.health.cure.entity.DoctorConsultationFeeConfigEntity;
import com.drstrong.health.cure.mapper.DoctorConsultationFeeConfigMapper;
import com.drstrong.health.cure.service.IDoctorConsultationFeeConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2025/8/19 17:41
 */
@Slf4j
@Service
public class DoctorConsultationFeeConfigServiceImpl extends ServiceImpl<DoctorConsultationFeeConfigMapper, DoctorConsultationFeeConfigEntity> implements IDoctorConsultationFeeConfigService {
    @Override
    public DoctorConsultationFeeConfigEntity getByDoctorAndPatient(Long ucDoctorId, Long ucPatientId) {
        LambdaQueryWrapper<DoctorConsultationFeeConfigEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DoctorConsultationFeeConfigEntity::getUcDoctorId, ucDoctorId)
                .eq(DoctorConsultationFeeConfigEntity::getUcPatientId, ucPatientId)
                .eq(DoctorConsultationFeeConfigEntity::getDelFlag, 0)
                .orderByDesc(DoctorConsultationFeeConfigEntity::getId)
                .last("limit 1");
        return getOne(queryWrapper);
    }

    @Override
    public DoctorConsultationFeeConfigEntity getDefaultFeeConfig(Long ucDoctorId) {
        LambdaQueryWrapper<DoctorConsultationFeeConfigEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DoctorConsultationFeeConfigEntity::getUcDoctorId, ucDoctorId)
                .eq(DoctorConsultationFeeConfigEntity::getUcPatientId, 0)
                .eq(DoctorConsultationFeeConfigEntity::getDelFlag, 0)
                .orderByDesc(DoctorConsultationFeeConfigEntity::getId)
                .last("limit 1");
        return getOne(queryWrapper);
    }

    @Override
    public DoctorConsultationFeeConfigVo getFeeConfig(Long ucDoctorId, Long ucPatientId) {
        log.info("查询医患诊疗费,医生Id为：{}，患者Id为：{}", ucDoctorId, ucPatientId);
        // 1.先查询医生默认的诊疗费
        DoctorConsultationFeeConfigEntity doctorConsultationFeeConfigEntity = getDefaultFeeConfig(ucDoctorId);
        // 2.在查询患者设置的诊疗费
        DoctorConsultationFeeConfigEntity patientConsultationFeeConfigEntity = getByDoctorAndPatient(ucDoctorId, ucPatientId);

        return DoctorConsultationFeeConfigVo.builder()
                .defaultConsultationFee(Objects.isNull(doctorConsultationFeeConfigEntity) ? null : doctorConsultationFeeConfigEntity.getCharge())
                .patientConsultationFee(Objects.isNull(patientConsultationFeeConfigEntity) ? null : patientConsultationFeeConfigEntity.getCharge())
                .build();
    }

    /**
     * 保存医生问诊费配置
     *
     * @param doctorConsultationFeeConfigRequest
     * @author liuqiuyi
     * @date 2025/8/19 20:28
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateFeeConfig(DoctorConsultationFeeConfigRequest doctorConsultationFeeConfigRequest) {
        log.info("保存医生问诊费配置,请求参数为：{}", JSONUtil.toJsonStr(doctorConsultationFeeConfigRequest));
        // 1.查询是否存在医生的诊疗费
        DoctorConsultationFeeConfigEntity consultationFeeConfigEntity = getByDoctorAndPatient(doctorConsultationFeeConfigRequest.getUcDoctorId(), doctorConsultationFeeConfigRequest.getUcPatientId());
        if (Objects.isNull(consultationFeeConfigEntity)) {
            DoctorConsultationFeeConfigEntity doctorConsultationFeeConfigEntity = DoctorConsultationFeeConfigEntity.builder()
                    .ucDoctorId(doctorConsultationFeeConfigRequest.getUcDoctorId())
                    .ucPatientId(doctorConsultationFeeConfigRequest.getUcPatientId())
                    .charge(doctorConsultationFeeConfigRequest.getConsultationFee())
                    .createdAt(LocalDateTime.now())
                    .changedAt(LocalDateTime.now())
                    .createdBy(doctorConsultationFeeConfigRequest.getOperatorId())
                    .changedBy(doctorConsultationFeeConfigRequest.getOperatorId())
                    .build();
            saveOrUpdate(doctorConsultationFeeConfigEntity);
        } else {
            consultationFeeConfigEntity.setCharge(doctorConsultationFeeConfigRequest.getConsultationFee())
                    .setChangedAt(LocalDateTime.now())
                    .setChangedBy(doctorConsultationFeeConfigRequest.getOperatorId());
            saveOrUpdate(consultationFeeConfigEntity);
        }
    }
}