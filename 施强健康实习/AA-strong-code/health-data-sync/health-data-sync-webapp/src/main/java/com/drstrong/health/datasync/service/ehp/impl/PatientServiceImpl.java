package com.drstrong.health.datasync.service.ehp.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.CureConsultMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.PatientMapper;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import com.drstrong.health.datasync.model.requests.PatientDataRepairRequest;
import com.drstrong.health.datasync.service.ehp.PatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 病人基础信息-培培 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
@Slf4j
@Service
public class PatientServiceImpl extends ServiceImpl<PatientMapper, Patient> implements PatientService {
    @Resource
    PatientMapper patientMapper;
    @Resource
    CureConsultMapper cureConsultMapper;

    /**
     * 患者实名认证后 age 为 null的数据修复
     * <p/> 详情: https://txnbzwmryle.feishu.cn/wiki/RhvtwGUcgiEYK2kRVgJcH5vsnyb?docs_banner_login=
     *
     * @author liuqiuyi
     * @date 2025/11/24 16:02
     */
    @Override
    public void dataRepair(PatientDataRepairRequest patientDataRepairRequest) {
        // 1.指定参数修复
        if (CollectionUtil.isNotEmpty(patientDataRepairRequest.getUcPatientIds())) {
            List<Patient> patients = patientMapper.queryPatientAgeNullByParam(patientDataRepairRequest);
            if (CollectionUtil.isEmpty(patients)) {
                log.warn("未查询到要修复的数据,不处理");
                return;
            }
            doDataRepair(patients);
            log.info("指定患者id修复数据完成,入参为:{}", patientDataRepairRequest.getUcPatientIds());
            return;
        }

        // 2.全量患者数据修复
        log.info("开始全量修复患者age为空数据修复");
        Long startId = patientDataRepairRequest.getStartId();
        do {
            List<Patient> patients = patientMapper.queryPatientAgeNullByParam(patientDataRepairRequest);
            if (CollectionUtil.isEmpty(patients)) {
                log.warn("未查询到要修复的数据,不处理");
                break;
            }
            // 更新startId
            startId = CollectionUtil.getLast(patients).getId();
            patientDataRepairRequest.setStartId(startId);
            // 执行修复操作
            doDataRepair(patients);
        } while (startId <= patientDataRepairRequest.getEndId());
        log.info("所有患者age为空的数据修复完成,最后一次的startId为:{}", startId);
    }

    @Override
    public void doDataRepair(List<Patient> needRepairPatientList) {
        if (CollectionUtil.isEmpty(needRepairPatientList)) {
            return;
        }
        for (Patient needRepairPatient : needRepairPatientList) {
            int age;
            try {
                age = IdcardUtil.getAgeByIdCard(needRepairPatient.getIdCard());
            } catch (Exception e) {
                log.error("患者:{}的idCard为空或异常,无法计算年龄", needRepairPatient.getId());
                continue;
            }
            needRepairPatient.setAge(age);
            patientMapper.batchUpdatePatientAge(needRepairPatient);
            patientMapper.batchUpdatePatientProfileAge(needRepairPatient);
        }
    }


    public void doDataDelete(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        cureConsultMapper.deleteConfigByIds(ids);
    }

    @Override
    public void doctorDataRepair(PatientDataRepairRequest patientDataRepairRequest) {
        // 1.指定参数修复
        if (CollectionUtil.isNotEmpty(patientDataRepairRequest.getUcDoctorIds())) {
            List<Long> ids = cureConsultMapper.selectIdsByCondition(null, patientDataRepairRequest.getUcDoctorIds());
            if (CollectionUtil.isEmpty(ids)) {
                log.warn("未查询到要修复的数据,不处理");
                return;
            }
            doDataDelete(ids);
            log.info("指定医生id修复数据完成,入参为:{}", patientDataRepairRequest.getUcDoctorIds());
            return;
        }

        // 2.全量患者数据修复
        log.info("开始全量修复医生多余诊费");
        Long startId = patientDataRepairRequest.getStartId();
        do {
            List<Long> ids = cureConsultMapper.selectIdsByCondition(patientDataRepairRequest.getStartId(), patientDataRepairRequest.getUcDoctorIds());
            if (CollectionUtil.isEmpty(ids)) {
                log.warn("未查询到要修复的数据,不处理");
                break;
            }
            // 更新startId
            startId = CollectionUtil.getLast(ids);
            patientDataRepairRequest.setStartId(startId);
            // 执行修复操作
            doDataDelete(ids);
        } while (startId <= patientDataRepairRequest.getEndId());
        log.info("全量修复医生多余诊费修复完成,最后一次的startId为:{}", startId);
    }
}
