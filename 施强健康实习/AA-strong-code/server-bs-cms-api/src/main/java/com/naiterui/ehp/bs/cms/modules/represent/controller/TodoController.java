package com.naiterui.ehp.bs.cms.modules.represent.controller;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.service.OrganizationService;
import com.naiterui.ehp.bs.cms.modules.represent.service.TodoService;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ModifyRepresentInfoVO;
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
import javax.validation.constraints.NotNull;

/**
 * @Auther: lw
 * @Date: 2020/11/5
 * @Description:
 */
@Slf4j
@Validated
@Api(tags = "员工信息代办")
@RestController
@RequestMapping("represent/todo")
public class TodoController {
    @Autowired
    private TodoService todoService;
    @Autowired
    private OrganizationService organizationService;
    
    @SysLog("获取代办员工信息")
    @GetMapping("/getTodoRepresentInfoList")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNo", value = "第几页", dataType = "Integer", paramType = "form", required = true),
            @ApiImplicitParam(name = "pageSize", value = "每页条数", dataType = "Integer", paramType = "form", required = true)
    })
    @ApiOperation("获取代办员工信息")
    @PreAuthorize("hasPermission(authenticated,'represent:organization:todo')")
    public ResponseEntity<PageVO<RepresentInfoDTO>> getTodoRepresentInfoList(@NotNull(message = "第几页不能为空") Integer pageNo, @NotNull(message = "每页条数不能为空") Integer pageSize,String searchKey){
        return ResponseEntity.ok(PageVO.toPageVo(todoService.getTodoRepresent(pageNo,pageSize,searchKey)));
    }

    @SysLog("代办添加员工架构保存")
    @PostMapping("/saveRepresentDept")
    @ApiOperation("代办添加员工架构保存")
    @PreAuthorize("hasPermission(authenticated,'represent:organization:todo')")
    public ResponseEntity<Void> saveRepresentDept(@Valid @RequestBody ModifyRepresentInfoVO modifyRepresentInfo) throws BusinessException {
        //修改代表信息(不包括修改CMS库中USER的deparmentId值)
        organizationService.modifyRepresentInfo(modifyRepresentInfo);
        //修改CMS库中USER的deparmentId值
        organizationService.modifyCmsUserDept(modifyRepresentInfo);
        try {
            //员工未有部门，就产生数据，这类情况补部门id
            organizationService.updateCollectDataDept(modifyRepresentInfo); 
        }catch (Exception e){
            log.error("代办添加员工架构保存补部门id错误,modifyRepresentInfo:{},e:{}", JSON.toJSONString(modifyRepresentInfo),e);
        }
        return ResponseEntity.ok();
    }
}