package com.naiterui.ehp.bs.cms.modules.app.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.BsDataPermissionFacade;
import com.drstrong.health.user.api.ErpFacade;
import com.drstrong.health.user.api.UcPostFacade;
import com.drstrong.health.user.dto.BsDataPermissionDTO;
import com.drstrong.health.user.dto.request.PermissionParam;
import com.drstrong.health.user.vo.UcPermissionVO;
import com.drstrong.health.user.vo.UcPostInfoVO;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@Api(tags = "用户权限相关接口")
public class UcUserPermissionsController {

    @Autowired
    private UcPostFacade ucPostFacade;

    @Autowired
    private BsDataPermissionFacade bsDataPermissionFacade;

    @Autowired
    private ErpFacade erpFacade;

    @ApiOperation("查询所有岗位信息")
    @GetMapping("/post/list")
    @PreAuthorize("hasPermission(authenticated,'assistant:role:list')")
    ResponseEntity<PageResult<UcPostInfoVO>> list(@RequestParam(value = "pageNo", defaultValue = "1", required = false) Integer pageNo
            , @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize) {
        return ResponseEntity.ok(ucPostFacade.list(pageNo, pageSize).getData());
    }

    @ApiOperation("查询所有权限列表")
    @PostMapping("/permission")
    @PreAuthorize("hasPermission(authenticated,'assistant:role:save')")
    ResponseEntity<List<UcPermissionVO>> getPermission() {
        return ResponseEntity.ok(ucPostFacade.getPermission().getData());
    }

    @ApiOperation("保存角色权限")
    @PostMapping("/role-permission/saveOrUpdate")
    @PreAuthorize("hasPermission(authenticated,'assistant:role:save')")
    public ResponseEntity<Void> saveOrUpdate(@RequestBody PermissionParam permissionParam) {
        ucPostFacade.saveOrUpdate(permissionParam);
        return ResponseEntity.ok();
    }

    @ApiOperation("查询ERP部门列表")
    @GetMapping("/erp/get-whole-department-tree")
    ResponseEntity<List<ErpDepartmentVO>> getWholeDepartmentTree() {
        return ResponseEntity.ok(erpFacade.getWholeDepartmentTree().getData());
    }

    @ApiOperation("保存数据权限")
    @SysLog("保存数据权限")
    @PostMapping("/assistant-data-permission/save")
    @PreAuthorize("hasPermission(authenticated,'assistant:dataPermission:save')")
    ResponseEntity<Void> saveAssistantDataPermission(@RequestBody BsDataPermissionDTO bsDataPermissionDTO) {
        Result<Void> save = bsDataPermissionFacade.save(bsDataPermissionDTO);
        return save.isSuccess() ? ResponseEntity.ok() : ResponseEntity.error(save.getMsg());
    }
}
