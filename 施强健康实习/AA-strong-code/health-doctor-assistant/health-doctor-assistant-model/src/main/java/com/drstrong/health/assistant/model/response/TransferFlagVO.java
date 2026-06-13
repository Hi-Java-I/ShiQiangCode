package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @since 2022/3/25
 */
@Data
@ApiModel("转交结果")
public class TransferFlagVO {

    @ApiModelProperty("转交成功工单id集合")
    private List<Long> successWorkOrderId;

    @ApiModelProperty("过期工单id集合")
    private List<Long> failWorkOrderId;

}
