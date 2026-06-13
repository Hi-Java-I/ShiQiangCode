package com.naiterui.ehp.bs.cms.modules.wms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Classification;
import com.naiterui.ehp.bs.cms.modules.wms.service.IClassificationService;

import lombok.extern.slf4j.Slf4j;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 药理分类
 */
@Slf4j
@RestController
@Api(tags = "基础分类")
@RequestMapping("wms/classification")
public class ClassificationController {

    @Autowired
    private IClassificationService categoryService;

    @SysLog("药理分类")
    @ApiOperation(value = "药理分类")
    @GetMapping("/pharmacology/list")
    @PreAuthorize("hasPermission(authenticated,'wms:category:pharmacology:list')")
    public ResponseEntity<List<Classification>> pharmacology() {
        List<Classification> list = this.categoryService.getList(1);
        return ResponseEntity.ok(list);
    }

    @SysLog("药剂分类")
    @ApiOperation(value = "药剂分类")
    @GetMapping("/agents/list")
    @PreAuthorize("hasPermission(authenticated,'wms:category:agents:list')")
    public ResponseEntity<List<Classification>> agents() {
        List<Classification> list = this.categoryService.getList(2);
        return ResponseEntity.ok(list);
    }

    @SysLog("药品分类")
    @ApiOperation(value = "药品分类")
    @GetMapping("/drug/list")
    @PreAuthorize("hasPermission(authenticated,'wms:category:drug:list')")
    public ResponseEntity<List<Classification>> drug() {
        List<Classification> list = this.categoryService.getList(3);
        return ResponseEntity.ok(list);
    }

}
