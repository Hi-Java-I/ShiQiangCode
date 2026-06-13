package com.drstrong.health.common.vo.team;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/23
 */
@Data
@ApiModel("我的数据出参")
public class MyDataResponse {

    @ApiModelProperty(value = "问诊预约数")
    private BigDecimal interviewCnt = BigDecimal.ZERO;

    @ApiModelProperty(value = "服务患者数")
    private BigDecimal servicePatientCnt = BigDecimal.ZERO;

    @ApiModelProperty(value = "病历建档数")
    private BigDecimal caseRecordPatientCnt = BigDecimal.ZERO;

    @ApiModelProperty(value = "开具处方数")
    private BigDecimal recomCnt = BigDecimal.ZERO;

    @ApiModelProperty(value = "累计患者满意度")
    private BigDecimal satisfactionCnt = BigDecimal.ZERO;

    @ApiModelProperty(value = "累计患者赠送锦旗")
    private BigDecimal flagCnt = BigDecimal.ZERO;

    @ApiModelProperty(value = "复诊预约数")
    private BigDecimal visitAppointmentCnt = BigDecimal.ZERO;

}
