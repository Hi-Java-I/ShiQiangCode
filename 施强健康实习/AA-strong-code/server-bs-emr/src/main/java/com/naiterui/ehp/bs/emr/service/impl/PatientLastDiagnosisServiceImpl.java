package com.naiterui.ehp.bs.emr.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.naiterui.ehp.bs.emr.entity.mysql.PatientLastDiagnosisEntity;
import com.naiterui.ehp.bs.emr.mapper.PatientLastDiagnosisMapper;
import com.naiterui.ehp.bs.emr.service.PatientLastDiagnosisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 患者的最新诊断信息
 *
 * @author liuqiuyi
 * @date 2025/7/3 17:52
 */
@Slf4j
@Service
public class PatientLastDiagnosisServiceImpl extends ServiceImpl<PatientLastDiagnosisMapper, PatientLastDiagnosisEntity> implements PatientLastDiagnosisService {

    /**
     * 写入诊断
     *
     * @param doctorId
     * @param patientId
     * @param diagnosisList
     * @author liuqiuyi
     * @date 2025/7/3 17:58
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putDiagnosis(Long doctorId, Long patientId, List<String> diagnosisList) {
        log.info("写入医患最后一次诊断信息，参数为：doctorId:{},patientId:{},diagnosisList:{}", doctorId, patientId, JSONUtil.toJsonStr(diagnosisList));
        if (Objects.isNull(doctorId) || Objects.isNull(patientId) || CollectionUtil.isEmpty(diagnosisList)) {
            return;
        }
        // 删除旧数据,插入新数据
        lambdaUpdate().set(PatientLastDiagnosisEntity::getDelFlag, DelFlagEnum.YES.getValue())
                .set(PatientLastDiagnosisEntity::getChangedBy, doctorId)
                .set(PatientLastDiagnosisEntity::getChangedAt, new Date())
                .eq(PatientLastDiagnosisEntity::getDoctorId, doctorId)
                .eq(PatientLastDiagnosisEntity::getPatientId, patientId)
                .eq(PatientLastDiagnosisEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .update();
        PatientLastDiagnosisEntity lastDiagnosisEntity = PatientLastDiagnosisEntity.builder()
                .doctorId(doctorId)
                .patientId(patientId)
                .diagnosisJson(JSONUtil.toJsonStr(diagnosisList))
                .createdBy(doctorId)
                .createdAt(new Date())
                .changedBy(doctorId)
                .changedAt(new Date())
                .build();
        save(lastDiagnosisEntity);
    }
}
