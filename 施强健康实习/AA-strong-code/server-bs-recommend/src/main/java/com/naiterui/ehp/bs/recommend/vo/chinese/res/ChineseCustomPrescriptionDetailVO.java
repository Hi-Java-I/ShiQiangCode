package com.naiterui.ehp.bs.recommend.vo.chinese.res;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "常用方详情")
public class ChineseCustomPrescriptionDetailVO implements Serializable {
    private static final long serialVersionUID = 7321100997694431428L;
    @ApiModelProperty(value = "常用方分组ID")
    private Long groupId;
    @ApiModelProperty(value = "常用方分组名称")
    private String groupName;
    @ApiModelProperty(value = "常用方ID")
    private Long id;
    @ApiModelProperty(value = "常用方名称")
    private String name;
    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "诊断关键词")
    private String diagnosisKeyword;
    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;
    @ApiModelProperty(value = "剂量类型：1 配方颗粒 2 丸剂")
    private Integer dosageType;
    @ApiModelProperty(value = "小计")
    private Summation summation;
    @ApiModelProperty(value = "用法用量")
    private Usage usage;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;
    @ApiModelProperty("推荐方id")
    private Long prescriptionId;
}
