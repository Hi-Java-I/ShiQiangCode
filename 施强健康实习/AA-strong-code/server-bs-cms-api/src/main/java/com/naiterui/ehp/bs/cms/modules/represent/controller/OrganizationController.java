package com.naiterui.ehp.bs.cms.modules.represent.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.service.OrganizationService;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ModifyRepresentInfoVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentResignsVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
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
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/11/4
 * @Description:
 */
@Slf4j
@Api(tags = "员工组织架构")
@Validated
@RestController
@RequestMapping("represent/organization")
public class OrganizationController {
    
    @Autowired
    private OrganizationService organizationService;
    @SysLog("获取员工组织架构-左侧部门")
    @GetMapping("/getOrganization")
    @ApiOperation("获取员工组织架构-左侧部门")
    @PreAuthorize("hasPermission(authenticated,'represent:organization:list')")
    public ResponseEntity<List<Dept>> getOrganization() throws BusinessException {
        return ResponseEntity.ok(organizationService.getManagementDept());
    }
    
    @SysLog("获取员工组织架构-员工信息")
    @GetMapping("/getRepresentInfoList")
    @ApiOperation("获取员工组织架构-员工信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNo", value = "第几页", dataType = "Integer", paramType = "form", required = true),
            @ApiImplicitParam(name = "pageSize", value = "每页条数", dataType = "Integer", paramType = "form", required = true),
            @ApiImplicitParam(name = "deptId", value = "部门Id", dataType = "Long", paramType = "form"),
            @ApiImplicitParam(name = "userName", value = "员工姓名", dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "erpId", value = "ERP编号", dataType = "String", paramType = "form")
    })
    @PreAuthorize("hasPermission(authenticated,'represent:organization:list')")
    public  ResponseEntity<PageVO<RepresentInfoDTO>> getRepresentInfoList(@NotNull(message = "第几页不能为空") Integer pageNo, @NotNull(message = "每页条数不能为空") Integer pageSize, Long deptId, String userName, String erpId) throws BusinessException {
        return ResponseEntity.ok(PageVO.toPageVo( organizationService.getRepresentInfoList(pageNo,pageSize,deptId,userName,erpId )));
    }

    @SysLog("离职判断代表是否有绑定的医生")
    @GetMapping("/getIsBindDoctor")
    @ApiOperation("离职判断代表是否有绑定的医生")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "representId", value = "代表茴茴编号", dataType = "Long", paramType = "form", required = true)
    })
    @PreAuthorize("hasPermission(authenticated,'represent:organization:list')")
    public ResponseEntity<Boolean> getIsBindDoctor(@NotNull(message = "代表茴茴编号不能为null") Long representId){
        return ResponseEntity.ok(organizationService.getIsBindDoctor(representId));
    }
    
    @SysLog("确认离职")
    @PostMapping("/saveRepresentResigns")
    @ApiOperation("确认离职")
    @PreAuthorize("hasPermission(authenticated,'represent:organization:list')")
    public ResponseEntity<Void> saveRepresentResigns(@Valid @RequestBody RepresentResignsVO representResigns) throws BusinessException {
        organizationService.saveRepresentResigns(representResigns);
        return ResponseEntity.ok();
    }

    @SysLog("获取员工编辑所需数据")
    @GetMapping("/getMyAndBelongDepartment")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "erpId", value = "代表erp编号", dataType = "Long", paramType = "form", required = true)
    })
    @ApiOperation("获取所属部门和管辖部门")
    @PreAuthorize("hasPermission(authenticated,'represent:organization:list')")
    public ResponseEntity<MyAndManagementDepartmentDTO> getMyAndBelongDepartment(@NotBlank(message = "员工ERP编号不能为空") String erpId){
        return ResponseEntity.ok(organizationService.getMyAndBelongDepartment(erpId));
    }

    @SysLog("员工组织架构修改员工信息保存")
    @PostMapping("/modifyRepresentInfo")
    @ApiOperation("员工组织架构修改员工信息保存")
    @PreAuthorize("hasPermission(authenticated,'represent:organization:list')")
    public ResponseEntity<Void> modifyRepresentInfo(@Valid @RequestBody ModifyRepresentInfoVO modifyRepresentInfo) throws BusinessException {
        //修改代表信息(不包括修改CMS库中USER的deparmentId值)
        organizationService.modifyRepresentInfo(modifyRepresentInfo);
        //修改CMS库中USER的deparmentId值
        organizationService.modifyCmsUserDept(modifyRepresentInfo);
        return ResponseEntity.ok();
    }

    /**
     * 判断员工是否为基层员工
     */
    @GetMapping("/getIsGrassrootsEmployee")
    public ResponseEntity<Boolean> getIsGrassrootsEmployee() {
        String erpId = UserUtils.getUser().getErpId();
        log.info("判断员工是否为基层员工,erpId：{}",erpId);
        Boolean isGrassrootsEmployee = this.organizationService.getIsGrassrootsEmployee(erpId);
        return ResponseEntity.ok(isGrassrootsEmployee);
    }

}