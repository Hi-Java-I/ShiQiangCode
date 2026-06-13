package com.naiterui.ehp.bs.cms.modules.chinese.vo;

import com.naiterui.ehp.bp.bo.recommend.chinese.MedicineDetailBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "CMS中医常用方分组内列表对象")
public class CMSChineseCustomPrescriptionVO implements Serializable {
    private static final long serialVersionUID = -5498303793108772584L;
    @ApiModelProperty(value = "常用方ID")
    private Long id;
    @ApiModelProperty(value = "常用方名称")
    private String name;
//    @ApiModelProperty(value = "药品详情")
//    private String medicineDetails;
    @ApiModelProperty(value = "诊断")
    private String diagnoses;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;
    @ApiModelProperty(value = "用法用量")
    private UsageBO usage;
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetailBO> medicineDetails;
    @ApiModelProperty(value = "使用次数")
    private Integer frequency;
    @ApiModelProperty(value = "剂量类型,1 颗粒剂量  2 饮片剂量")
    private Integer dosageType;
    @ApiModelProperty(value = "总价")
    private BigDecimal totalPrice;
    @ApiModelProperty(value = "推荐方Id")
    private Long prescriptonId;
    @ApiModelProperty(value = "来源")
    private String sourceString;
}
