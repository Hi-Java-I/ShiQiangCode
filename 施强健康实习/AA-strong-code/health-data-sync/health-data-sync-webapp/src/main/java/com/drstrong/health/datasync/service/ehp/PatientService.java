package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import com.drstrong.health.datasync.model.requests.PatientDataRepairRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * 病人基础信息-培培 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
public interface PatientService extends IService<Patient> {

    /**
     * 患者实名认证后 age 为 null的数据修复
     * <p/> 详情: https://txnbzwmryle.feishu.cn/wiki/RhvtwGUcgiEYK2kRVgJcH5vsnyb?docs_banner_login=
     *
     * @author liuqiuyi
     * @date 2025/11/24 16:02
     */
    void dataRepair(PatientDataRepairRequest patientDataRepairRequest);

    @Transactional(rollbackFor = Exception.class)
    void doDataRepair(List<Patient> needRepairPatientList);

    void doctorDataRepair(PatientDataRepairRequest patientDataRepairRequest);
}
