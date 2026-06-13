package com.drstrong.health.common.vo.prescription;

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
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description TreatmentPlanInfoVO
 * @since 2025/1/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("治疗方案详情信息")
public class TreatmentPlanInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("联合处方编号")
    private String serialNumber;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生用户中心UCID")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者姓名-取处方上的")
    private String patientName;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者用户中心UCID")
    private Long ucPatientId;

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;

    @ApiModelProperty("服务包编码")
    private String servicePackageCode;

    @ApiModelProperty("服务包价格(分)")
    private Long servicePackageFee;

    @ApiModelProperty("新药费(分)")
    private Long medicineFee;

    @ApiModelProperty("政策费用(分)")
    private Long policyFee;

    @ApiModelProperty("服务取整费用(分)")
    private Long serviceRoundOffFee;

    @ApiModelProperty("医生自设费用(分)")
    private Long doctorSelfSetFee;

    @ApiModelProperty("治疗方案总价格(分)")
    private Long treatmentPlanFee;

    @ApiModelProperty("问诊费")
    private Long consultationFee;

    /**
     * 一个治疗方案对应多个子处方实例: 中药处方、西药处方、协定方、健康辅助方
     */
    @ApiModelProperty("治疗方案子处方信息")
    private List<PrescriptionDetailVO> prescriptionDetailList;

    @ApiModelProperty("创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ApiModelProperty("过期")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireAt;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方实例推荐方信息")
    public static class PrescriptionDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("处方ID")
        private Long prescriptionId;

        @ApiModelProperty("处方编号")
        private String serialNumber;

        @ApiModelProperty("处方类型(PrescriptionTypeEnum):1-西药,2-中药,21-协定方,3-健康辅助方")
        private Integer prescriptionType;

        @ApiModelProperty("处方是否作废")
        @Builder.Default
        private Boolean invalidFlag = Boolean.FALSE;

        @ApiModelProperty("处方是否失效")
        @Builder.Default
        private Boolean expireFlag = Boolean.FALSE;

        @ApiModelProperty("处方是否购买")
        @Builder.Default
        private Boolean buyFlag = Boolean.FALSE;

        @ApiModelProperty("处方剂型:1-颗粒剂,2-丸剂,3-粉剂")
        private Integer dosageType;

        /**
         * 子处方包含的的推荐方和药品信息: 协定方、活动套餐、西药、健康药品、推荐处方
         */
        @ApiModelProperty("子处方包含的推荐药品信息")
        private List<PrescriptionRecommendInfoVO> prescriptionRecommendInfoList;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方实例推荐药品详情")
    public static class PrescriptionRecommendInfoVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("处方业务类型: 0:普通中药方,1:协定方,4:推荐处方,5:健康用品,6:推荐套餐,7:单药品")
        @Builder.Default
        private Integer prescriptionBusinessType = 0;

        @ApiModelProperty("处方业务编码:协定方/活动套餐/推荐处方编码/商品编码")
        private String businessCode;

        @ApiModelProperty("【协定方/活动套餐/推荐处方/普通中药】购买数量(活动套餐可能存在小数)")
        private BigDecimal quantity;

        @ApiModelProperty("【协定方】业务名称")
        private String businessName;

        @ApiModelProperty("【协定方】政策ID")
        private Long policyId;

        @ApiModelProperty("新版政策值")
        private String policyValueInfo;

        @ApiModelProperty("政策值额外信息 存科室医院等信息")
        private String policyExtendInfo;

        @ApiModelProperty("药品销售费用信息")
        private SaleFeeInfo saleFeeInfo;

        /**
         * 推荐方的商品详情信息: 中药处方的药材明细、协定方的药材明细、活动套餐的商品明细
         */
        @ApiModelProperty("处方实例明细")
        private List<MedicineDetailVO> medicineDetailVOList;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("药品详情")
    public static class MedicineDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 兼容新老架构(中药使用)
         */
        @ApiModelProperty("skuId")
        private Long skuId;

        /**
         * 都为新架构(非中药使用)
         */
        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("商品数量(中药mg)")
        private Integer skuNum;

        @ApiModelProperty("政策ID")
        private Long policyId;

        @ApiModelProperty("新版政策值")
        private String policyValueInfo;

        @ApiModelProperty("政策值额外信息 存科室医院等信息")
        private String policyExtendInfo;

        @ApiModelProperty("药品销售费用信息")
        private SaleFeeInfo saleFeeInfo;
    }

    @AllArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("销售费用明细(分)")
    public static class SaleFeeInfo implements Serializable {

        @ApiModelProperty("商品/协定方店铺最新单价格(优惠前)")
        private BigDecimal storeLatestPrice;

        @ApiModelProperty("商品店铺最终单价(优惠后)")
        private BigDecimal storeFinalPrice;

        @ApiModelProperty("商品店铺最终总价(优惠后)")
        private BigDecimal storeFinalTotalPrice;

        @ApiModelProperty("单个新药费")
        private BigDecimal singleMedicineFee;

        @ApiModelProperty("新药费")
        private BigDecimal medicineFee;

        @ApiModelProperty("单个政策费用")
        private BigDecimal singlePolicyFee;

        @ApiModelProperty("政策费用")
        private BigDecimal policyFee;

        @ApiModelProperty("服务取整费用")
        private BigDecimal serviceRoundOffFee;

        @ApiModelProperty("政策优惠费用")
        private BigDecimal policyPreferentialFee;

        @ApiModelProperty("医生自设费用")
        private BigDecimal doctorSelfSetFee;

        @ApiModelProperty("产权费")
        private BigDecimal propertyFee;

        @ApiModelProperty("结算政策")
        private List<Long> policyInfoOwnerIds;

        @ApiModelProperty("结算政策指标")
        private String calculationDimensions;

        @ApiModelProperty("产权收益人ID")
        private Long propertyOwnerId;

        @ApiModelProperty("销售受益人ID")
        private Long ucDoctorId;

        @ApiModelProperty("医院ID")
        private Long hospitalId;

        @ApiModelProperty("科室ID")
        private Long departmentId;

        @ApiModelProperty("医生团队ID")
        private Long doctorTeamId;

        @ApiModelProperty("平摊比例 * 数量")
        private BigDecimal recommendPackageQuantity;

    }
}
