package com.drstrong.health.third.party.remote.api.tax.linlong;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.tax.linlong.request.*;
import com.drstrong.health.third.party.model.tax.linlong.response.BizStatusModel;
import com.drstrong.health.third.party.model.tax.linlong.response.UserContractModel;
import com.drstrong.health.third.party.model.tax.linlong.response.UserStatusResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 13:58
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/tax/linlong")
@Api(tags = "霖拢云API")
public interface LinLongTaxRemoteApi {
    @PostMapping("/user/audit")
    @ApiOperation(value = "单个自然人代办申请", httpMethod = "POST")
    Result<Void> userAudit(@RequestBody UserAuditRequest userAuditRequestList);


    @PostMapping("/user/batch/audit")
    @ApiOperation(value = "批量自然人代办申请", httpMethod = "POST")
    Result<Void> userBatchAudit(@RequestBody List<UserAuditRequest> userAuditRequestList);


    @PostMapping("/user/biz/audit")
    @ApiOperation(value = "自然人代办状态查询", httpMethod = "POST")
    Result<BizStatusModel> userBizAudit(@RequestBody UserBizStatusRequest userBizStatusRequest);

    @PostMapping("/user/file")
    @ApiOperation(value = "委托代签协议", httpMethod = "POST")
    Result<Void> userFile(@RequestBody UserFileRequest userFileRequest);

    @PostMapping("/contract/upload")
    @ApiOperation(value = "上传已签署的合同", httpMethod = "POST")
    Result<Void> contractUpload(@RequestBody ContractUploadRequest contractUploadRequest);


    @PostMapping("/contract/apply")
    @ApiOperation(value = "生成静默授权协议", httpMethod = "POST")
    Result<Void> contractApply(@RequestBody ContractApplyRequest contractApplyRequest);


    @PostMapping("/query/user/contract/list")
    @ApiOperation(value = "签署状态查询", httpMethod = "POST")
    Result<List<UserContractModel>> userContractListQuery(@RequestBody UserContractListQueryRequest userContractListQueryRequest);

    @PostMapping("/query/user/status")
    @ApiOperation(value = "查询用户税务状态", httpMethod = "POST")
    Result<UserStatusResponse> queryUserStatus(@RequestBody QueryUserStatusRequest queryUserStatusRequest);
}
