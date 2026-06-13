package com.drstrong.health.common.response.prescription;

import com.drstrong.health.common.request.prescription.RpMedicationInfoReq;
import com.drstrong.health.common.vo.mall.MedicationDefaultUsageVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;


/**
 * 药品匹配推荐VO
 *
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RpMatchResultResponse {

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生用户ID")
    private Long doctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("患者用户ID")
    private Long patientId;

    @ApiModelProperty("总价")
    private BigDecimal totalPrice;

    @ApiModelProperty("rp药品")
    private List<RpMedicationInfo> rpMedicationInfos;

    @ApiModelProperty(value = "存在符合套餐")
    private Boolean existMatchPackage = Boolean.FALSE;

    @ApiModelProperty(value = "存在符合套餐编码")
    private List<String> existMatchPackageCodes;

    @ApiModelProperty(value = "存在符合推荐方")
    private Boolean existMatchRecommendPrescription = Boolean.FALSE;

    @ApiModelProperty(value = "存在符合推荐方")
    private List<String> existMatchRecommendPrescriptionSns;

    @ApiModelProperty(value = "SKU默认用法用量")
    List<MedicationDefaultUsageVO> medicationDefaultUsages;

    @ApiModelProperty("药费")
    private BigDecimal drugFee;

    @ApiModelProperty("诊后病程服务费")
    private BigDecimal courseDiseaseServiceFee;

    @ApiModelProperty("问诊费")
    private BigDecimal consultationFee;

    @ApiModelProperty("服务包编码")
    private String servicePackageCode;

    @ApiModelProperty("总政策费用")
    private BigDecimal policyFee;

    @ApiModelProperty("政策优惠费用")
    private BigDecimal policyPreferentialFee;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RpMedicationInfo implements Serializable {
        @ApiModelProperty("推荐处方、协定方、套餐、单药品、健康用品")
        private Integer rpType;

        @ApiModelProperty("编码")
        private String rpCode;

        @ApiModelProperty("名称")
        private String rpName;

        @ApiModelProperty("数量")
        private Integer rpNum;

        @ApiModelProperty("上下架状态")
        private Integer rpState;

        @ApiModelProperty("sku单价")
        private BigDecimal price;

        @ApiModelProperty("库存数量")
        private Long stockQuantity;

        @ApiModelProperty("包含药品")
        private List<IncludingSku> includingSkuList;

        @ApiModelProperty("sku来源")
        private List<RpMedicationInfoReq.SkuSource> skuSourceList;


        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        @Builder
        public static class IncludingSku implements Serializable {

            @ApiModelProperty("skuId")
            private Long skuId;

            @ApiModelProperty("商品 sku 编码")
            private String skuCode;

            @ApiModelProperty("商品 sku 名称")
            private String skuName;

            @ApiModelProperty("商品 sku 数量")
            private Integer skuNum;

            @ApiModelProperty("库存数量")
            private Long stockQuantity;

            @ApiModelProperty("sku单价")
            private BigDecimal skuPrice;

            @ApiModelProperty("sku状态")
            private Integer skuState;

            @ApiModelProperty("商品类型")
            private Integer productType;
        }
    }
}
