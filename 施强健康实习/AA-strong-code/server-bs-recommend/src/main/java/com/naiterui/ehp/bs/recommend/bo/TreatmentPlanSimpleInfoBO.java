package com.naiterui.ehp.bs.recommend.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TreatmentPlanSimpleInfoBO {

    @ApiModelProperty("父处方编号")
    private String parentSn;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("过期时间")
    private Date expireAt;

}
