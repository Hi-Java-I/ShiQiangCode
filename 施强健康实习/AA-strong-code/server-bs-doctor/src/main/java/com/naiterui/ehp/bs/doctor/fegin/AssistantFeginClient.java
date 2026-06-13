package com.naiterui.ehp.bs.doctor.fegin;


import cn.strong.common.base.Page;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.newfivedata.DaServiceRequest;
import com.drstrong.health.common.request.newfivedata.MyDataDoctorRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentDataRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentRequest;
import com.drstrong.health.common.response.newfivedata.DaServiceDetailInfoResponse;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorResponse;
import com.drstrong.health.common.vo.team.*;
import com.drstrong.health.common.response.projectData.ClinicalDataResponse;
import com.drstrong.health.common.response.projectData.ProjectDataDetailResponse;
import com.drstrong.health.common.vo.team.DrugListResponse;
import com.drstrong.health.common.vo.workBench.ReconsultInfoVO;
import com.drstrong.health.common.vo.workBench.VisitAppointmentDetailVO;
import com.naiterui.ehp.bp.bo.im.group.GroupMembers;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dto.DoctorDataDTO;
import com.naiterui.ehp.bs.doctor.interceptor.FeignInterceptor;
import com.naiterui.ehp.bs.doctor.reponse.bigData.CumulativeDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DoctorTeamDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DrugDoctorList;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/8/26
 * @Description:
 */
@FeignClient(name = ServiceNameConstants.ASSISTANT, configuration = FeignInterceptor.class)
public interface AssistantFeginClient {

    @PostMapping(value = "/inner/analyse/getDoctorDataByTime")
    List<DoctorTeamDataResponse> getDoctorDataByTime(@RequestParam("doctorId") Long doctorId, @RequestParam("timeList") List<String> timeList);

    @PostMapping(value = "/inner/analyse/getDoctorDataAndTypeByTimeForCooperative")
    List<DoctorDataDTO> getDoctorDataAndTypeByTimeForCooperative(@RequestParam("teamId") Long teamId, @RequestParam("doctorId") Long doctorId, @RequestParam("dataType") Integer dataType, @RequestParam("timeList") List<String> timeList);

    @PostMapping(value = "/inner/analyse/getDoctorDataAndTypeByTimeForService")
    List<DoctorDataDTO> getDoctorDataAndTypeByTimeForService(@RequestParam("teamId") Long teamId, @RequestParam("doctorId") Long doctorId, @RequestParam("timeList") List<String> timeList);

    @PostMapping(value = "/inner/analyse/getDoctorDataAndTypeByTimeForSales")
    List<DoctorDataDTO> getDoctorDataAndTypeByTimeForSales(@RequestParam("teamId") Long teamId, @RequestParam("doctorId") Long doctorId, @RequestParam("timeList") List<String> timeList);

    @PostMapping(value = "/inner/analyse/getCumulativeDataByDoctorIds")
    CumulativeDataResponse getCumulativeDataByDoctorIds(@RequestParam("date") String date, @RequestParam("doctorIds") List<Long> doctorIds);

    @PostMapping(value = "/inner/analyse/getDrugDataByTeamIdAndTime")
    List<DrugListResponse> getDrugDataByTeamIdAndTime(@RequestParam("teamId") Long teamId, @RequestParam("timeList") List<String> dateTime);

    @PostMapping(value = "/inner/analyse/getXdfDataByTeamIdAndTime")
    List<DrugListResponse> getXdfDataByTeamIdAndTime(@RequestParam("teamId") Long teamId, @RequestParam("timeList") List<String> dateTime);

    @PostMapping(value = "/inner/analyse/getDoctorDrug")
    List<DrugDoctorList> getDoctorDrug(@RequestParam("teamId") Long teamId, @RequestParam("skuCode") String skuCode, @RequestParam("timeList") List<String> dateTime);

    @PostMapping(value = "/inner/analyse/getDoctorXdf")
    List<DrugDoctorList> getDoctorXdf(@RequestParam("teamId") Long teamId, @RequestParam("xdfSn") String xdfSn, @RequestParam("timeList") List<String> dateTime);

    @PostMapping(value = "/inner/analyse/getDoctorDrugDate")
    List<DoctorDataDTO> getDoctorDrugDate(@RequestParam("teamId") Long teamId, @RequestParam("skuCode") String skuCode, @RequestParam("timeList") List<String> dateTime);

    @PostMapping(value = "/inner/analyse/getDoctorXdfDate")
    List<DoctorDataDTO> getDoctorXdfDate(@RequestParam("teamId") Long teamId, @RequestParam("skuCode") String skuCode, @RequestParam("timeList") List<String> dateTime);

    @PostMapping("/inner/assistant/getAuthorizeAssistantInfoWithoutStatus")
    ResponseVO<GroupMembers> getAuthorizeAssistantInfoWithoutStatus(@RequestParam("doctorId") Long doctorId);

    @PostMapping("/inner/assistant/getDoctorNewFiveData")
    Result<MyDataDoctorResponse> getDoctorNewFiveData(@RequestBody MyDataDoctorRequest myDataRequest);

    @PostMapping("/inner/assistant/serviceCnt/detail")
    Result<DaServiceDetailInfoResponse> newServiceCntDetail(DaServiceRequest request);

    @PostMapping("/inner/assistant/subsequentVisitAppointmentCnt/detail")
    Result<VisitAppointmentDetailVO> newSubsequentVisitAppointmentCntDetail(VisitAppointmentDataRequest request);

    @PostMapping("/inner/assistant/newSubsequentVisitCntDetail/detail")
    Result<ReconsultInfoVO> newSubsequentVisitCntDetail(VisitAppointmentRequest request);

    @PostMapping(value = "/inner/analyse/doctorTeam/new/dataInfo")
    TeamIndicatorsAllResponse getNewDoctorTeamDataInfo(DoctorTeamDataRequest request);

    @PostMapping(value = "/inner/analyse/doctorTeam/new/dataDetail")
    List<TeamIndicatorsDetailResponse> getNewDoctorTeamDataDetail(DoctorTeamDataRequest request);

    @PostMapping(value = "/inner/analyse/doctorTeam/member/snapshot")
    List<Long> getTeamMemberIdsSnapshot(DoctorTeamDataRequest request);

    @PostMapping(value = "/inner/analyse/doctorTeam/detail/list")
    Page<DoctorTeamSimpleDataResponse> listDoctorTeamSimpleData(DoctorTeamCommonRequest request);
    @GetMapping("/inner/assistant/getProjectDataByDateType")
    Result<ProjectDataDetailResponse> getProjectDataByDateType(@RequestParam(value = "projectCode") String projectCode,
                                                             @RequestParam(value = "statisticsDateType") Integer statisticsDateType);

    @GetMapping("/inner/assistant/getClinicalDataByDateType")
    Result<ClinicalDataResponse> getClinicalDataByDateType(@RequestParam(value = "projectCode") String projectCode,
                                                           @RequestParam(value = "statisticsDateType") Integer statisticsDateType);
}