package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.mq.ValidCaseRecordGenerate;
import com.drstrong.health.common.vo.activityGroup.ValidCaseSkuConfig;
import com.naiterui.ehp.bs.recommend.bean.DoctorPatientValidCaseRecord;
import com.naiterui.ehp.bs.recommend.bean.MedicationCyclePlan;

import java.util.List;

public interface IDoctorPatientValidCaseRecordService extends IService<DoctorPatientValidCaseRecord> {

    void handleValidCaseRecord(ValidCaseRecordGenerate request);

    List<ValidCaseSkuConfig> parseMindBodyValidCaseConfig();

    String initValidCaseRecord(List<ValidCaseSkuConfig> configList, List<MedicationCyclePlan> medicationCyclePlans, Integer updateFlag);

}