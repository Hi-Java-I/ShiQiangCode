package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author huangpeng
 * @description TreatmentPlanDetailInfo
 * @since 2025/1/11
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("治疗方案药品详情信息(确认订单页展示)")
public class TreatmentPlanDetailInfo implements Serializable {

    private static final long serialVersionUID = 1122124980819558430L;

    @ApiModelProperty("联合处方编号")
    private String serialNumber;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生用户中心UCID")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("价格信息(单位元)")
    private PriceInfo priceInfo;

    @ApiModelProperty("治疗方案商品详情信息(药品信息)")
    private List<SkuDetail> skuDetailList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("处方药品详情")
    public static class SkuDetail implements Serializable {

        private static final long serialVersionUID = 1122124978881558430L;

        @ApiModelProperty("处方类型")
        private Integer recommendType;

        @ApiModelProperty("skuID")
        private Long skuId;

        @ApiModelProperty("sku编码")
        private String skuCode;

        @ApiModelProperty("sku名称|协定方名称")
        private String skuName;

        @ApiModelProperty("商品类型")
        private Integer productType;

        @ApiModelProperty("购买数量")
        private Integer quantity;

        /**
         * 协定方 || 中药  : 商品总实付价格
         * 健康药品 || 西药  : 商品实付单价
         */
        @ApiModelProperty("商品价格,单位:元")
        private BigDecimal skuPayAmount;

        @ApiModelProperty("商品图片")
        private List<String> imageUrlList;

        @ApiModelProperty("处方药标识 1-处方药 2-OTC")
        private Integer rx;

        @ApiModelProperty("【协定方】预计发货时间提醒消息")
        private String agreementDeliveryMessage;

        @ApiModelProperty("【协定方】预计发货时间提醒消息详情")
        private String agreementDeliveryDetailMessage;

        @ApiModelProperty("错误信息")
        private String errorMessage;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("治疗方案的价格信息(单位元,用作前端展示)")
    public static class PriceInfo implements Serializable {

        @ApiModelProperty("问诊费")
        @Builder.Default
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal consultationFee = BigDecimal.ZERO;

        @ApiModelProperty("总价(元)")
        @Builder.Default
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal totalAmount = BigDecimal.ZERO;

        @ApiModelProperty("医药费")
        @Builder.Default
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal medicineFee = BigDecimal.ZERO;
    }

}
