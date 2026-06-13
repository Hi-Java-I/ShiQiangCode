package com.naiterui.ehp.bs.recommend.vo.require;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/9/15
 */
@Data
@ApiModel("销售端-续方申请")
public class InMedicationRequireVO {

    @ApiModelProperty("续方id")
    private Long recomId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("上次处方时间（续方发起原处方开具时间）")
    private String recomDateStr;

    @ApiModelProperty("续方申请时间")
    private String continueDateStr;

    @ApiModelProperty("原推荐单id")
    private Long formerRecommendId;

}
