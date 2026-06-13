package com.drstrong.health.third.party.tax.linlong.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.tax.linlong.request.*;
import com.drstrong.health.third.party.model.tax.linlong.response.BizStatusModel;
import com.drstrong.health.third.party.tax.linlong.dto.response.LinLongResult;
import com.drstrong.health.third.party.model.tax.linlong.response.UserContractModel;
import com.drstrong.health.third.party.model.tax.linlong.response.UserStatusResponse;
import com.drstrong.health.third.party.tax.service.ITaxService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 13:52
 */
@RestController
@RequestMapping("/inner/tax/linlong")
@Slf4j
public class LinLongTaxController {
    @Resource(name = "linLongTaxServiceImpl")
    private ITaxService linLongTaxServiceImpl;


    @PostMapping("/user/audit")
    @ApiOperation(value = "单个自然人代办申请", httpMethod = "POST")
    Result<Void> userAudit(@RequestBody UserAuditRequest userAuditRequestList) {
        return convertToResult(linLongTaxServiceImpl.userAudit(userAuditRequestList));
    }


    @PostMapping("/user/batch/audit")
    @ApiOperation(value = "批量自然人代办申请", httpMethod = "POST")
    Result<Void> userBatchAudit(@RequestBody List<UserAuditRequest> userAuditRequestList) {
        return convertToResult(linLongTaxServiceImpl.userBatchAudit(userAuditRequestList));
    }


    @PostMapping("/user/biz/audit")
    @ApiOperation(value = "自然人代办状态查询", httpMethod = "POST")
    Result<BizStatusModel> userBizAudit(@RequestBody UserBizStatusRequest userBizStatusRequest) {
        return convertToResult(linLongTaxServiceImpl.userBizAudit(userBizStatusRequest));
    }


    @PostMapping("/user/file")
    @ApiOperation(value = "委托代签协议", httpMethod = "POST")
    Result<Void> userFile(@RequestBody UserFileRequest userFileRequest) {
        return convertToResult(linLongTaxServiceImpl.userFile(userFileRequest));
    }

    @PostMapping("/contract/upload")
    @ApiOperation(value = "上传已签署的合同", httpMethod = "POST")
    Result<Void> contractUpload(@RequestBody ContractUploadRequest contractUploadRequest) {
        return convertToResult(linLongTaxServiceImpl.contractUpload(contractUploadRequest));
    }


    @PostMapping("/contract/apply")
    @ApiOperation(value = "生成静默授权协议", httpMethod = "POST")
    Result<Void> contractApply(@RequestBody ContractApplyRequest contractApplyRequest) {
        LinLongResult<Void> result = linLongTaxServiceImpl.contractApply(contractApplyRequest);
        if (null != result) {
            return result.isSuccess() ? Result.success() : Result.failed(result.getMessage());
        } else {
            return Result.failed("生成静默授权协议失败");
        }
    }


    @PostMapping("/query/user/contract/list")
    @ApiOperation(value = "签署状态查询", httpMethod = "POST")
    Result<List<UserContractModel>> userContractListQuery(@RequestBody UserContractListQueryRequest userContractListQueryRequest) {
        LinLongResult<UserContractModel> linLongResult = linLongTaxServiceImpl.userContractListQuery(userContractListQueryRequest);
        return linLongResult.isSuccess() ? Result.success(linLongResult.getDataList()) : Result.failed(linLongResult.getDataList(), linLongResult.getMessage());
    }

    @PostMapping("/query/user/status")
    @ApiOperation(value = "查询用户税务状态", httpMethod = "POST")
    Result<UserStatusResponse> queryUserStatus(@RequestBody QueryUserStatusRequest queryUserStatusRequest) {
        return convertToResult(linLongTaxServiceImpl.queryUserStatus(queryUserStatusRequest));
    }

    public <T> Result<T> convertToResult(LinLongResult<T> linLongResult) {
        if (null == linLongResult) {
            return Result.failed("linLongTaxServiceImpl未获取到结果");
        }
        return Result.success(linLongResult.getData(), linLongResult.getMessage());
    }
}
