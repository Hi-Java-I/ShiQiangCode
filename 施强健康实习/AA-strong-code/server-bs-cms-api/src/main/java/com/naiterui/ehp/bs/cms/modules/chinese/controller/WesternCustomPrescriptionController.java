package com.naiterui.ehp.bs.cms.modules.chinese.controller;


import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.service.WesternCustomPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptonQueryVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Api(tags = "西药常用方管理")
@RestController
@RequestMapping("western/custom/prescription")
public class WesternCustomPrescriptionController {


    @Autowired
    private WesternCustomPrescriptionService westernCustomPrescriptionService;

    @SysLog("常用方库列表")
    @GetMapping("/list")
    @ApiOperation("分页获取中药常用方列表")
    @PreAuthorize("hasPermission(authenticated,'western:custom:prescription')")
    public ResponseEntity<PageVO<CommonPrescriptionVO>> list(CommonPrescriptonQueryVO commonPrescriptonQueryVO) throws BusinessException {
        PageVO<CommonPrescriptionVO> vo = westernCustomPrescriptionService.queryCommonPrescriptionPage(commonPrescriptonQueryVO);
        return ResponseEntity.ok(vo);
    }
}
