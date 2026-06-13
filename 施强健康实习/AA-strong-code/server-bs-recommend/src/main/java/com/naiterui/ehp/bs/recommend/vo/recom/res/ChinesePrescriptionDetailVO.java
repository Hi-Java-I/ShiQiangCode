package com.naiterui.ehp.bs.recommend.vo.recom.res;

import com.naiterui.ehp.bs.recommend.json.DecimalConvert;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "中药处方详情")
public class ChinesePrescriptionDetailVO implements Serializable {
    private static final long serialVersionUID = -3361695677075450362L;
    @ApiModelProperty(value = "中药处方ID")
    private Long id;
    @ApiModelProperty(value = "中药处方名称")
    private String name;
    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;
    @ApiModelProperty(value = "剂量类型：1 配方颗粒 2 丸剂")
    private Integer dosageType;
    @ApiModelProperty(value = "小计")
    private Summation summation;
    @ApiModelProperty(value = "用法用量")
    private Usage usage;
    @ApiModelProperty(value = "总计")
    @DecimalConvert
    private BigDecimal prescriptionAmount;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;
    @ApiModelProperty(value = "推荐原因")
    private String recommendReason;
    @ApiModelProperty(value = "推荐来源Id")
    private Long originRecom;
    @ApiModelProperty(value = "用药推荐父来源ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "来源 1：平台 ， 2：医生")
    private Integer prescriptionSource;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private String title;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
}
