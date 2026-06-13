package com.naiterui.ehp.bs.cms.modules.doctorLabel.service;

import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;

import java.util.List;

public interface RunningRateDoctorResultService {
//    跑方率高医生
    List<DlDoctorLabelResultEntity> getResultList(GenerateResultRequest generateResultRequest);

}
