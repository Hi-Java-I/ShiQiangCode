package com.naiterui.ehp.bs.recommend.controller.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2024/8/29 19:50
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("作废处方的入参")
public class HealthRecommendInvalidRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty("消息id")
    private Long messageId;

    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("是否推送IM消息")
    private Boolean sendImMessage;
}
