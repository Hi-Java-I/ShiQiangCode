package com.drstrong.health.assistant.model.response.dataStatistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: zsy
 * @Date: 2024/8/31 9:34
 */
@Data
@ApiModel("成功服务医生人数")
public class SuccessfulServiceDoctorResp implements Serializable {
    @ApiModelProperty("姓名")
    private String bd;
    @ApiModelProperty("成功服务医生人数")
    private BigDecimal doctor_service_cnt;
}
