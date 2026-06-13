package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ConsultDoctorStatisticsVO {

    @ApiModelProperty(value = "年-月")
    private String date;

    @ApiModelProperty(value = "问诊数")
    private Integer consultCnt;

    @ApiModelProperty(value = "积分")
    private Long score;

    @ApiModelProperty(value = "医助服务人次")
    private Integer doctorAssistantServiceCnt;

    @ApiModelProperty(value = "问诊列表")
    private List<ConsultDoctorStatisticsDetailVO> consultList;

}
