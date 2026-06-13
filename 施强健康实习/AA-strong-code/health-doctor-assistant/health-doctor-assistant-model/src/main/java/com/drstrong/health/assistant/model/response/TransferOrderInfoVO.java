package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/3/25
 */
@Data
@ApiModel("转交工单信息")
public class TransferOrderInfoVO {

    @ApiModelProperty("发起人")
    private String transferLaunch;

    @ApiModelProperty("转交对象")
    private String transferAllot;

    @ApiModelProperty("转交备注")
    private String transferRemark;

    @ApiModelProperty(value = "若查询转交工单返回转交人id，否则返回发起人id", hidden = true)
    private Long ucUserId;

}
