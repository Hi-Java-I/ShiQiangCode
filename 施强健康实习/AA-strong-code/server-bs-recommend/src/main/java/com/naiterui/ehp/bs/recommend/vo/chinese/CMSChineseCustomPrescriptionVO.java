package com.naiterui.ehp.bs.recommend.vo.chinese;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "中医常用方分组内列表对象")
@Builder
public class CMSChineseCustomPrescriptionVO implements Serializable {
    private static final long serialVersionUID = -5498303793108772584L;
    @ApiModelProperty(value = "常用方ID")
    private Long id;
    @ApiModelProperty(value = "常用方名称")
    private String name;
    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "诊断")
    private String diagnoses;
    @ApiModelProperty(value = "用法用量")
    private Usage usage;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "使用次数")
    private Integer frequency;
    @ApiModelProperty(value = "剂量类型,1 配方颗粒  2 丸剂")
    private Integer dosageType;
    @ApiModelProperty(value = "推荐方Id")
    private Long prescriptonId;
}
