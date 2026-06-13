package com.naiterui.ehp.bs.cms.modules.recommend.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;




@Data
public class RecomSignStatusBO {

    @ApiModelProperty(value = "处方id")
    private Long recomId;

    @ApiModelProperty(value = "强制推荐标识 0:推荐未发送, 1:非强制推荐,2:强制推荐(不进行电子签名)")
    private Integer forceRecom;

    @ApiModelProperty(value = "医生电子签名状态(-1:不需要签名 0:未签名,1:已签名(含部分签名成功),2:签名失败)")
    private Integer doctorSignStatus;

    @ApiModelProperty(value = "药师电子签名状态(0:未签名,1:已签名)")
    private Integer pharmacistSignStatus;
}