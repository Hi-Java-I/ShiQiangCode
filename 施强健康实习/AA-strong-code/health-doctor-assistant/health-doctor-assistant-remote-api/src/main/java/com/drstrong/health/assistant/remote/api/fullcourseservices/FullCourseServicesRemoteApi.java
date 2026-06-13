package com.drstrong.health.assistant.remote.api.fullcourseservices;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DiseaseCourseCycleQueryReq;
import com.drstrong.health.common.vo.fullcourseservices.DiseaseCourseCycleResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/4 16:16
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/fullCourseServices")
public interface FullCourseServicesRemoteApi {

    @PostMapping("/pushFullCourseServicesFlag")
    @ApiOperation(value = "新增全病程服务标记")
    Result<Void> pushFullCourseServicesFlag(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @PostMapping("/removeFullCourseServicesFlag")
    @ApiOperation(value = "删除全病程服务标记")
    Result<Void> removeFullCourseServicesFlag(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @PostMapping("/wholePatientServiceInvalidEvent")
    @ApiOperation(value = "失效全病程医助工单")
    Result<Void> wholePatientServiceInvalidEvent(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/lastClosedLoopDiseaseCourseCycle")
    @ApiOperation(value = "医患最近一次已完成闭环的全病程记录")
    Result<DiseaseCourseCycleResponse> lastClosedLoopDiseaseCourseCycle(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/query-effective-cycle")
    @ApiOperation(value = "查询医患有效的全病程周期")
    Result<DiseaseCourseCycleResponse> queryEffectiveCycle(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/query-cycle-by-specifyTime")
    @ApiOperation("查询指定时间的全病程周期")
    Result<DiseaseCourseCycleResponse> querySpecifyTimeCycle(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                             @RequestParam("ucPatientId") Long ucPatientId,
                                                             @RequestParam("specifyTime") String specifyTime);

    @GetMapping("/queryCycleByCycleStartTime")
    @ApiOperation(value = "根据全病程周期开始时间查询周期记录")
    Result<List<DiseaseCourseCycleResponse>> queryCycleByCycleStartTime(@RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime);

    @GetMapping("/queryDiseaseCourseCycleById")
    @ApiOperation("查询指定ID的全病程周期")
    Result<DiseaseCourseCycleResponse> queryDiseaseCourseCycleById(@RequestParam("courseCycleId") Long courseCycleId);

    @PostMapping("/queryDiseaseCourseCycle/list")
    @ApiOperation("查询全病程周期列表")
    Result<List<DiseaseCourseCycleResponse>> queryDiseaseCourseCycleList(@RequestBody DiseaseCourseCycleQueryReq req);

    @ApiOperation("查询医患的全病程周期列表")
    @GetMapping("/queryDiseaseCourseCycle/listById")
    Result<List<DiseaseCourseCycleResponse>> queryDiseaseCourseCycleListById(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);
}
