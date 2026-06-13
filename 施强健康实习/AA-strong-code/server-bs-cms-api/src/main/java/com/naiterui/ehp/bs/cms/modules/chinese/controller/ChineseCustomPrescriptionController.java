package com.naiterui.ehp.bs.cms.modules.chinese.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.service.ChineseCustomPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CMSChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptonQueryVO;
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
@Api(tags = "中药常用方管理")
@RestController
@RequestMapping("chinese/custom/prescription")
public class ChineseCustomPrescriptionController {

    @Autowired
    private ChineseCustomPrescriptionService chineseCustomPrescriptionService;

    @SysLog("中药常用方列表")
    @GetMapping("/list")
    @ApiOperation("分页获取中药常用方列表")
    @PreAuthorize("hasPermission(authenticated,'chinese:custom:prescription')")
    public ResponseEntity<PageVO<CMSChineseCustomPrescriptionVO>> list(CommonPrescriptonQueryVO commonPrescriptonQueryVO) {
        PageVO<CMSChineseCustomPrescriptionVO> pageVO = chineseCustomPrescriptionService.queryPage(commonPrescriptonQueryVO);
        return ResponseEntity.ok(pageVO);
    }
}
