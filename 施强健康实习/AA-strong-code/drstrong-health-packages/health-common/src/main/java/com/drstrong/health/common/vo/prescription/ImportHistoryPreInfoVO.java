package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.vo.mall.MedicationDefaultUsageVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.MedicineDetailVO;
import com.drstrong.health.common.vo.recom.SummationVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


@Data
@ApiModel(value = "导入历史处方信息VO")
public class ImportHistoryPreInfoVO implements Serializable {

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者性别")
    private Integer patientGender;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty("【中药处方】主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "服用禁忌")
    private List<String> taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty("中医证型")
    private List<DiagnosisVO> chineseDiagnoses;

    @ApiModelProperty("西医诊断")
    private List<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty(value = "健康用品列表")
    private List<SkuInfoVO> healthProducts;

    @ApiModelProperty(value = "西药列表")
    private List<SkuInfoVO> westernMedicines;

    @ApiModelProperty(value = "推荐处方列表")
    @Deprecated
    private List<PrescriptionInfoVO> recommendPres;

    @ApiModelProperty(value = "协定方列表")
    private List<PrescriptionInfoVO> agreementPres;

    @ApiModelProperty(value = "中药列表")
    private List<PrescriptionInfoVO> chineseMedicines;

    @ApiModelProperty(value = "药品来源列表")
    private List<SkuSource> skuSourceList;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方信息")
    public static class PrescriptionInfoVO implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty("处方实例ID")
        private Long recommendId;

        @ApiModelProperty("处方实例编号")
        private String serialNumber;

        @ApiModelProperty("处方编码")
        private String prescriptionSn;

        @ApiModelProperty("数量")
        private Integer num;

        @ApiModelProperty("下架状态")
        private Integer status;

        @ApiModelProperty("处方名称")
        private String prescriptionName;

        @ApiModelProperty("sku信息")
        private List<SkuInfoVO> skuInfos;

        //=================中医==================//

        @ApiModelProperty("小计")
        private SummationVO summation;

        @ApiModelProperty(value = "药房备注")
        private String pharmacyRemark;

        @ApiModelProperty(value = "服用禁忌")
        private List<String> taboo;

        @ApiModelProperty(value = "医嘱")
        private String advice;

        @ApiModelProperty(value = "协定方图标")
        private String iconInfo;

        @ApiModelProperty(value = "剂型")
        private String dosageTypeStr;

        @ApiModelProperty(value = "剂型")
        private Integer dosageType;

        @ApiModelProperty(value = "用法用量")
        private ChineseUsageVO chineseUsage;

        @ApiModelProperty(value = "中医药材")
        private List<MedicineDetailVO> medicineDetails;

        @Deprecated
        @ApiModelProperty("【协定方】本批单数信息")
        private Integer thisBatchOrderCountInfo;

        @Deprecated
        @ApiModelProperty("【协定方】起做数量")
        private Integer agreementStartMakingQuantity;

    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("药品信息")
    public static class SkuInfoVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("店铺id（自营为0")
        private Long storeId;

        @ApiModelProperty("药品数量")
        private BigDecimal quantity;

        @ApiModelProperty("套餐编码")
        private String packageCode;

        @ApiModelProperty("规格")
        private String spec;

        @ApiModelProperty("用法用量")
        private UsageVO usage;

        @ApiModelProperty("默认用法用量")
        private MedicationDefaultUsageVO defaultUsage;

        @ApiModelProperty("图片信息")
        private String imageUrl;

        @ApiModelProperty("sku政策标签信息")
        private List<SkuLabelInfoVO> skuLabelInfoVOList;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("西药用法用量")
    public static class UsageVO implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty("用法用量")
        private String usages;

        @ApiModelProperty("用药备注")
        private String backup;

        @ApiModelProperty("用量周期(每[2]日1次,有0.5的情况)")
        private Double dosageCycle;

        @ApiModelProperty("用量周期单位(每2[日]1次)")
        private String dosageCycleUnit;

        @ApiModelProperty("用量次数(每2日[1]次,有若干次的情况)")
        private String dosageCount;

        @ApiModelProperty("每次用量(每次[3]片,有适量的情况)")
        private String eachDosageCount;

        @ApiModelProperty("每次用量单位(每次3[片])")
        private String eachDoseUnit;

        @ApiModelProperty("用药周期([2]周)")
        private Double drugCycle;

        @ApiModelProperty("用药周期单位(2[周])")
        private String drugCycleUnit;

        @ApiModelProperty("推荐数量单位(2[盒])")
        private String quantityUnit;

        @ApiModelProperty("服用方法(饭前[口服])")
        private String usageMethod;

        @ApiModelProperty("服用时间([饭前]口服)")
        private String usageTime;

        @ApiModelProperty("用法用量全名")
        private String usageFullName;

    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("中医用法用量")
    public static class ChineseUsageVO implements Serializable {
        private static final long serialVersionUID = 1L;
        @ApiModelProperty(value = "用药方式：内服 外敷")
        private String mode;

        @ApiModelProperty(value = "贴数")
        private Integer postsNum;

        @ApiModelProperty(value = "服用方式")
        private String takeMode;

        @ApiModelProperty(value = "服用时间")
        private String takeTime;

        @ApiModelProperty(value = "用药频次")
        private String medicationFrequency;

        @ApiModelProperty(value = "用药频次值，用于计算")
        private Double frequencyValue;

        @ApiModelProperty(value = "用药数量")
        private Double useQuantity;

        @ApiModelProperty(value = "用药数量单位")
        private String useQuantityUnit;

        @ApiModelProperty(value = "用药周期")
        private Double cycle;

        @ApiModelProperty(value = "用药周期单位")
        private String cycleUnit;

        @ApiModelProperty(value = "规格值")
        private Double specValue;

        @ApiModelProperty(value = "规格单位")
        private String specUnit;

        @ApiModelProperty(value = "用药方式：0 内服 1 外用")
        private Integer modeFlag;

        @ApiModelProperty(value = "用药频次备注")
        private String medicationFrequencyRemark;

        @ApiModelProperty(value = "用药数量备注")
        private String useQuantityUnitRemark;

        @ApiModelProperty(value = "用药方式备注")
        private String usageMethodRemark;

        @ApiModelProperty(value = "用药时间备注")
        private String usageTimeRemark;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("sku来源")
    public static class SkuSource implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty(value = "skuId")
        private Long skuId;

        @ApiModelProperty(value = "skuCode")
        private String skuCode;

        @ApiModelProperty(value = "sku名称")
        private String skuName;

        @ApiModelProperty(value = "sku数量")
        private BigDecimal skuNum;

        @ApiModelProperty(value = "商品类型")
        private Integer productType;

        @ApiModelProperty(value = "来源类型(1:手动添加，4:推荐处方，5:组合方)")
        private Integer sourceType;

        @ApiModelProperty(value = "来源编码(skuCode、组合方code、推荐处方code)")
        private String sourceCode;

        @ApiModelProperty(value = "业务编码")
        private String businessCode;
    }

}
