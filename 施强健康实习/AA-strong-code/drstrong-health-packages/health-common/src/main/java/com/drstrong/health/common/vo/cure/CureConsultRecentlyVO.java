package com.drstrong.health.common.vo.cure;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel()
public class CureConsultRecentlyVO extends CureConsultVO {

    @ApiModelProperty("问诊id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long consultId;

    @ApiModelProperty("问诊类型：0图文问诊、1音视频问诊、2电话咨询")
    private Integer consultType;

    @ApiModelProperty("原始配置时长")
    private Long originalDuration;

    @ApiModelProperty("原始配置次数(-1表示无限次)")
    private Long originalTimes;

    @ApiModelProperty(notes = "价格")
    private Integer price;

    @ApiModelProperty(notes = "是否免费,0免费 1收费")
    private Integer free;

    @ApiModelProperty("应付金额")
    private Integer shouldPayAmount;

    @ApiModelProperty("优惠金额")
    private Integer discountAmount;

    @ApiModelProperty("实付金额")
    private Integer realPayAmount;

    @ApiModelProperty("时间")
    private Date timeDate;

}
