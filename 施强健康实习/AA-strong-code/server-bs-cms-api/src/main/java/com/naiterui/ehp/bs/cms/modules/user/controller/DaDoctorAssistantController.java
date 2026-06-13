package com.naiterui.ehp.bs.cms.modules.user.controller;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PlatformTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.api.RegisterFacade;
import com.drstrong.health.user.dto.request.register.ErpRegisterRequest;
import com.drstrong.health.user.dto.response.UcUserResponse;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.user.service.IDaDoctorAssistantService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/user/doctor-assistant")
@Api(tags = "医生助手")
public class DaDoctorAssistantController {

    @Resource
    private DaDoctorAssistantFacade doctorAssistantFacade;

    @Resource
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Resource
    private RegisterFacade registerFacade;

    @PostMapping("/update-account-status")
    @ApiOperation(value = "更新账号状态")
    @PreAuthorize("hasPermission(authenticated,'user:doctorAssistant:updateAccountStatus')")
    public ResponseEntity<Void> updateAccountStatus(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountStatus") Integer accountStatus, @RequestParam("workOrderType") Integer workOrderType) {
        Result<Void> result = doctorAssistantFacade.updateAccountStatus(ucUserId, accountStatus,workOrderType);
        return result.isSuccess() ? ResponseEntity.ok() : ResponseEntity.error(result.getMsg());

    }

    @PostMapping("/add")
    @ApiOperation(value = "添加医生助手账号")
    @PreAuthorize("hasPermission(authenticated,'user:doctorAssistant:add')")
    public ResponseEntity<Void> add(@RequestParam("erpId") String erpId, @RequestParam(value = "accountStatus", defaultValue = "1") Integer accountStatus, @RequestParam("workOrderType") Integer workOrderType) {
        Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = doctorAssistantFacade.selectByErpId(erpId);
        if (daDoctorAssistantVOResult.isSuccess() && null != daDoctorAssistantVOResult.getData()) {
            throw new BusinessException("该ERP编号已存在账号");
        }
        ErpRegisterRequest request = new ErpRegisterRequest();
        request.setErpId(erpId);
        request.setWorkOrderType(workOrderType);
        request.setAccountType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
        request.setPlatformType(PlatformTypeEnum.PC.getValue());
        Result<UcUserResponse> erp = registerFacade.erp(request);
        if (erp.isSuccess()) {
            doctorAssistantFacade.updateAccountStatus(erp.getData().getId(), accountStatus,workOrderType);
            return ResponseEntity.ok();
        } else {
            return ResponseEntity.error(erp.getMsg());
        }
    }

    @PostMapping("/list")
    @ApiOperation(value = "医生助手列表")
    @PreAuthorize("hasPermission(authenticated,'user:doctorAssistant:list')")
    public ResponseEntity<PageVO<DaDoctorAssistantVO>> list(PageParamsVO pageParamsVO, DaDoctorAssistantVO daDoctorAssistantVO) {
        return ResponseEntity.ok(daDoctorAssistantService.queryPage(pageParamsVO, daDoctorAssistantVO));
    }
}
