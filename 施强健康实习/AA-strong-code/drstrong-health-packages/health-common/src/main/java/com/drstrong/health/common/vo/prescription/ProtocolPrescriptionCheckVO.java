package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "修改协定方使用状态前的校验VO")
public class ProtocolPrescriptionCheckVO {

    @ApiModelProperty(value = "校验结果：为false时 具体看后面的message")
    private Boolean result;

    @ApiModelProperty(value = "固定提示语")
    private String message;

    @ApiModelProperty(value = "下架提示语")
    private String shelfOffMessage;

    @ApiModelProperty(value = "库存不足提示语")
    private String stockLackMessage;

    @ApiModelProperty(value = "处方编号")
    private Integer prescriptionSn;

}
