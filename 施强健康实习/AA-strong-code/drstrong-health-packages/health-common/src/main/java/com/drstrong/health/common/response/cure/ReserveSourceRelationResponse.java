package com.drstrong.health.common.response.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2024/8/12 11:13
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("4.1.15 订单支付结果查询 响应值")
public class ReserveSourceRelationResponse implements Serializable {
    private static final long serialVersionUID = 4290246894288823053L;

    private Long reserveId;

    private String reserveSn;

    private Integer businessType;

    private String businessId;
}
