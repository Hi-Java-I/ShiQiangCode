package com.drstrong.health.assistant.model.response.dataStatistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: zsy
 * @Date: 2024/8/31 9:37
 */
@Data
@ApiModel("成功服务患者数")
public class SuccessfulServicePatientResp implements Serializable {
    @ApiModelProperty("姓名")
    private String bd;
    @ApiModelProperty("成功服务患者人数")
    private BigDecimal patient_service_cnt;
}
