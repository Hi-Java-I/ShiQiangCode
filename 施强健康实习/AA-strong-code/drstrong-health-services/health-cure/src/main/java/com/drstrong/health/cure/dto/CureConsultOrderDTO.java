package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class CureConsultOrderDTO {


    public static final Long DEFAULT_ID= 0L;

    /**
     * 问诊id
     */
    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("问诊临时表id")
    private Long consultOrderRelationId;

    @ApiModelProperty("来源：0-公众号  1-微信小程序 2-app 3-支付宝小程序自费")
    private Integer originType;

}
