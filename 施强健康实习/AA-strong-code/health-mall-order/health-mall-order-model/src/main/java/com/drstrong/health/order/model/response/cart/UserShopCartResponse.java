package com.drstrong.health.order.model.response.cart;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/1/8 19:29
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("用户购物车 返回值")
public class UserShopCartResponse implements Serializable {
    private static final long serialVersionUID = -4163953925342691175L;

    private Long doctorId;

    private Long ucDoctorId;

    private String doctorName;

    @ApiModelProperty("医生处方信息")
    private List<ShopCartRecommendInfoResponse> shopCartRecommendInfoList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("用户购物车处方信息")
    public static class ShopCartRecommendInfoResponse implements Serializable {
        private static final long serialVersionUID = -4163953925342691175L;

        @ApiModelProperty("购物车id集合")
        private List<Long> cartIds;

        private Long doctorId;

        private Long ucDoctorId;

        private String doctorName;

        private String patientName;

        @ApiModelProperty("联合处方编号")
        private String parentSerialNumber;

        @ApiModelProperty("互联网医院id")
        private Long agencyId;

        @ApiModelProperty("处方sku信息")
        private List<RecommendSkuInfoResponse> shopCartSkuInfoList;

        @ApiModelProperty("医药费（诊疗病程服务费+医生自设的费用），单位：分")
        private Long medicineFee;

        @ApiModelProperty("问诊费,单位:分")
        private Long consultationFee;

        @ApiModelProperty("治疗方案总价格（医药费+问诊费），单位：分")
        private Long treatmentPlanFee;

        @ApiModelProperty("创建时间")
        @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createTime;

        @ApiModelProperty("过期时间")
        @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private Date expireAt;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("处方sku信息")
    public static class RecommendSkuInfoResponse implements Serializable {
        private static final long serialVersionUID = -4163953925342691175L;

        @ApiModelProperty("子处方ID")
        private Long prescriptionId;

        @ApiModelProperty("子处方-处方编号")
        private String serialNumber;

        @ApiModelProperty("子处方类型(PrescriptionTypeEnum):1-西药,2-中药,21-协定方,3-健康辅助方")
        private Integer prescriptionType;

        private String skuCode;

        private String skuName;

        private String skuImage;

        @ApiModelProperty("购买数量")
        private BigDecimal quantity;

        @ApiModelProperty("商品实付单价,单位:元")
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal skuPayAmount;

        @ApiModelProperty("是否套餐")
        @Builder.Default
        private Boolean hasActivityPackage = Boolean.FALSE;
    }

}
