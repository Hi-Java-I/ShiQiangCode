package com.naiterui.ehp.bs.cms.modules.settlement;

import cn.strong.common.base.Page;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.enums.LaborStatusEnum;
import com.drstrong.health.finance.model.enums.TaxStatusEnum;
import com.drstrong.health.finance.model.request.AuditStatusUpdateRequest;
import com.drstrong.health.finance.model.request.SettlementAccountRequest;
import com.drstrong.health.finance.model.request.UpdateTaxStatusRequest;
import com.drstrong.health.finance.model.request.UploadHeadUrlUpdateRequest;
import com.drstrong.health.finance.model.response.SettlementAccountDetailResponse;
import com.drstrong.health.finance.model.response.SettlementAccountResponse;
import com.drstrong.health.finance.remote.api.SettlementApi;
import com.drstrong.health.user.api.TaxFacade;
import com.drstrong.health.user.enums.ContractStatusEnum;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.settlement.service.ISettlementService;
import com.naiterui.ehp.bs.cms.modules.taxation.vo.StatusVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/13 16:22
 */
@Slf4j
@Api(tags = "结算管理")
@RestController
@RequestMapping("/settlement")
public class SettlementController {

    @Resource
    SettlementApi settlementApi;

    @Resource
    TaxFacade taxFacade;

    @Resource
    ISettlementService settlementService;

    @Resource
    FileService fileService;

    @PostMapping("/account/list")
    @ApiOperation("结算账户列表")
//    @PreAuthorize("hasPermission(authenticated,'settlement:account:list')")
    public Result<Page<SettlementAccountResponse>> accountList(@RequestBody SettlementAccountRequest settlementAccountRequest) {
        return settlementApi.accountList(settlementAccountRequest);
    }

    @GetMapping("/account/detail")
    @ApiOperation("结算账户详情")
    @PreAuthorize("hasPermission(authenticated,'settlement:account:detail')")
    public Result<SettlementAccountDetailResponse> accountDetail(@RequestParam("id") Long id) {
        return settlementApi.accountDetail(id);
    }

    @PostMapping("/account/export")
    @ApiOperation("结算账户导出")
    @PreAuthorize("hasPermission(authenticated,'settlement:account:export')")
    public void accountExport(@RequestBody SettlementAccountRequest settlementAccountRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        settlementService.accountExport(settlementAccountRequest, request, response);
    }

    @GetMapping("/tax-status/all")
    @ApiOperation("获取税务状态枚举")
    public Result<List<StatusVO>> getTaxStatusEnum() {
        List<StatusVO> statusVOList = Lists.newArrayListWithCapacity(TaxStatusEnum.values().length);
        for (TaxStatusEnum taxStatusEnum : TaxStatusEnum.values()) {
            statusVOList.add(new StatusVO(taxStatusEnum.getValue(), taxStatusEnum.getDescription()));
        }
        return Result.success(statusVOList);
    }

    @GetMapping("/labor_status/all")
    @ApiOperation("获取劳动关系枚举")
    public Result<List<StatusVO>> getLaborStatusEnum() {
        List<StatusVO> statusVOList = Lists.newArrayListWithCapacity(LaborStatusEnum.values().length);
        for (LaborStatusEnum laborStatusEnum : LaborStatusEnum.values()) {
            statusVOList.add(new StatusVO(laborStatusEnum.getCode(), laborStatusEnum.getValue()));
        }
        return Result.success(statusVOList);
    }

    @GetMapping("/contract_status/all")
    @ApiOperation("获取合同状态枚举")
    public Result<List<StatusVO>> getContractStatusEnum() {
        List<StatusVO> statusVOList = Lists.newArrayListWithCapacity(ContractStatusEnum.values().length + 1);
        statusVOList.add(new StatusVO(-1, "未签署"));
        for (ContractStatusEnum contractStatusEnum : ContractStatusEnum.values()) {
            statusVOList.add(new StatusVO(contractStatusEnum.getCode(), contractStatusEnum.getValue()));
        }
        return Result.success(statusVOList);
    }

    @GetMapping("/account/tax-status/update")
    @ApiOperation("修改税务状态")
    @PreAuthorize("hasPermission(authenticated,'settlement:tax-status:update')")
    public Result<Void> updateTaxStatus(@RequestParam("id") Long id, @RequestParam("taxStatus") Integer taxStatus) {
        JwtUser user = UserUtils.getUser();
        UpdateTaxStatusRequest statusRequest = new UpdateTaxStatusRequest(id, null, taxStatus, user.getId(), user.getName(), OperateTypeEnum.CMS.getCode());
        return settlementApi.updateTaxStatus(statusRequest);
    }

    @GetMapping("/account/re-certify")
    @ApiOperation("重新认证")
    @PreAuthorize("hasPermission(authenticated,'settlement:account:re-certify')")
    public Result<Void> reCertify(@RequestParam("taxId") Long taxId) {
        JwtUser user = UserUtils.getUser();
        return taxFacade.reCertify(user.getUsername(), taxId);
    }

    @PostMapping("/account/pending")
    @ApiOperation("挂起")
    @PreAuthorize("hasPermission(authenticated,'settlement:account:pending')")
    public Result<Void> pending(@RequestBody AuditStatusUpdateRequest auditStatusUpdateRequest) {
        JwtUser user = UserUtils.getUser();
        auditStatusUpdateRequest.setOperateName(user.getName());
        auditStatusUpdateRequest.setOperateId(user.getId());
        return settlementApi.pending(auditStatusUpdateRequest);
    }

    @PostMapping("/account/updateTaxUploadHeadUrl")
    @ApiOperation("更新上传人脸图片路径")
    @PreAuthorize("hasPermission(authenticated,'settlement:account:updateTaxUploadHeadUrl')")
    public Result<Void> updateTaxUploadHeadUrl(@RequestBody UploadHeadUrlUpdateRequest uploadHeadUrlUpdateRequest) {
        JwtUser user = UserUtils.getUser();
        uploadHeadUrlUpdateRequest.setOperateName(user.getName());
        uploadHeadUrlUpdateRequest.setOperateId(user.getId());
        return settlementApi.updateTaxUploadHeadUrl(uploadHeadUrlUpdateRequest);
    }

    @PostMapping("account/upload/headUrl")
    public ResponseEntity<List<String>> uploadWithFiles(@RequestParam("type") Integer type, @RequestParam("file") MultipartFile[] file, @RequestParam("doctorId") String doctorId) throws BusinessException {
        List<String> urlStringList = fileService.uploadWithFilesAndParam(type, file, doctorId, null);
        return ResponseEntity.ok(urlStringList);
    }
}
