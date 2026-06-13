package com.naiterui.ehp.bs.recommend.service.diagnosis;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.ActivityDiseaseVO;
import com.naiterui.ehp.bp.domain.activity.request.UploadActivityDiseaseReq;

/**
 * @author huangpeng
 * @description ActivityDiseaseService
 * @since 2024/8/7
 */

public interface ActivityDiseaseService {

    void upload(UploadActivityDiseaseReq uploadActivityDiseaseReq);

    PageResult<ActivityDiseaseVO> getActivityDiseasePage(Long patientUcId, Integer pageNo, Integer pageSize);
}
