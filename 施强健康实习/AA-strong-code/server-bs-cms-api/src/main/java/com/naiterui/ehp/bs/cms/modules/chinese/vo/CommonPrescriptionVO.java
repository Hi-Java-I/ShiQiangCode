package com.naiterui.ehp.bs.cms.modules.chinese.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "CMS西医常用方分组内列表对象")
public class CommonPrescriptionVO implements Serializable {
    private static final long serialVersionUID = -1975339821781407107L;

    @ApiModelProperty(value = "常用方ID")
    private Long id;

    @ApiModelProperty(value = "常用方名")
    private String name;

    @ApiModelProperty(value = "诊断名称")
    private String diagnoses;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "使用次数")
    private Integer frequency;

    @ApiModelProperty(value = "药品详情")
    private List<DrCommonPrescriptionDetailVO> drCommonPrescriptionDetailVOS;

    @ApiModelProperty(value = "总价")
    private BigDecimal totalPrice;

    @ApiModelProperty(value = "来源")
    private String sourceString;

    @ApiModelProperty(value = "推荐方id")
    private Long prescriptonId;
}
