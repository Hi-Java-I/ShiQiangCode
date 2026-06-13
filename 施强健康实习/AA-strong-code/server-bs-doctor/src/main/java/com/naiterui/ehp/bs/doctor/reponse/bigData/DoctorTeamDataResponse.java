package com.naiterui.ehp.bs.doctor.reponse.bigData;

import cn.hutool.core.collection.CollectionUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ads_huihui_cooperative_hospital_screen_stat
 *
 * @author gujiadi@cnstrong.cn
 * @date 2023/3/15
 */
@Data
@ApiModel("大数据-医生数据")
public class DoctorTeamDataResponse {

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("问诊预约数")
    private BigDecimal interviewCnt = BigDecimal.ZERO;

    @ApiModelProperty("线下门诊预约数")
    private BigDecimal offlineInterviewCnt = BigDecimal.ZERO;

    @ApiModelProperty("服务患者数")
    private BigDecimal servicePatientCnt = BigDecimal.ZERO;

    @ApiModelProperty("新增患者数")
    private BigDecimal patientCnt = BigDecimal.ZERO;

    @ApiModelProperty("病历建档数")
    private BigDecimal caseRecordPatientCnt = BigDecimal.ZERO;

    @ApiModelProperty("随访量表收集数")
    private BigDecimal scaleCnt = BigDecimal.ZERO;

    @ApiModelProperty("开具处方数")
    private BigDecimal recomCnt = BigDecimal.ZERO;

    @ApiModelProperty("已购处方数")
    private BigDecimal recomBuyCnt = BigDecimal.ZERO;

    /**
     * 数据求和
     */
    public static DoctorTeamDataResponse sumDoctorTeamDataResponseList(List<DoctorTeamDataResponse> list) {
        DoctorTeamDataResponse result = new DoctorTeamDataResponse();
        if (list == null || list.isEmpty()) {
            return result;
        }
        result.setInterviewCnt(list.stream().map(DoctorTeamDataResponse::getInterviewCnt)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setOfflineInterviewCnt(list.stream().map(DoctorTeamDataResponse::getOfflineInterviewCnt)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setServicePatientCnt(list.stream().map(DoctorTeamDataResponse::getServicePatientCnt)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setPatientCnt(list.stream().map(DoctorTeamDataResponse::getPatientCnt)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setCaseRecordPatientCnt(list.stream().map(DoctorTeamDataResponse::getCaseRecordPatientCnt)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setScaleCnt(list.stream().map(DoctorTeamDataResponse::getScaleCnt)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setRecomCnt(list.stream().map(DoctorTeamDataResponse::getRecomCnt)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setRecomBuyCnt(list.stream().map(DoctorTeamDataResponse::getRecomBuyCnt)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        return result;
    }

    public static List<DoctorTeamDataResponse> sumByDoctor(List<DoctorTeamDataResponse> list) {
        List<DoctorTeamDataResponse> result = new ArrayList<>();
        if (CollectionUtil.isEmpty(list)) {
            return result;
        }

        // 按医生分组
        Map<Long, List<DoctorTeamDataResponse>> map = list.stream().collect(Collectors.groupingBy(DoctorTeamDataResponse::getDoctorId));

        map.forEach((key, value) -> {
            DoctorTeamDataResponse doctorTeamDataResponse = DoctorTeamDataResponse.sumDoctorTeamDataResponseList(value);
            doctorTeamDataResponse.setDoctorId(key);
            doctorTeamDataResponse.setDoctorName(value.get(0).getDoctorName());
            result.add(doctorTeamDataResponse);
        });

        return result;
    }
}
