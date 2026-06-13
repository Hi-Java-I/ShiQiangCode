package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName ProcessingWorkOrderV2VO
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/9 13:56
 */
@Data
@ApiModel("处理中工单信息")
public class ProcessingWorkOrderV2VO implements Serializable {
    private static final long serialVersionUID = 202407091357523523L;

    @ApiModelProperty("处理中工单")
    private List<ProcessingWorkOrderVO> processingWorkOrderVOList;

    @ApiModelProperty("处理中工单数量")
    private Integer num;

    @ApiModelProperty("处理中手动工单数量")
    private Integer manualNum;

    @ApiModelProperty("处理中自动工单数量")
    private Integer autoNum;

    @ApiModelProperty("限制挂起数量")
    private Integer workOrderSuspendNumberLimit;
}
