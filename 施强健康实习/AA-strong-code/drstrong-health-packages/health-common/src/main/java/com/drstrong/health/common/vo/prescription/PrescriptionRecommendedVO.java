package com.drstrong.health.common.vo.prescription;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.SkuCanStockDTO;
import com.drstrong.health.common.vo.recom.UsageDetailDTO;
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
 * @description PrescriptionRecommendedListVO
 * @since 2024/8/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("【医生端】开方推荐列表响应体")
public class PrescriptionRecommendedVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("业务名称(协定方名称/推荐处方名称/套餐名称/商品名称)")
    private String businessName;

    @ApiModelProperty("业务ID(协定方ID/推荐处方ID/套餐ID/商品ID)")
    private Long id;

    @ApiModelProperty("业务编码(协定方编码/推荐处方编码/套餐编码/商品编码)")
    private String businessCode;

    @ApiModelProperty("推荐处方业务类型 1:协定方,4:推荐处方,5:健康用品,6:推荐套餐,7:单药品,10:联合用药")
    private Integer prescriptionBusinessType;

    @ApiModelProperty("推荐处方业务子类型")
    private Integer prescriptionBusinessSubType;

    @ApiModelProperty("(仅后端排序使用)推荐处方业务排序类型:RecommendPrescriptionSortTypeEnum")
    private Integer prescriptionSortType;

    @ApiModelProperty("关联ID(协定方-联合用药ID)")
    private Long associatedId;

    @ApiModelProperty("推荐药品总金额(元)")
    @Builder.Default
    private BigDecimal totalPrice = BigDecimal.ZERO;

    @ApiModelProperty("推荐药品金额(元)")
    @Builder.Default
    private BigDecimal price = BigDecimal.ZERO;

    @ApiModelProperty("推荐数量")
    @Builder.Default
    private Integer recommendedAmount = 1;

    @ApiModelProperty("用药周期")
    @Builder.Default
    private String medicalCycle = CharSequenceUtil.EMPTY;

    @ApiModelProperty("药品明细信息【推荐处方/活动套餐/单药品】")
    private List<RecommendedDetailVO> recommendedDetailVOList;

    @ApiModelProperty("协定方明细信息")
    private List<PrescriptionVO> prescriptionVOList;

    @ApiModelProperty("推荐排序权重")
    private Integer suggestWeight;

    @ApiModelProperty("协定方内部排序顺序")
    @Builder.Default
    private Integer protocolSortNumber = 1;

    @ApiModelProperty("关联的推荐药品")
    private List<PrescriptionRecommendedVO> relationPrescriptionRecommendedVOList;

    @ApiModelProperty("【协定方】发货提示信息")
    private String deliveryPromptMessage;

    @Deprecated
    @ApiModelProperty("【协定方】本批单数信息")
    private Integer thisBatchOrderCountInfo;

    @Deprecated
    @ApiModelProperty("【协定方】起做数量")
    private Integer agreementStartMakingQuantity;

    @ApiModelProperty("有效率/治愈率")
    private EffectiveRateVO effectiveRateVO;

    @ApiModelProperty("(仅后端排序使用)是否属于主诊断，true属于，false不属于")
    @Builder.Default
    private Boolean fromMainDiagnosis = Boolean.FALSE;

    @ApiModelProperty("关联项目ID列表")
    private List<Long> projectIds;

    @ApiModelProperty("关联的项目模板推荐方SN")
    private List<String> relationCombinationSnList;

    @ApiModelProperty("(仅后端排序使用)项目间的排序去重")
    @Builder.Default
    private Long projectSort = 0L;

    @ApiModelProperty("诊断信息")
    private List<DiagnosisVO> diagnosesVOList;

    @ApiModelProperty("证型信息")
    private List<DiagnosisVO> chineseDiagnosisVOList;

    @ApiModelProperty("互联网医院ID，1海南，2桐庐")
    private Integer agencyId;

    @ApiModelProperty("是否是虚拟推荐方，true是，false不是")
    private Boolean virtualCombinationFlag = Boolean.FALSE;

    @ApiModelProperty("关联的上一次治疗方案SN（虚拟推荐方关联）")
    private String associationInstanceSn;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("推荐方药品明细信息")
    public static class RecommendedDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("sku状态")
        private Integer skuStatus;

        @ApiModelProperty("药品类型: 1:西药,4:健康药品,5:中成药,7:协定方")
        private Integer productType;

        @ApiModelProperty("药品数量")
        @Builder.Default
        private Integer quantity = 1;

        @ApiModelProperty("药品价格(元)")
        private BigDecimal price;

        @ApiModelProperty("sku图片")
        private String imageUrl;

        @ApiModelProperty("sku政策标签信息")
        private List<SkuLabelInfoVO> skuLabelInfoVOList;

        @ApiModelProperty("sku库存信息")
        private List<SkuCanStockDTO> skuCanStockDTOList;

        @ApiModelProperty("用法用量")
        private UsageDetailDTO medicationDefaultUsageVO;

        @ApiModelProperty("用法用量(每1日3次,每次1粒,饭前口服,周期1天)")
        private String usageInfo;

        @ApiModelProperty("是否使用套餐")
        private Boolean activityPackageFlag = Boolean.FALSE;

        @ApiModelProperty("套餐编码")
        private String activityPackageCode;

        @ApiModelProperty("套餐名称")
        private String activityPackageName;

        @ApiModelProperty("有效率/治愈率")
        private EffectiveRateVO effectiveRateVO;

        @ApiModelProperty("药品关联推荐处方Code")
        private String associationRecommendedCode;

        @ApiModelProperty("药品关联推荐处方份数")
        private Integer associationRecommendedQuantity;
    }
}
