package com.drstrong.health.order.model.request.cart;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartInfoRequest {

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "子处方信息")
    private List<BusinessInfo> businessInfoList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BusinessInfo {

        @ApiModelProperty(value = "子处方id")
        private Long businessId;

        @ApiModelProperty(value = "子处方类型 1西药 2中药 3健康辅助方 21协定方")
        private Integer businessType;
    }
}
