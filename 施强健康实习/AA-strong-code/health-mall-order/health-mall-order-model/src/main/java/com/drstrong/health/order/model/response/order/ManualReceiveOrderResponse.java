package com.drstrong.health.order.model.response.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2024/3/28 15:51
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("手动确认订单 响应值")
public class ManualReceiveOrderResponse implements Serializable {
    private static final long serialVersionUID = -6093252958626922246L;

    @ApiModelProperty("操作状态")
    private Boolean receiveOrderSuccess;

    @ApiModelProperty("操作状态为false时，返回对应的错误信息，用于前端提示给用户")
    private String errorMsg;
}
