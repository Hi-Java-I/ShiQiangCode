package com.naiterui.ehp.bs.emr.controller.doctorassist;

import cn.hutool.core.lang.Assert;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.response.excel.WorkOrderPointExcel;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.service.IDataCompleteService;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import com.naiterui.ehp.bs.emr.vo.DataCompleteVO;
import com.naiterui.ehp.bs.emr.vo.DiseaseVO;
import com.naiterui.ehp.bs.emr.vo.MedicalRecordVO;
import com.naiterui.ehp.bs.emr.vo.patient.PatientCaseDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * @author: zkp
 * @date: 2021/12/14
 */

@Slf4j
@Api(tags = "医生助手服务接口")
@RestController
@RequestMapping("/doctor-assistant")
public class DoctorAssistantController {


    @Autowired
    private IPatientCaseService patientCaseService;

    @Resource
    private IDataCompleteService dataCompleteService;

    @ApiOperation(value = "查询病历列表")
    @GetMapping("/case/list")
    public ResponseVO<PageVO<MedicalRecordVO>> patientCaseListByUser(@NotNull(message = "userId不能为null") Long userId, PageParamVO pageVO)  {
        log.info("获取病历列表 请求参数：patientId = {}, pageVO = {}", userId,  pageVO);
        PageVO<MedicalRecordVO> patientCasePageVO = this.patientCaseService.getPatientCasePageList(userId, pageVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientCasePageVO);
    }

    @ApiOperation(value = "查询病历详情", notes = "获取病历详情")
    @ApiImplicitParams({@ApiImplicitParam(name = "id", value = "病历 id", required = true, dataType = "String", paramType = "query")})
    @GetMapping("/case/detail")
    public ResponseVO<PatientCaseDetailVO> patientCaseDetail(@NotNull(message = "ID不能为null") String id) {
        log.info("获取病历详情 请求参数：id = {}", id);
        PatientCaseDetailVO patientCasePageVO = this.patientCaseService.getPatientCaseDetail(id);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientCasePageVO);
    }

    @ApiOperation(value = "查询就医记录")
    @GetMapping("/record/list")
    public ResponseVO<PageVO<List<DiseaseVO>>> getRecord(@NotNull(message = "userId不能为null") Long userId,PageParamVO pageParamVO){
        log.info("患者查询就医记录 请求参数：userId = {}， PageParamVO：{}", userId, pageParamVO);
        PageVO<List<DiseaseVO>> record = this.patientCaseService.getRecord(userId, pageParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, record);
    }


    @ApiOperation(value = "查询就医记录详情")
    @GetMapping("/record/detail")
    public ResponseVO<DiseaseVO> getRecordDetail(@NotNull(message = "id不能为null") String id) throws BusinessException {
        log.info("获取患者就医记录详情 id：{}", id);
        DiseaseVO diseaseDetail = patientCaseService.getDiseaseDetail(id);
        log.info("获取患者就医记录详情 返回结果：patientDiseaseId = {}", diseaseDetail);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diseaseDetail);
    }

    @ApiOperation(value = "查询最近的线下病历")
    @GetMapping("/offline/getRecentOfflineCase")
    public ResponseVO<DiseaseVO> getRecentOfflineCase(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        log.info("查询最近的线下病历 ucDoctorId：{}，ucPatientId：{}", ucDoctorId, ucPatientId);
        DiseaseVO vo = patientCaseService.getRecentOfflineCase(ucDoctorId, ucPatientId);
        log.info("查询最近的线下病历 返回结果：vo = {}", vo);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vo);
    }

    @PostMapping("/listDataComplete")
    @ApiOperation(value = "数据中列表-数据完善度")
    public Result<PageResult<DataCompleteVO>> listDataComplete(@RequestBody DataAnalyseRequest request) {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null)
            throw new com.drstrong.health.common.exception.BusinessException("筛选时间不得为空");
        Assert.isTrue(request.getUcUserId() != null, () -> new com.drstrong.health.common.exception.BusinessException("用户ID不得为空"));
        return Result.success(dataCompleteService.pageDataCompleteLog(request));
    }


    @PostMapping("/excelDataComplete")
    @ApiOperation(value = "数据中列表-数据完善度-导出")
    public CommonResponse<Void> excelDataComplete(@RequestBody DataAnalyseRequest request, HttpServletResponse response)throws IOException {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null)
            throw new com.drstrong.health.common.exception.BusinessException("筛选时间不得为空");
        Assert.isTrue(request.getUcUserId() != null, () -> new com.drstrong.health.common.exception.BusinessException("用户ID不得为空"));
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //防止中文乱码
        String fileName = URLEncoder.encode("数据完善度", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<DataCompleteVO> list =  dataCompleteService.listDataCompleteLog(request);
        if (CollectionUtils.isEmpty(list)){
            return new CommonResponse<>(-1,"数据为空");
        }
        EasyExcel.write(response.getOutputStream(), DataCompleteVO.class).sheet("数据完善度").doWrite(list);
        return new CommonResponse<>();
    }
}
