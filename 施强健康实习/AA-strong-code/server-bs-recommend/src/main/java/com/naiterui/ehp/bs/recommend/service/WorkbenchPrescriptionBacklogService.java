package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.CommunicatePatientsRequest;
import com.drstrong.health.common.request.CompleteBackLogRequest;
import com.drstrong.health.common.request.PrescriptionBacklogReq;
import com.drstrong.health.common.response.CommunicatePatientsResponse;
import com.drstrong.health.common.response.doctorassistant.PrescriptionBacklogInfoVO;

import java.util.List;

/**
 * @author huangpeng
 * @description WorkbenchPrescriptionBacklogService
 * @since 2025/5/6
 */

public interface WorkbenchPrescriptionBacklogService {

    List<PrescriptionBacklogInfoVO> getPrescriptionBacklogList(PrescriptionBacklogReq prescriptionBacklogReq);

    PageResult<PrescriptionBacklogInfoVO> pageQueryPrescriptionBacklog(PrescriptionBacklogReq prescriptionBacklogReq);

    CommunicatePatientsResponse communicatePatients(CommunicatePatientsRequest request);

    void completeBacklog(CompleteBackLogRequest request);

    List<String> quickReply();
}
