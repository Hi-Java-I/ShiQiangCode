package com.naiterui.ehp.bs.cms.modules.chinese.controller;

import com.naiterui.ehp.bp.bo.cms.ChineseMedicineAddBO;
import com.naiterui.ehp.bp.bo.cms.ChineseMedicineBO;
import com.naiterui.ehp.bp.bo.cms.ChineseMedicineEditBO;
import com.naiterui.ehp.bp.bo.cms.ConflictBO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.service.ChineseMedicineService;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseMedicineBOVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseMedicineVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Validated
@Api(tags = "中药材管理")
@RestController
@RequestMapping("chinese/medicine")
public class ChineseMedicineController {

    @Autowired
    private ChineseMedicineService chineseMedicineService;

    @SysLog("中药材库列表")
    @GetMapping("/list")
    @ApiOperation("分页获取中药材库列表")
    @PreAuthorize("hasPermission(authenticated,'chinese:medicine')")
    public ResponseEntity<PageVO<ChineseMedicineVO>> list(int page, int num) {
        PageVO<ChineseMedicineVO> pageVO = chineseMedicineService.queryPage(page, num);
        return ResponseEntity.ok(pageVO);
    }

    @SysLog("中药材库搜索列表")
    @GetMapping("/searchList")
    @ApiOperation("分页搜索获取中药材库列表")
    @PreAuthorize("hasPermission(authenticated,'chinese:medicine')")
    public ResponseEntity<PageVO<ChineseMedicineBOVO>> searchList(String code, String name, int page, int num) {
        PageVO<ChineseMedicineBOVO> pageVO = chineseMedicineService.searchPageList(code,name,page, num);
        return ResponseEntity.ok(pageVO);
    }

    @SysLog("中药材添加")
    @PostMapping("/save")
    @ApiOperation("中药材添加")
    @PreAuthorize("hasPermission(authenticated,'chinese:medicine:save')")
    public ResponseEntity<Boolean> save(@RequestBody @Validated ChineseMedicineAddBO chineseMedicineAddBO) throws BusinessException {
        String result = chineseMedicineService.save(chineseMedicineAddBO);
        if (StringUtils.isNotBlank(result)){
            return ResponseEntity.error(result);
        }
        return ResponseEntity.ok(true);
    }

    @SysLog("中药材编辑")
    @PostMapping("/update")
    @ApiOperation("中药材编辑")
    @PreAuthorize("hasPermission(authenticated,'chinese:medicine:update')")
    public ResponseEntity<Boolean> update(@RequestBody @Validated ChineseMedicineEditBO chineseMedicineEditBO) throws BusinessException {
        String result = chineseMedicineService.update(chineseMedicineEditBO);
        if (StringUtils.isNotBlank(result)){
            return ResponseEntity.error(result);
        }
        return ResponseEntity.ok(true);
    }

    @SysLog("中药材上下架")
    @GetMapping("/updateStatus")
    @ApiOperation("中药材上下架")
    @PreAuthorize("hasPermission(authenticated,'chinese:medicine:updateStatus')")
    public ResponseEntity<Boolean> updateStatus(Long id,Integer status) throws BusinessException {
        String result = chineseMedicineService.updateStatus(id, status);
        if (StringUtils.isNotBlank(result)){
            return ResponseEntity.error(result);
        }
        return ResponseEntity.ok(true);
    }

    @SysLog("中药材冲反列表")
    @GetMapping("/conflictList")
    @ApiOperation("中药材冲反列表")
    @PreAuthorize("hasPermission(authenticated,'chinese:medicine:conflictList')")
    public ResponseEntity<List<ConflictBO>> conflictList(Long id) {
        List<ConflictBO> boList = chineseMedicineService.conflictList(id);
        return ResponseEntity.ok(boList);
    }
}
