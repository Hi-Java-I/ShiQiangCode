package com.naiterui.ehp.bs.cms.modules.doctorLabel.service;

import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;

import java.util.List;

public interface HeadDoctorResultService {
//    xx年x月头部医生
    List<DlDoctorLabelResultEntity> getResultList(GenerateResultRequest generateResultRequest);

}
