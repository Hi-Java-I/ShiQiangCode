package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "处方VO")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionDraftVO {

    @ApiModelProperty("业务编号")
    private String bussinessSn;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("处方名称")
    private String prescriptionName;

    @ApiModelProperty("中医证型列表")
    private List<PrescriptionDiagnosisVO> chineseDiagnosisList;

    @ApiModelProperty(value = "剂型:1 配方颗粒 2 丸剂 3粉剂")
    private Integer dosageType;

    @ApiModelProperty("处方来源人uc_Id")
    private Long sourceUcId;

    @ApiModelProperty("头像地址")
    private String headUrl;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("医生所属医院姓名")
    private String hospitalName;

    @ApiModelProperty("用法用量")
    private String usageDosageInfo;

    @ApiModelProperty("协定方明细列表")
    private List<PrescriptionSkuVO> prescriptionSkuList;

    @ApiModelProperty("总重量/g")
    private BigDecimal totalWeight;

    @ApiModelProperty("明细总个数")
    private Integer totalKind;

    @ApiModelProperty("价格")
    private BigDecimal price;

    @ApiModelProperty("服用禁忌")
    private List<String> taboo;

    @ApiModelProperty("功效")
    private String efficacy;

    @ApiModelProperty("适用人群")
    private String indications;

    @ApiModelProperty("审核备注")
    private String auditRemark;

    @ApiModelProperty("用药说明")
    private String medicationDescription;
}
