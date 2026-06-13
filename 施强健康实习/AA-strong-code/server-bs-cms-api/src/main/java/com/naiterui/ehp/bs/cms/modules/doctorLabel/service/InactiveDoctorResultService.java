package com.naiterui.ehp.bs.cms.modules.doctorLabel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlInactiveDoctorEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;

import java.util.List;

public interface InactiveDoctorResultService extends IService<DlInactiveDoctorEntity> {
//    不活跃医生
    List<DlDoctorLabelResultEntity> getResultList(GenerateResultRequest generateResultRequest);

}
