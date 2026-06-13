package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.WorkOrderQualityProof;
import com.drstrong.health.assistant.model.response.WorkOrderQualityInspectionResponse;
import com.drstrong.health.common.request.UploadQualityProofRequest;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/18 10:33
 * @ClassName: WorkOrderQualityProofService
 * @Description : 工单质检凭证 service
 */
public interface WorkOrderQualityProofService extends IService<WorkOrderQualityProof> {

    /**
     * 上传凭证接口
     * @param request
     * @return
     */
    Boolean uploadQualityProof(UploadQualityProofRequest request);

    /**
     * 通过工单ID和子待办ID查找对应的凭证
     * @param workOrderId
     * @param adSubTaskId
     * @return
     */
    WorkOrderQualityProof getQualityProof(Long workOrderId, Long adSubTaskId, Integer behavior);

    /**
     * 通过工单ID和子待办ID从埋点中查找对应的凭证
     * @param workOrderId
     * @param adSubTaskId
     * @return
     */
    List<WorkOrderQualityInspectionResponse> queryQualityInspectionProof(Long workOrderId, Long adSubTaskId);

    /**
     * 审核凭证
     * @param proofId
     * @param examineStatus
     */
    void approveQualityInspectionProof(Long proofId, Integer examineStatus);
}
