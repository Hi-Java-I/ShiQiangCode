package com.naiterui.ehp.bs.cms.modules.doctorLabel.service;

import com.drstrong.health.finance.model.request.SunshineIncomeLabelRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface DoctorLabelResultService {

    void generateDoctorLabelResult(List<DlDoctorLabelResultEntity> nowList, Integer labelTemplate);


    /**
     * 是否存在该标签下的医生
     *
     * @param ucDoctorId
     * @param labelId
     * @return
     */
    Boolean existByUcDoctorIdAndLabelId(Long ucDoctorId, String labelId);

    /**
     * 批量查询医生标签
     * @param request
     * @return
     */
    Map<Long, Boolean> existByDoctorIdsAndLabelId(SunshineIncomeLabelRequest request);
}
