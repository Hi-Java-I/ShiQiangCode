package com.drstrong.health.order.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description AgreementWaitMakeAmountReq
 * @since 2024/7/17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AgreementOrderReq implements Serializable {

    private static final long serialVersionUID = -747362472766957432L;

    private List<AgreementInfo> agreementInfoList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AgreementInfo implements Serializable {

        @ApiModelProperty("协定编码")
        private String prescriptionSn;

        @ApiModelProperty("处方来源类型:1-平台,3-合作")
        private Integer sourceType;

        @ApiModelProperty("协定方起做数量 合作协定方才有该值")
        private Integer agreementStartMakingQuantity;
    }

}
