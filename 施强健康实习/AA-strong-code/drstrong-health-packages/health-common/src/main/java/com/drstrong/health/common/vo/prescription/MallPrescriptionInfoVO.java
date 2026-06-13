package com.drstrong.health.common.vo.prescription;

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
 * @description MallPrescriptionInfoVO
 * @since 2024/8/29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("【订单域】子处方实例详情")
public class MallPrescriptionInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("处方ID")
    private Long prescriptionId;

    @ApiModelProperty("处方编号")
    private String serialNumber;

    @ApiModelProperty("处方类型(PrescriptionTypeEnum):1-西药,2-中药,21-协定方,3-健康辅助方")
    private Integer prescriptionType;

    /**
     * 阳光化结算项目之后都走新政策逻辑,但为兼容老的购物车处方数据,后面改字段可废弃
     * true -> 非中药材都有政策,药品明细:西药都传skuCode,中药传skuId
     */
    @ApiModelProperty("处方是否走新政策逻辑")
    @Builder.Default
    private Boolean newPolicyFlag = Boolean.TRUE;

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;

    @ApiModelProperty("处方剂型:1-颗粒剂,2-丸剂,3-粉剂")
    private Integer dosageType;

    @ApiModelProperty("处方是否作废")
    @Builder.Default
    private Boolean invalidFlag = Boolean.FALSE;

    @ApiModelProperty("处方是否失效")
    @Builder.Default
    private Boolean expireFlag = Boolean.FALSE;

    @ApiModelProperty("处方是否购买")
    @Builder.Default
    private Boolean buyFlag = Boolean.FALSE;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生用户中心UCID")
    private Long ucDoctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者用户中心UCID")
    private Long ucPatientId;

    @ApiModelProperty("处方关联实例详情(协定方/推荐处方/健康用品/推荐套餐/单药品)")
    private List<PrescriptionDetailVO> prescriptionDetailVOList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方关联实例详情")
    public static class PrescriptionDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("处方业务类型 0:平台中药方,1:协定方,4:推荐处方,5:健康用品,6:推荐套餐,7:单药品")
        @Builder.Default
        private Integer prescriptionBusinessType = 0;

        @ApiModelProperty("处方业务编码:协定方编码/推荐处方编码/活动套餐编码")
        private String businessCode;

        @ApiModelProperty("【协定方/推荐处方/活动套餐/普通中药】购买数量(活动套餐可能存在小数)")
        private BigDecimal quantity;

        @ApiModelProperty("是否包含政策")
        @Builder.Default
        private Boolean policyFlag = Boolean.FALSE;

        @ApiModelProperty("处方实例明细")
        private List<MedicineDetailVO> medicineDetailVOList;

        @ApiModelProperty("【协定方】业务名称")
        private String businessName;

        @ApiModelProperty("【协定方】实例单价(分)")
        @Builder.Default
        private Long agreementPrice = 0L;

        @ApiModelProperty("【协定方】政策ID")
        private Long policyId;

        @ApiModelProperty("新版政策值")
        private String policyValueInfo;

        @ApiModelProperty("政策值额外信息 存科室医院等信息")
        private String policyExtendInfo;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方详情")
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
    }

}
