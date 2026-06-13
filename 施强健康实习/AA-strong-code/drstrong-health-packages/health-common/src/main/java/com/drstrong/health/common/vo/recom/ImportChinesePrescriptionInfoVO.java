package com.drstrong.health.common.vo.recom;

import com.drstrong.health.common.vo.prescription.AgreementIngredientInfoVO;
import com.drstrong.health.common.vo.prescription.BibliographyVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author admin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "导入中药处方信息VO【历史处方(处方实例)、协定方、常用方统一返回信息】")
public class ImportChinesePrescriptionInfoVO {

    @ApiModelProperty(value = "处方笺id")
    private Long recommendId;

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    @ApiModelProperty(value = "处方id")
    private Long prescriptionId;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "常用方id")
    private Long commonPrescriptionId;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "剂量类型：1 颗粒剂量 2 饮片剂量")
    private Integer dosageType;

    @ApiModelProperty(value = "剂量类型名称")
    private String dosageTypeStr;

    @ApiModelProperty(value = "小计")
    private SummationVO summation;

    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetailVO> medicineDetails;

    @ApiModelProperty(value = "用法用量")
    private ChineseUsageDosageVO usageDosage;

    @ApiModelProperty(value = "总计")
    private BigDecimal prescriptionAmount;

    @ApiModelProperty(value = "服用禁忌")
    private List<String> taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "推荐原因")
    private String recommendReason;

    @ApiModelProperty(value = "推荐来源Id")
    private Long originRecom;

    @ApiModelProperty(value = "用药推荐父来源ID")
    private Long recommendParentId;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private String title;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "处方类型 1:西医处方 2:中医处方 3:健康辅助方(暂未使用) 4:推荐处方")
    private Integer prescriptionType;

    @ApiModelProperty(value = "方业务类型 1:协定方 2:常用方 4:推荐处方")
    private Integer prescriptionBusinessType;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    private Integer sourceType;

    @ApiModelProperty(value = "有效状态，0：无效，1：有效")
    private Integer efficientStatus;

    @ApiModelProperty(value = "使用次数 处方开具数")
    private Integer frequency;

    @ApiModelProperty("功效")
    private String efficacy;

    @ApiModelProperty("适用人群")
    private String indications;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisVO> diagnoses;

    @ApiModelProperty(value = "西医诊断")
    private List<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty(value = "参考文献")
    private List<BibliographyVO> bibliography;

    @ApiModelProperty(value = "有效率")
    private String effectiveRate;

    @ApiModelProperty(value = "医生使用次数")
    private Integer doctorUseNum;

    @ApiModelProperty("仅本人可见(当合作协定方时且查看人为产权人)")
    private Boolean visibleMyself = Boolean.FALSE;

    @ApiModelProperty("协定方成分信息(为空表示不可见)")
    private List<AgreementIngredientInfoVO> ingredientInfo;

    @ApiModelProperty("协定方发货提示信息")
    private String deliveryPromptMessage;

    @ApiModelProperty("协定方图标信息")
    private String iconInfo;

    @Deprecated
    @ApiModelProperty("协定方本批单数信息")
    private Integer thisBatchOrderCountInfo;

    @Deprecated
    @ApiModelProperty("协定方起做数量")
    private Integer agreementStartMakingQuantity;

    @ApiModelProperty("协定方诊断 0默认 1不带入诊断")
    private Integer diagnosisSpecialType;

    @ApiModelProperty("协定方证型 0默认 1不带入证型")
    private Integer syndromeSpecialType;

    @ApiModelProperty("药费")
    private BigDecimal drugFee;

    @ApiModelProperty("诊后病程服务费")
    private BigDecimal courseDiseaseServiceFee;

    @ApiModelProperty("合计总费用")
    private BigDecimal totalFee;

    @ApiModelProperty("服务包编码")
    private String servicePackageCode;

    @ApiModelProperty("总政策费用")
    private BigDecimal policyFee;

}
