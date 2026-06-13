package com.drstrong.health.third.party.tax.service;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.tax.linlong.request.*;
import com.drstrong.health.third.party.model.tax.linlong.response.BizStatusModel;
import com.drstrong.health.third.party.tax.linlong.dto.response.LinLongResult;
import com.drstrong.health.third.party.model.tax.linlong.response.UserContractModel;
import com.drstrong.health.third.party.model.tax.linlong.response.UserStatusResponse;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 19:31
 */
public interface ITaxService {
    /**
     * 3.2 单个自然人代办申请
     * @param userAuditRequestList
     * @return
     */
    LinLongResult<Void> userAudit(UserAuditRequest userAuditRequestList);
    /**
     * 3.2 自然人代办申请
     * @param userAuditRequestList
     * @return 接口调用结果
     */
    LinLongResult<Void> userBatchAudit(List<UserAuditRequest> userAuditRequestList);

    /**
     * 3.2.1 代办申请结果查询接口
     * @param userBizStatusRequest
     * @return 接口调用结果
     */
    LinLongResult<BizStatusModel> userBizAudit(UserBizStatusRequest userBizStatusRequest);

    /**
     * 3.3 委托代签协议
     * @return
     */
    LinLongResult<Void> userFile(UserFileRequest userFileRequest);


    /**
     * 3.4 生成静默授权协议
     * @return
     */
    LinLongResult<Void> contractApply(ContractApplyRequest contractApplyRequest);


    /**
     * 3.5 回调签署完成的协议
     * @param taxReceiveRequestList
     * @return
     */
    Result<Void> linLongTaxReceive(List<TaxReceiveRequest> taxReceiveRequestList);

    /**
     * 3.6 签署状态查询
     * @return
     */
    LinLongResult<UserContractModel> userContractListQuery(UserContractListQueryRequest userContractListQueryRequest);


    /**
     * 3.7 回调自然人代办状态
     * @param contractReceiveRequestList
     * @return
     */
    Result<Void> linLongContractReceive(List<LinLongContractReceiveRequest> contractReceiveRequestList);

    /**
     * 3.8 自然人代办状态查询
     * @param queryUserStatusRequest
     * @return 自然人税务状态
     */
    LinLongResult<UserStatusResponse> queryUserStatus(QueryUserStatusRequest queryUserStatusRequest);

    LinLongResult<Void> contractUpload(ContractUploadRequest contractUploadRequest);
}
