package com.naiterui.ehp.bs.doctor.service;

import cn.strong.common.base.Page;
import com.drstrong.health.common.vo.team.*;
import com.naiterui.ehp.bs.doctor.dto.DoctorDataDTO;
import com.naiterui.ehp.bs.doctor.reponse.bigData.CumulativeDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DoctorTeamDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DrugDoctorList;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/5/8
 */
public interface DataAnalyseNewService {

    List<DoctorTeamDataResponse> getDoctorDataByTime(Long doctorId, List<String> timeList);

    List<DoctorDataDTO> getDoctorDataAndTypeByTimeForCooperative(Long teamId, Long doctorId, Integer dataType, List<String> timeList);

    List<DoctorDataDTO> getDoctorDataAndTypeByTimeForService(Long teamId, Long doctorId, List<String> timeList);

    List<DoctorDataDTO> getDoctorDataAndTypeByTimeForSales(Long teamId, Long doctorId, List<String> timeList);

    CumulativeDataResponse getCumulativeDataByDoctorIds(String date, List<Long> doctorIds);

    List<DrugListResponse> getDrugDataByTeamIdAndTime(Long teamId, List<String> dateTime);

    List<DrugListResponse> getXdfDataByTeamIdAndTime(Long teamId, List<String> dateTime);

    List<DrugDoctorList> getDoctorDrug(Long teamId, String skuCode, List<String> dateTime);

    List<DrugDoctorList> getDoctorXdf(Long teamId, String xdfSn, List<String> dateTime);

    List<DoctorDataDTO> getDoctorDrugDate(Long teamId, String skuCode, List<String> dateTime);

    List<DoctorDataDTO> getDoctorXdfDate(Long teamId, String skuCode, List<String> dateTime);

    TeamIndicatorsAllResponse getNewDoctorTeamDataInfo(DoctorTeamDataRequest doctorTeamDataRequest);

    List<TeamIndicatorsDetailResponse> getNewDoctorTeamDataDetail(DoctorTeamDataRequest doctorTeamDataRequest);

    Page<DoctorTeamSimpleDataResponse> listDoctorTeamSimpleData(DoctorTeamCommonRequest request);

    List<Long> getTeamMemberIdsSnapshot(DoctorTeamDataRequest request);
}
