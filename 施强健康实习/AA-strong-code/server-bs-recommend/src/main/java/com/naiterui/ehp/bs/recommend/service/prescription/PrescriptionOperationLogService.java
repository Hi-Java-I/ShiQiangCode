package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.vo.prescription.PrescriptionOperationLogVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionOperationLogEntity;

/**
 * @author huangpeng
 * @description PrescriptionOperationLogService
 * @since 2024/10/12
 */

public interface PrescriptionOperationLogService extends IService<PrescriptionOperationLogEntity> {

    void asyncAddOperationLog(String businessId, String username, Integer operateType, String operateAction);

    PageResult<PrescriptionOperationLogVO> operationLogList(PrescriptionOperationLogRequest prescriptionOperationLogRequest);

    PrescriptionVO operationLog(Long operationId);
}
