package com.naiterui.ehp.bs.cms.modules.sys.controller;

import cn.strong.erp.query.model.DepartmentVo;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.sys.dto.DeptDTO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDeptService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理
 */
@Validated
@Api(tags = "部门管理")
@RestController
@RequestMapping("/sys/dept")
public class DeptController extends AbstractController {

    @Autowired
    private IDeptService deptService;

    /**
     * 列表
     */
    @SysLog("部门列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'sys:dept:list')")
    public ResponseEntity<List<Dept>> list() {
        List<Dept> deptList = this.deptService.queryList();
        return ResponseEntity.ok(deptList);
    }

    /**
     * 选择部门(添加、修改菜单)
     */
    @SysLog("选择部门(添加、修改菜单)")
    @GetMapping("/select")
    @PreAuthorize("hasPermission(authenticated,'sys:dept:select')")
    public ResponseEntity<List<Dept>> select() {
        List<Dept> deptList = this.deptService.select();
        return ResponseEntity.ok(deptList);
    }

    /**
     * 信息
     */
    @SysLog("部门信息")
    @GetMapping("/info/{deptId}")
    @PreAuthorize("hasPermission(authenticated,'sys:dept:info')")
    public ResponseEntity<Dept> info(@PathVariable("deptId") Long deptId) {
        Dept dept = this.deptService.getById(deptId);
        return ResponseEntity.ok(dept);
    }

    /**
     * 保存
     */
    @SysLog("保存部门")
    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'sys:dept:save')")
    public ResponseEntity<Void> save(@RequestBody Dept dept) throws BusinessException {
        this.deptService.save(dept);
        return ResponseEntity.ok();
    }

    /**
     * 修改
     */
    @SysLog("修改部门")
    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'sys:dept:update')")
    public ResponseEntity<Void> update(@RequestBody Dept dept) throws BusinessException {
        this.deptService.updateById(dept);
        return ResponseEntity.ok();
    }

    /**
     * 删除
     */
    @SysLog("删除部门")
    @GetMapping("/delete/{deptId}")
    @PreAuthorize("hasPermission(authenticated,'sys:dept:delete')")
    public ResponseEntity<Void> delete(@PathVariable("deptId") long deptId) throws BusinessException {
        this.deptService.delete(deptId);
        return ResponseEntity.ok();
    }

    /**
     * erp实时部门列表
     */
    @SysLog("erp实时部门列表")
    @GetMapping("/erpList")
    @PreAuthorize("hasPermission(authenticated,'sys:dept:erpList')")
    public ResponseEntity<DepartmentVo> erpList() {
        return ResponseEntity.ok();
    }

    /**
     * 保存数据权限部门
     */
    @SysLog("保存数据权限部门")
    @PostMapping("/savePermissions")
    @PreAuthorize("hasPermission(authenticated,'sys:dept:savePermissions')")
    public ResponseEntity<Void> savePermissions(@RequestBody DeptDTO deptDTO) {
        return ResponseEntity.ok();
    }

}
