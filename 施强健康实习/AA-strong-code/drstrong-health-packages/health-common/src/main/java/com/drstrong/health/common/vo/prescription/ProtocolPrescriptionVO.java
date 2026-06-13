package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.vo.recom.ChineseUsageDosageVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/27 11:01
 * @ClassName: ProtocolPrescriptionVO
 * @Description : 协定方VO类（供推荐方使用）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "协定方VO类（供推荐方使用）")
public class ProtocolPrescriptionVO {

    @ApiModelProperty(value = "协定方主键id")
    private Long id;

    @ApiModelProperty(value = "协定方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "方号")
    private String prescriptionNumber;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    private Integer sourceType;

    @ApiModelProperty("处方来源子类型 11:医生自研合作 12:科室合作 3:平台")
    private Integer sourceSubType;

    @ApiModelProperty(value = "用法用量")
    private ChineseUsageDosageVO usageDosage;

    @ApiModelProperty(value = "剂量类型名称")
    private String dosageTypeStr;

    @ApiModelProperty(value = "处方禁忌(嘱托)")
    private List<String> taboo;

    @ApiModelProperty(value = "医生使用人数")
    private Integer doctorUseNum;

    @ApiModelProperty(value = "推荐理由")
    private String recomReason;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "功效")
    private String efficacy;

    @ApiModelProperty("【协定方】仅本人可见(当合作协定方时且查看人为产权人)")
    private Boolean visibleMyself;

    @ApiModelProperty(value = "参考文献")
    private List<BibliographyVO> bibliography;

    @ApiModelProperty("协定方成分信息(为空表示不可见)")
    private List<AgreementIngredientInfoVO> ingredientInfo;

    @ApiModelProperty(value = "适用人群")
    private String indications;

    @ApiModelProperty("协定方发货提示信息")
    private String deliveryPromptMessage;

    @ApiModelProperty("医嘱")
    private String advice;

    @ApiModelProperty("协定方特殊配置 0默认 1不带入诊断")
    private Integer diagnosisSpecialType;

    @ApiModelProperty("协定方特殊配置 0默认 1不带入证型")
    private Integer syndromeSpecialType;

    @ApiModelProperty("协定方开具次数")
    private Integer frequency;

    @ApiModelProperty("协定方价格")
    private BigDecimal price;

    @ApiModelProperty("图标信息")
    private String iconInfo;
}
