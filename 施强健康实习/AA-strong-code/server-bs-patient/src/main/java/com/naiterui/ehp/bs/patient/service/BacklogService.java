package com.naiterui.ehp.bs.patient.service;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.drstrong.health.common.request.PatientOtherBacklogReq;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.response.doctorassistant.PatientOtherBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.PatientWorkbenchBacklogInfoVO;
import com.drstrong.health.common.vo.*;

import java.text.ParseException;
import java.util.List;

/**
 * @author huangpeng
 * @description BacklogService
 * @since 2025/8/1
 */

public interface BacklogService {

    PatientWorkbenchBacklogInfoVO workbenchHomepage(Long ucUserId);

    Boolean saveBacklog(PatientBacklogMqMsg patientBacklogMqMsg);

    Boolean completeBacklog(PatientBacklogMqMsg patientBacklogMqMsg);

    Boolean expireBacklog(PatientBacklogMqMsg patientBacklogMqMsg);

    List<String> getBackLogDateInfo(Integer businessType, Integer backlogStatus, String startDateStr, String endDateStr) throws ParseException;

    PageResult<PatientOtherBacklogInfoVO> workbenchOther(PatientOtherBacklogReq patientOtherBacklogReq);

    PrescriptionUnpaidBacklogVO getPrescriptionUnpaidBacklogVO();

    List<XufangRemindBacklogVO> getXufangRemindBacklogVOList();

    List<CureReserveBacklogVO> getCureReserveBacklogVOList();

    List<ScaleEvaluationBacklogVO> getScaleEvaluationBacklogVOList();

    List<EfficacyFollowupBacklogVO> getEfficacyFollowupBacklogVOList();

    List<PatientBacklogVO> queryPatientBacklogList(QueryPatientBacklogReq queryPatientBacklogReq);

    void repairRealNameAuthenticationBacklog(Long ucUserId, Long cursorId);

}
