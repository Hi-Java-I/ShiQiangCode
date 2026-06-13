package com.naiterui.ehp.bs.cms.modules.represent.controller;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.crm.model.BDStaffVo;
import cn.strong.crm.model.UserRelationVo;
import cn.strong.crm.model.request.AddRelationRequest;
import com.alibaba.excel.EasyExcel;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IBindingFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.service.OrganizationService;
import com.naiterui.ehp.bs.cms.modules.represent.service.SalesManagerService;
import com.naiterui.ehp.bs.cms.modules.represent.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.*;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Api(tags = "销售管理")
@Validated
@RestController
@RequestMapping("sales/organization")
public class SalesManagerController {

    @Autowired
    private IStaffFeignClient staffFeignClient;
    @Autowired
    private IBindingFeignClient bindingFeignClient;
    @Autowired
    private SalesManagerService salesManagerService;

    @Autowired
    private OrganizationService organizationService;

    @SysLog("根据条件查询员工信息, 分页查询")
    @GetMapping("/getStaffList")
    @ApiOperation("根据条件查询员工信息, 分页查询")
    @PreAuthorize("hasPermission(authenticated,'represent:SalesManagerController:getStaffList')")
    public ResponseEntity<com.baomidou.mybatisplus.extension.plugins.pagination.Page<RepresentInfoDTO>> getStaffList(@RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                                                                                     @RequestParam(value = "pageNo", required = false) Integer pageCount ,
                                                                                                                     @RequestParam(value = "staffSn", required = false) String staffSn ,
                                                                                                                     @RequestParam(value = "trueName", required = false) String trueName){

       com.baomidou.mybatisplus.extension.plugins.pagination.Page<RepresentInfoDTO> erpStaffVoPag  =  organizationService.staffInfoQuery( pageSize,  pageCount,staffSn,trueName);
        return  ResponseEntity.ok(erpStaffVoPag);
    }

    @SysLog("查询员工详细信息")
    @GetMapping("/staffDetailInfo")
    @ApiOperation("查询员工详细信息")
    @PreAuthorize("hasPermission(authenticated,'represent:SalesManagerController:getStaffList')")
    public ResponseEntity<ErpStaffDetailVo>  staffDetailInfo(@RequestParam("staffSn") String staffSn){
        ErpStaffDetailVo staffDetailVo = organizationService.staffDetailInfo(staffSn);
        return  ResponseEntity.ok(staffDetailVo);
    }

    @SysLog("根据BD查询绑定医生列表, 分页查询")
    @GetMapping("/doctorListByBD")
    @ApiOperation("根据BD查询绑定医生列表, 分页查询")
    @PreAuthorize("hasPermission(authenticated,'represent:organization:list')")
    public Result<Page<UserRelationVo>>  doctorListByBD(){
        return  bindingFeignClient.doctorListByBD();
    }

    @SysLog("查询离职BD绑定情况, 分页查询")
    @GetMapping("/getLeavingBDStaff")
    @ApiOperation("查询离职BD绑定情况, 分页查询")
    @PreAuthorize("hasPermission(authenticated,'represent:organization:list')")
    public Result<Page<BDStaffVo>>  getLeavingBDStaff(){
        return bindingFeignClient.getLeavingBDStaff();
    }

    @SysLog("批量绑定医生")
    @PostMapping("/batchAddDoctor")
    @ApiOperation("批量绑定医生")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "代表茴茴编号", dataType = "Integer", paramType = "form", required = true)
    })
    public Result  batchAddDoctor(List<AddRelationRequest> addRelationRequests){
        return  bindingFeignClient.batchAddDoctor(addRelationRequests);
    }

    @SysLog("批量解绑医生")
    @PostMapping("/batchDeleteDoctor")
    @ApiOperation("批量解绑医生")
    public Result  batchDeleteDoctor(List<Long> doctorId){
        return  bindingFeignClient.batchDeleteDoctor(doctorId);
    }

    @SysLog("导入模板下载")
    @GetMapping("/getRepresentDoctorExcelTemplate")
    @ApiOperation("导入模板下载")
    public void getRepresentDoctorExcelTemplate(HttpServletResponse response, HttpServletRequest req) {
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            ClassPathResource cpr = new ClassPathResource("excel/importexcel-template.xlsx");
            EasyExcel.write(response.getOutputStream(), RepresentBindDoctorExcelVO.class).withTemplate(cpr.getInputStream()).sheet().doFill(new ArrayList<>());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SysLog("校验导入文件")
    @PostMapping("/checkRepresentDoctorExcel")
    @ApiOperation("校验导入文件")
    public ResponseEntity<List<RepresentBindDoctorVO>> checkRepresentDoctorExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws IOException, BusinessException {
        return ResponseEntity.ok(salesManagerService.checkRepresentDoctorExcel(file));
    }

    @SysLog("导入校验通过记录")
    @PostMapping("/importCheckRepresentDoctor")
    @ApiOperation("导入校验通过记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "excelBatchId", value = "导入批次号", dataType = "String", paramType = "query")
    })
    public ResponseEntity<List<RepresentBindDoctorVO>> importCheckRepresentDoctor(String excelBatchId) {
        return ResponseEntity.ok(salesManagerService.importCheckRepresentDoctor(excelBatchId));
    }

    @SysLog("获取离职换绑页面信息")
    @GetMapping("/getLeaveRepresentInfoList")
    @ApiOperation("获取离职换绑页面信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNo", value = "第几页", dataType = "Integer", paramType = "form", required = true),
            @ApiImplicitParam(name = "pageSize", value = "每页条数", dataType = "Integer", paramType = "form", required = true),
            @ApiImplicitParam(name = "searchKey", value = "姓名或者编号", dataType = "String", paramType = "form")
    })
    @PreAuthorize("hasPermission(authenticated,'represent:organization:todo')")
    public ResponseEntity<PageVO<RepresentLeaveVO>> getLeaveRepresentInfoList(@NotNull(message = "第几页不能为空") Integer pageNo,
                                                                              @NotNull(message = "每页条数不能为空") Integer pageSize,
                                                                              String searchKey){
        return ResponseEntity.ok(PageVO.toPageVo(salesManagerService.getLeaveRepresentInfoList(pageNo,pageSize,searchKey)));
    }

    @SysLog("离职换绑-根据代表姓名或编号搜索代表")
    @GetMapping("/searchRepresentInfoList")
    @ApiOperation("离职换绑-根据代表姓名或编号搜索代表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "key", value = "姓名或者编号", dataType = "String", paramType = "form", required = true)
    })
    public ResponseEntity<List<RepresentInfoDTO>> searchRepresentInfoList(@NotNull(message = "查询条件不能为空") String key){
        return salesManagerService.searchRepresentInfoList(key);
    }


}
