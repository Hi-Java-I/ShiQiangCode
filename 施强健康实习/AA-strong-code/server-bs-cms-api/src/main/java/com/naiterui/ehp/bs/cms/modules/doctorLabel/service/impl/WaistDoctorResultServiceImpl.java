package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.FamousDoctorResultService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.WaistDoctorResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WaistDoctorResultServiceImpl implements WaistDoctorResultService {
    @Autowired
    private FamousDoctorResultService famousDoctorResultService;

    @Override
    public List<DlDoctorLabelResultEntity> getResultList(GenerateResultRequest generateResultRequest) {
        return famousDoctorResultService.getResultList(generateResultRequest);
    }
}
