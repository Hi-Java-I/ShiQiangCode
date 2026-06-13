package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Date;

@ApiModel(value = "处方签名记录")
@Data
public class MedicationRecomSignRecordVO {

    /**
     * 签名状态
     */
    @ApiModelProperty(value = "签名状态，0:正常、1:异常、2:补签")
    private Integer signStatus;


    /**
     * 补签状态
     */
    @ApiModelProperty(value = "签名状态，0:默认、1:待补签、2:已补签")
    private Integer signRemedyStatus;

    /**
     * 签名时间
     */
    @ApiModelProperty(value = "签名时间")
    private Date signTime;
}
