package com.naiterui.ehp.bs.cms.modules.represent.controller;

import cn.strong.common.base.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.represent.dto.ClientInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.SearchDeptDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.SearchRepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.job.ApprovalProcessJob;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.service.SalesManagerService;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ModifyClientVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentBindDoctorVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Objects;

/**
 * @Auther: lw
 * @Date: 2020/11/5
 * @Description:
 */
@Slf4j
@Validated
@Api(tags = "员工组织架构和代表通用接口")
@RestController
@RequestMapping("represent/common")
public class RepresentCommonController {
    
    @Autowired
    private RepresentCommonService representCommonService;

    @Autowired
    private ApprovalProcessJob approvalProcessJob;



    @SysLog("代办和组织架构查看详情-获取员工绑定客户信息")
    @GetMapping("/getBindClientInfoList")
    @ApiOperation("代办和组织架构查看详情-获取员工绑定客户信息(员工信息代办查看详情)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNo", value = "第几页", dataType = "Integer", paramType = "form", required = true),
            @ApiImplicitParam(name = "pageSize", value = "每页条数", dataType = "Integer", paramType = "form", required = true),
            @ApiImplicitParam(name = "representId", value = "员工茴茴编号", dataType = "Integer", paramType = "form", required = true),
    })
    @PreAuthorize("hasPermission(authenticated,'represent:organization:doctor')")
    public ResponseEntity<PageVO<ClientInfoDTO>> getBindClientInfoList(@NotNull(message = "第几页不能为空") Integer pageNo,@NotNull(message = "每页条数不能为空") Integer pageSize,@NotNull(message = "员工茴茴编号不能为空") Long representId){
        Page<ClientInfoDTO> representClientPage = representCommonService.getRepresentClient(representId, pageNo, pageSize);
        return ResponseEntity.ok(PageVO.toPageVo(representClientPage));
    }

    @SysLog("代办和组织架构查看详情-客户换绑-根据代表姓名或编号搜索代表")
    @GetMapping("/searchRepresentInfoList")
    @ApiOperation("代办和组织架构查看详情-客户换绑-根据代表姓名或编号搜索代表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "key", value = "姓名或者编号", dataType = "String", paramType = "form", required = true)
    })
    public ResponseEntity<List<SearchRepresentInfoDTO>> searchRepresentInfoList(String key){
        return ResponseEntity.ok(representCommonService.searchRepresentInfoList(key));
    }
    
    @SysLog("根据部门名字搜索部门")
    @GetMapping("/searchDeptInfoList")
    @ApiOperation("根据部门名字搜索部门")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "key", value = "部门", dataType = "String", paramType = "form", required = true)
    })
    public ResponseEntity<List<SearchDeptDTO>> searchDeptInfoList(@NotBlank(message = "参数不能为空") String key){
        return ResponseEntity.ok(representCommonService.searchDeptInfoList(key));
    }


    @SysLog("代办和组织架构离职-换绑保存")
    @PostMapping("/modifyClient")
    @ApiOperation("代办和组织架构查看详情-客户换绑-换绑保存")
    @PreAuthorize("hasPermission(authenticated,'represent:organization:doctor')")
    public ResponseEntity<String> modifyClient(@Valid @RequestBody ModifyClientVO modifyClient) throws BusinessException {
        String checkResult = representCommonService.checkBindIsApproval(modifyClient);
        if (checkResult != null) {
            return ResponseEntity.error(0, null, checkResult);
        }
        representCommonService.modifyClient(modifyClient);
        representCommonService.modifyIMGroup(modifyClient.getBindCheck(),modifyClient.getOldRepresentId(),modifyClient.getNewRepresentId(),modifyClient.getClientIdList());
        representCommonService.exitGroup(modifyClient);
        return ResponseEntity.ok("success");
    }

    @SysLog("获取代表所属部门和管辖部门")
    @GetMapping("/getManagementDept")
    @ApiOperation("获取代表所属部门和管辖部门")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "erpId", value = "代表erpId", dataType = "String", paramType = "form", required = true),
            @ApiImplicitParam(name = "type", value = "0仅获取管辖部门，1获取所有（所属部门，管理部门，所有部门，所有职位）", dataType = "String", paramType = "form", required = true)
    })
    public ResponseEntity<MyAndManagementDepartmentDTO> getManagementDept(@NotBlank(message = "员工ERP编号不能为空") String erpId,@NotNull(message = "查询类型不能为空") Integer type){
        if(type == null){
            type = 1;
        }
        return ResponseEntity.ok(representCommonService.getManagementDept(erpId,type));
    }

    @SysLog("初始化部门数据")
    @GetMapping("/initDept")
    @ApiOperation("初始化部门数据")
    public ResponseEntity<MyAndManagementDepartmentDTO> initDept() throws FileNotFoundException {
        representCommonService.initDept();
        return ResponseEntity.ok();
    }




}