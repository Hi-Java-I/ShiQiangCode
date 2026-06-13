package com.naiterui.ehp.bs.cms.modules.app.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.vo.AssistantMenuVO;
import com.naiterui.ehp.bs.cms.modules.app.vo.AssistantRoleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Collections;

@Slf4j
@Validated
@Api(tags = "销售端角色设置")
@RestController
@RequestMapping("app/assistant-role")
public class AssistantRoleController {
    /**
     * 列表
     */
    @SysLog("销售权角色列表")
    @GetMapping("/list")
    @ApiOperation("销售端角色列表")
    public ResponseEntity<PageVO<AssistantRoleVO>> list(PageParamsVO pageParamsVO) {
        PageVO<AssistantRoleVO> assistantRoleVOPageVO = PageVO.toPageVo(Collections.singletonList(new AssistantRoleVO()), 10L, 1, 1);
        return ResponseEntity.ok(assistantRoleVOPageVO);
    }


    /**
     * 列表
     */
    @SysLog("销售权功能列表")
    @GetMapping("/menu")
    @ApiOperation("销售权功能列表")
    public ResponseEntity<PageVO<AssistantMenuVO>> menu() {
        PageVO<AssistantMenuVO> assistantRoleVOPageVO = PageVO.toPageVo(Collections.singletonList(new AssistantMenuVO()), 10L, 1, 1);
        return ResponseEntity.ok(assistantRoleVOPageVO);
    }

    /**
     * 修改角色
     */
    @SysLog("修改角色")
    @PostMapping("/update")
    public ResponseEntity<Void> update(@Valid @RequestBody AssistantRoleVO role) {
        return ResponseEntity.ok();
    }
}
