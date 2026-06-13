package com.drstrong.health.order.model.dto.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * 允许的支付方式
 *
 * @author liuqiuyi
 * @date 2023/10/31 11:18
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("允许的支付方式")
public class AllowPayMethodDTO implements Serializable {
    private static final long serialVersionUID = 3983245446359620941L;

    @ApiModelProperty("允许的支付方式code，参照payment的类com.drstrong.health.payment.constants.ChannelType")
    private Set<Integer> allowPayMethodCode;

    @ApiModelProperty("禁止的支付方式及原因")
    private List<ProhibitPayMethodDetail> prohibitPayMethodDetailList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("禁止的支付方式及原因")
    public static class ProhibitPayMethodDetail implements Serializable {
        private static final long serialVersionUID = -3964913002167333733L;

        @ApiModelProperty("支付方式code，参照payment的类com.drstrong.health.payment.constants.ChannelType")
        private Integer payMethodCode;

        @ApiModelProperty("禁止使用的原因")
        private String prohibitDetailMessage;
    }
}
