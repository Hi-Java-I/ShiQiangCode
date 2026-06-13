package com.naiterui.ehp.bs.doctor.reponse.bigData;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * ads_huihui_cooperative_hospital_screen_stat
 *
 * @author gujiadi@cnstrong.cn
 * @date 2023/3/15
 */
@Data
@ApiModel("大数据-医生累积数据")
public class CumulativeDataResponse {

    @ApiModelProperty("累计患者满意度")
    private BigDecimal satisfactionScore;

    @ApiModelProperty("患者打分人数")
    private BigDecimal satisfactionCnt;

    @ApiModelProperty("累计患者赠送锦旗")
    private BigDecimal flagCnt;

}
