package com.naiterui.ehp.bs.cms.modules.doctorLabel.service;

import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;

import java.util.List;

public interface GunnerDoctorResultService {
//    枪手医生
    List<DlDoctorLabelResultEntity> getResultList(GenerateResultRequest generateResultRequest);
}
