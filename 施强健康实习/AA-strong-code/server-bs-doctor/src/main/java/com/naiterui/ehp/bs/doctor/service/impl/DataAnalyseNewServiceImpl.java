package com.naiterui.ehp.bs.doctor.service.impl;

import cn.strong.common.base.Page;
import com.drstrong.health.common.vo.team.*;
import com.naiterui.ehp.bs.doctor.dto.DoctorDataDTO;
import com.naiterui.ehp.bs.doctor.fegin.AssistantFeginClient;
import com.naiterui.ehp.bs.doctor.reponse.bigData.CumulativeDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DoctorTeamDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DrugDoctorList;
import com.naiterui.ehp.bs.doctor.service.DataAnalyseNewService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/5/8
 */
@Service
public class DataAnalyseNewServiceImpl implements DataAnalyseNewService {

    @Resource
    AssistantFeginClient assistantFeginClient;

    @Override
    public List<DoctorTeamDataResponse> getDoctorDataByTime(Long doctorId, List<String> timeList) {
        return assistantFeginClient.getDoctorDataByTime(doctorId, timeList);
    }

    @Override
    public List<DoctorDataDTO> getDoctorDataAndTypeByTimeForCooperative(Long teamId, Long doctorId, Integer dataType, List<String> timeList) {
        return assistantFeginClient.getDoctorDataAndTypeByTimeForCooperative(teamId, doctorId, dataType, timeList);
    }

    @Override
    public List<DoctorDataDTO> getDoctorDataAndTypeByTimeForService(Long teamId, Long doctorId, List<String> timeList) {
        return assistantFeginClient.getDoctorDataAndTypeByTimeForService(teamId, doctorId, timeList);
    }

    @Override
    public List<DoctorDataDTO> getDoctorDataAndTypeByTimeForSales(Long teamId, Long doctorId, List<String> timeList) {
        return assistantFeginClient.getDoctorDataAndTypeByTimeForSales(teamId, doctorId, timeList);
    }

    @Override
    public CumulativeDataResponse getCumulativeDataByDoctorIds(String date, List<Long> doctorIds) {
        return assistantFeginClient.getCumulativeDataByDoctorIds(date, doctorIds);
    }

    @Override
    public List<DrugListResponse> getDrugDataByTeamIdAndTime(Long teamId, List<String> dateTime) {
        return assistantFeginClient.getDrugDataByTeamIdAndTime(teamId, dateTime);
    }

    @Override
    public List<DrugListResponse> getXdfDataByTeamIdAndTime(Long teamId, List<String> dateTime) {
        return assistantFeginClient.getXdfDataByTeamIdAndTime(teamId, dateTime);
    }

    @Override
    public List<DrugDoctorList> getDoctorDrug(Long teamId, String skuCode, List<String> dateTime) {
        return assistantFeginClient.getDoctorDrug(teamId, skuCode, dateTime);
    }

    @Override
    public List<DrugDoctorList> getDoctorXdf(Long teamId, String xdfSn, List<String> dateTime) {
        return assistantFeginClient.getDoctorXdf(teamId, xdfSn, dateTime);
    }

    @Override
    public List<DoctorDataDTO> getDoctorDrugDate(Long teamId, String skuCode, List<String> dateTime) {
        return assistantFeginClient.getDoctorDrugDate(teamId, skuCode, dateTime);
    }

    @Override
    public List<DoctorDataDTO> getDoctorXdfDate(Long teamId, String skuCode, List<String> dateTime) {
        return assistantFeginClient.getDoctorXdfDate(teamId, skuCode, dateTime);
    }

    @Override
    public TeamIndicatorsAllResponse getNewDoctorTeamDataInfo(DoctorTeamDataRequest request) {
        return assistantFeginClient.getNewDoctorTeamDataInfo(request);
    }

    @Override
    public List<TeamIndicatorsDetailResponse> getNewDoctorTeamDataDetail(DoctorTeamDataRequest request) {
        return assistantFeginClient.getNewDoctorTeamDataDetail(request);
    }

    @Override
    public Page<DoctorTeamSimpleDataResponse> listDoctorTeamSimpleData(DoctorTeamCommonRequest request) {

        return assistantFeginClient.listDoctorTeamSimpleData(request);
    }

    @Override
    public List<Long> getTeamMemberIdsSnapshot(DoctorTeamDataRequest request) {
        return assistantFeginClient.getTeamMemberIdsSnapshot(request);
    }
}
