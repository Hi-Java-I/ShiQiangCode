package com.naiterui.ehp.bs.doctor.remote.pro;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.newfivedata.DaServiceRequest;
import com.drstrong.health.common.request.newfivedata.MyDataDoctorRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentDataRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentRequest;
import com.drstrong.health.common.response.newfivedata.DaServiceDetailInfoResponse;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorResponse;
import com.drstrong.health.common.response.projectData.ClinicalDataResponse;
import com.drstrong.health.common.response.projectData.ProjectDataDetailResponse;
import com.drstrong.health.common.vo.workBench.ReconsultInfoVO;
import com.drstrong.health.common.vo.workBench.VisitAppointmentDetailVO;
import com.naiterui.ehp.bs.doctor.fegin.AssistantFeginClient;
import com.naiterui.ehp.bs.doctor.utils.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

@Component
@Slf4j
public class AssistantFeignPlus {

    @Resource
    private AssistantFeginClient assistantFeginClient;

    public MyDataDoctorResponse getDoctorNewFiveData(MyDataDoctorRequest myDataRequest) {
        try {
            log.info("获取医生新五数据入参：{}", JSON.toJSONString(myDataRequest));
            Result<MyDataDoctorResponse> doctorNewFiveData = assistantFeginClient.getDoctorNewFiveData(myDataRequest);
            LogUtil.logTrimmedResponse("获取医生新五数据出参：", doctorNewFiveData, 1000);
            return Optional.ofNullable(doctorNewFiveData).map(Result::getData).orElse(null);
        } catch (Exception e) {
            log.error("获取医生新五数据异常:", e);
            return null;
        }
    }

    public DaServiceDetailInfoResponse newServiceCntDetail(DaServiceRequest request) {
        try {
            log.info("新五项数据-医助服务人次详情入参：{}", JSON.toJSONString(request));
            Result<DaServiceDetailInfoResponse> daServiceDetailInfoResponseResult = assistantFeginClient.newServiceCntDetail(request);
            LogUtil.logTrimmedResponse("新五项数据-医助服务人次详情出参：", daServiceDetailInfoResponseResult, 1000);
            return Optional.ofNullable(daServiceDetailInfoResponseResult).map(Result::getData).orElse(new DaServiceDetailInfoResponse());
        } catch (Exception e) {
            log.error("新五项数据-医助服务人次详情异常:", e);
            return new DaServiceDetailInfoResponse();
        }
    }

    public VisitAppointmentDetailVO newSubsequentVisitAppointmentCntDetail(VisitAppointmentDataRequest request) {
        try {
            log.info("新五项数据-复诊确认数/复诊预约数详情入参：{}", JSON.toJSONString(request));
            Result<VisitAppointmentDetailVO> visitAppointmentDetailVO = assistantFeginClient.newSubsequentVisitAppointmentCntDetail(request);
            LogUtil.logTrimmedResponse("新五项数据-复诊确认数/复诊预约数详情出参：", visitAppointmentDetailVO, 1000);
            return Optional.ofNullable(visitAppointmentDetailVO).map(Result::getData).orElse(new VisitAppointmentDetailVO());
        } catch (Exception e) {
            log.error("新五项数据-复诊确认数/复诊预约数详情异常:", e);
            return new VisitAppointmentDetailVO();
        }
    }

    public ReconsultInfoVO newSubsequentVisitCntDetail(VisitAppointmentRequest request) {
        try {
            log.info("新五项数据-复诊数详情入参：{}", JSON.toJSONString(request));
            Result<ReconsultInfoVO> visitAppointmentDetailVO = assistantFeginClient.newSubsequentVisitCntDetail(request);
            LogUtil.logTrimmedResponse("新五项数据-复诊数详情出参：", visitAppointmentDetailVO, 1000);
            return Optional.ofNullable(visitAppointmentDetailVO).map(Result::getData).orElse(new ReconsultInfoVO());
        } catch (Exception e) {
            log.error("新五项数据-复诊数详情异常:", e);
            return new ReconsultInfoVO();
        }
    }

    public ProjectDataDetailResponse getProjectDataByDateType(String projectCode, Integer statisticsDateType) {
        log.info("getProjectDataByDateType projectCode:{}---statisticsDateType:{}", projectCode, statisticsDateType);
        try {
            Result<ProjectDataDetailResponse> result = assistantFeginClient.getProjectDataByDateType(projectCode, statisticsDateType);
            LogUtil.logTrimmedResponse("项目数据详情出参：", result, 1000);
            return Optional.ofNullable(result).map(Result::getData).orElse(new ProjectDataDetailResponse());
        } catch (Exception e) {
            log.error("项目数据详情异常:", e);
            return new ProjectDataDetailResponse();
        }
    }

    public ClinicalDataResponse getClinicalDataByDateType(String projectCode, Integer statisticsDateType) {
        log.info("getClinicalDataByDateType projectCode:{}---statisticsDateType:{}", projectCode, statisticsDateType);
        try {
            Result<ClinicalDataResponse> result = assistantFeginClient.getClinicalDataByDateType(projectCode, statisticsDateType);
            LogUtil.logTrimmedResponse("临床数据详情出参：", result, 1000);
            return Optional.ofNullable(result).map(Result::getData).orElse(new ClinicalDataResponse());
        } catch (Exception e) {
            log.error("项目数据详情异常:", e);
            return new ClinicalDataResponse();
        }
    }

}
