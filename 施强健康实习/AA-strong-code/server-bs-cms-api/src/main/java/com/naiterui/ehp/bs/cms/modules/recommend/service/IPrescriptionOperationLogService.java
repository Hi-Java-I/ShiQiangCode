package com.naiterui.ehp.bs.cms.modules.recommend.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionOperationLog;
import com.naiterui.ehp.bs.cms.modules.recommend.request.OperationLogListRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.OperationLogListVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionOperationLogDetailVO;

@DS(DsName.EHP)
public interface IPrescriptionOperationLogService extends IService<PrescriptionOperationLog> {

    PageVO<OperationLogListVO> operationLogList(OperationLogListRequest operationLogListRequest);

    PrescriptionOperationLogDetailVO operationLog(Long operationId);

    void addOperationLogAsync(String businessId, Integer businessType, String username, Long safeSleep, Integer operateType);

    void addOperationLogAsync(String businessId, Integer businessType, String username, Integer operateType, String operateAction, Long safeSleep);

    void addOperationLog(String businessId, Integer businessType, String username, Integer operateType);

    void addOperationLog(String businessId, Integer businessType, String username, Integer operateType, String operateAction);
}
