package com.naiterui.ehp.bs.cms.modules.sys.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Role;
import com.naiterui.ehp.bs.cms.modules.sys.service.IRoleService;

import io.swagger.annotations.Api;

/**
 * 角色管理
 */
@Validated
@Api(tags = "角色管理")
@RestController
@RequestMapping("/sys/role")
public class RoleController extends AbstractController {

    @Autowired
    private IRoleService roleService;

    /**
     * 角色列表
     */
    @SysLog("通过角色列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'sys:role:list')")
    public ResponseEntity<PageVO<Role>> list(PageParamsVO pageParamsVO, Role role) {
        PageVO<Role> page = this.roleService.queryPage(pageParamsVO, role);
        return ResponseEntity.ok(page);
    }

    /**
     * 角色列表
     */
    @SysLog("角色列表")
    @GetMapping("/select")
    @PreAuthorize("hasPermission(authenticated,'sys:role:select')")
    public ResponseEntity<Map<Long, List<Role>>> select() {
        Map<Long, List<Role>> list = this.roleService.getSelect();
        return ResponseEntity.ok(list);
    }

    /**
     * 角色信息
     */
    @SysLog("通过ID获取角色信息")
    @GetMapping("/info/{roleId}")
    @PreAuthorize("hasPermission(authenticated,'sys:role:info')")
    public ResponseEntity<Role> info(@PathVariable("roleId") Long roleId) {
        Role role = this.roleService.getRoleInfo(roleId);
        return ResponseEntity.ok(role);
    }

    /**
     * 保存角色
     */
    @SysLog("保存角色")
    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'sys:role:save')")
    public ResponseEntity save(@Valid @RequestBody Role role) {
        this.roleService.save(role);
        return ResponseEntity.ok();
    }

    /**
     * 修改角色
     */
    @SysLog("修改角色")
    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'sys:role:update')")
    public ResponseEntity update(@Valid @RequestBody Role role) {
        this.roleService.update(role);
        return ResponseEntity.ok();
    }

    /**
     * 删除角色
     */
    @SysLog("删除角色")
    @PostMapping("/delete")
    @PreAuthorize("hasPermission(authenticated,'sys:role:delete')")
    public ResponseEntity delete(@RequestBody Long[] roleIds) {
        this.roleService.deleteBatch(roleIds);
        return ResponseEntity.ok();
    }
}
