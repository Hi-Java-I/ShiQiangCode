package com.drstrong.health.common.vo.prescription;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.recom.ChineseUsageDosageVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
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
 * @description PrescriptionRecommendedDetailVO
 * @since 2024/8/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("【医生端】推荐药品详情响应体")
public class PrescriptionRecommendedDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("业务名称(协定方名称/推荐处方名称/套餐名称/商品名称)")
    private String businessName;

    @ApiModelProperty("业务编码(协定方编码/推荐处方编码/套餐编码/商品编码)")
    private String businessCode;

    @ApiModelProperty("推荐方id")
    private Long combinationId;

    @ApiModelProperty("推荐处方业务类型 1:协定方,4:推荐处方,5:健康用品,6:推荐套餐,7:单药品")
    private Integer prescriptionBusinessType;

    @ApiModelProperty("推荐处方业务子类型")
    private Integer prescriptionBusinessSubType;

    @ApiModelProperty("推荐数量")
    @Builder.Default
    private Integer recommendedAmount = 1;

    @ApiModelProperty("推荐药品总金额(元)")
    @Builder.Default
    private BigDecimal totalPrice = BigDecimal.ZERO;

    @ApiModelProperty("推荐药品金额(元)")
    @Builder.Default
    private BigDecimal price = BigDecimal.ZERO;

    @ApiModelProperty("关联ID(协定方-联合用药ID)")
    private Long associatedId;

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    private Integer sourceType;

    @ApiModelProperty("西医诊断")
    private List<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty("中医证型")
    private List<DiagnosisVO> chineseDiagnoses;

    @ApiModelProperty("【协定方】适用人群")
    private String indications;

    @ApiModelProperty("【协定方】用法用量")
    private ChineseUsageDosageVO usageDosage;

    @ApiModelProperty("【协定方】剂型名称")
    private String dosageTypeStr;

    @ApiModelProperty("【协定方】用药周期")
    @Builder.Default
    private String medicalCycle = CharSequenceUtil.EMPTY;

    @ApiModelProperty("【协定方】嘱托")
    private List<String> taboo;

    @ApiModelProperty("推荐用药明细信息")
    private List<RecommendedDetailVO> recommendedDetailVOList;

    @ApiModelProperty("协定方明细信息")
    private List<PrescriptionVO> prescriptionVOList;

    @ApiModelProperty("关联的推荐药品")
    private List<PrescriptionRecommendedDetailVO> relationPrescriptionRecommendedVOList;

    @ApiModelProperty("处方开具次数")
    private Integer frequency;

    @ApiModelProperty("修改次数")
    private Integer modifyFrequency;

    @ApiModelProperty("医生使用次数")
    private Integer doctorUseNum;

    @ApiModelProperty("有效率")
    private String effectiveRate;

    @ApiModelProperty("参考文献")
    private List<BibliographyVO> bibliography;

    @ApiModelProperty("推荐理由")
    private String recomReason;

    @ApiModelProperty("【协定方】来源备注")
    private String sourceRemark;

    @ApiModelProperty("【协定方】医嘱")
    private String advice;

    @ApiModelProperty("【协定方】功效")
    private String efficacy;

    @ApiModelProperty("【协定方】发货提示信息")
    private String deliveryPromptMessage;

    @ApiModelProperty("【协定方】仅本人可见(当合作协定方时且查看人为产权人)")
    private Boolean visibleMyself;

    @ApiModelProperty("【协定方】成分信息(为空表示不可见)")
    private List<AgreementIngredientInfoVO> ingredientInfo;

    @ApiModelProperty("【协定方】图标信息")
    private String iconInfo;

    @ApiModelProperty("【推荐处方】单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("【推荐处方】建议周期文案")
    private String suggestionCycleStr;

    @ApiModelProperty("【推荐处方】作废状态:0 正常 1 作废")
    private Integer invalid;

    @ApiModelProperty("已服用疗程")
    private String completedCourse;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("职级:0-医师,1-副主任医师,2-主任医师,3-主治医师,4-主院医师")
    private String title;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @Deprecated
    @ApiModelProperty("【协定方】本批单数信息")
    private Integer thisBatchOrderCountInfo;

    @Deprecated
    @ApiModelProperty("【协定方】起做数量")
    private Integer agreementStartMakingQuantity;

    @ApiModelProperty("推荐处方 0默认 1不带入诊断")
    private Integer diagnosisSpecialType;

    @ApiModelProperty("推荐处方 0默认 1不带入证型")
    private Integer syndromeSpecialType;

    @ApiModelProperty("调整有效率百分比str")
    private String validAdjustRateStr;

    @ApiModelProperty("调整治愈率百分比str")
    private String cureAdjustRateStr;

    @ApiModelProperty("有效率/治愈率")
    private EffectiveRateVO effectiveRateVO;

    @ApiModelProperty("删除标识")
    private Integer delFlag;;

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

        @ApiModelProperty("药品类型: 1:西药,4:健康药品")
        private Integer productType;

        @ApiModelProperty("药品数量")
        @Builder.Default
        private Integer quantity = 1;

        @ApiModelProperty("药品价格(元)")
        @Builder.Default
        private BigDecimal price = BigDecimal.ZERO;

        @ApiModelProperty("sku图片")
        private String imageUrl;

        @ApiModelProperty("sku政策标签信息")
        private List<SkuLabelInfoVO> skuLabelInfoVOList;

        @ApiModelProperty("用法用量")
        private MedicineUsageDetailVO usageDetailVO;

        @ApiModelProperty("用法用量(每1日3次,每次1粒,饭前口服,周期1天)")
        private String usageInfo;

        @ApiModelProperty("有效率/治愈率")
        private EffectiveRateVO effectiveRateVO;

        @ApiModelProperty("是否使用套餐")
        private Boolean activityPackageFlag;

        @ApiModelProperty("套餐编码")
        private String activityPackageCode;

        @ApiModelProperty("套餐名称")
        private String activityPackageName;

        @ApiModelProperty("药品关联推荐处方Code")
        private String associationRecommendedCode;
    }
}
