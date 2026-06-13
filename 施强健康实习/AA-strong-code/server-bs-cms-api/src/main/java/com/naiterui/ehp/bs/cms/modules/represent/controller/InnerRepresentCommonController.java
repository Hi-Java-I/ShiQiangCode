package com.naiterui.ehp.bs.cms.modules.represent.controller;

import cn.strong.common.base.Result;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.service.SalesManagerService;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ModifyClientVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentBindDoctorVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;


@Slf4j
@Validated
@Api(tags = "员工组织架构和代表通用接口")
@RestController
@RequestMapping("/inner/represent/common")
public class InnerRepresentCommonController {

    @Autowired
    private RepresentCommonService representCommonService;

    @Autowired
    private SalesManagerService salesManagerService;


    @SysLog("代办和组织架构离职-换绑保存")
    @PostMapping("/adModifyClient")
    @ApiOperation("代办和组织架构查看详情-客户换绑-换绑保存")
    @Deprecated
    public Result<Void> adModifyClient(@Valid @RequestBody ModifyClientVO modifyClient) throws BusinessException, InterruptedException {
        representCommonService.modifyClient(modifyClient);
        representCommonService.modifyIMGroup(modifyClient.getBindCheck(),modifyClient.getOldRepresentId(),modifyClient.getNewRepresentId(),modifyClient.getClientIdList());
        representCommonService.exitGroup(modifyClient);
        return Result.ok();
    }


    @SysLog("代办和组织架构离职-换绑保存")
    @PostMapping("/adModifyClientNew")
    @ApiOperation("代办和组织架构查看详情-客户换绑-换绑保存")
    public ResponseVO<Void> adModifyClientNew(@Valid @RequestBody ModifyClientVO modifyClient) throws BusinessException, InterruptedException {
        representCommonService.modifyClient(modifyClient);
        representCommonService.modifyIMGroup(modifyClient.getBindCheck(),modifyClient.getOldRepresentId(),modifyClient.getNewRepresentId(),modifyClient.getClientIdList());
        representCommonService.exitGroup(modifyClient);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }


    @SysLog("导入校验通过记录")
    @PostMapping("/bdImportCheckRepresentDoctor")
    @ApiOperation("导入校验通过记录")
    public Result<Void> bdImportCheckRepresentDoctor(@RequestBody List<RepresentBindDoctorVO> list) {
        salesManagerService.bdImportCheckRepresentDoctor(list);
        return Result.ok();
    }
}
