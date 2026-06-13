package com.naiterui.ehp.bs.doctor.dao.cooperation.hospital;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.common.vo.team.DrugListResponse;
import com.naiterui.ehp.bs.doctor.constants.DBName;
import com.naiterui.ehp.bs.doctor.dto.DoctorDataDTO;
import com.naiterui.ehp.bs.doctor.reponse.bigData.CumulativeDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DoctorTeamDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DrugDoctorList;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@DS(DBName.ANALYSE)
public interface DataAnalyNewMapper {

    List<DoctorTeamDataResponse> getDoctorDataByTime(@Param("doctorId") Long doctorId, @Param("timeList") List<String> timeList);

    List<DoctorDataDTO> getDoctorDataAndTypeByTimeForCooperative(@Param("teamId") Long teamId, @Param("doctorId") Long doctorId, @Param("dataType") Integer dataType, @Param("timeList") List<String> timeList);

    List<DoctorDataDTO> getDoctorDataAndTypeByTimeForService(@Param("teamId") Long teamId, @Param("doctorId") Long doctorId, @Param("timeList") List<String> timeList);

    List<DoctorDataDTO> getDoctorDataAndTypeByTimeForSales(@Param("teamId") Long teamId, @Param("doctorId") Long doctorId, @Param("timeList") List<String> timeList);

    CumulativeDataResponse getCumulativeDataByDoctorIds(@Param("date") String date, @Param("doctorIds") List<Long> doctorIds);

    @Deprecated
    List<DrugListResponse> getDrugDataByTeamIdAndTime(@Param("teamId") Long teamId, @Param("timeList") List<String> dateTime);

    @Deprecated
    List<DrugDoctorList> getDoctorDrug(@Param("teamId") Long teamId, @Param("skuId") Long skuId, @Param("timeList") List<String> dateTime);

    @Deprecated
    List<DoctorDataDTO> getDoctorDrugDate(@Param("teamId") Long teamId, @Param("skuId") Long skuId, @Param("timeList") List<String> dateTime);
}
