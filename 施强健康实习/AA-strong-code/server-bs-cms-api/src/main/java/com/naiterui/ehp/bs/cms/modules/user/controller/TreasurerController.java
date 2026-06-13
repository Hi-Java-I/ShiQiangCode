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
import com.naiterui.ehp.bs.cms.modules.user.service.ITreasurerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/user/treasurer")
@Api(tags = "财务人员")
public class TreasurerController {

    @Resource
    private ITreasurerService treasurerService;

    @PostMapping("/add")
    @ApiOperation(value = "添加财务人员账号")
//    @PreAuthorize("hasPermission(authenticated,'user:treasurer:add')")
    public ResponseEntity<Void> add(@RequestParam("erpId") String erpId, @RequestParam(value = "accountStatus", defaultValue = "1") Integer accountStatus) {
        return treasurerService.add(erpId, accountStatus);
    }
}
