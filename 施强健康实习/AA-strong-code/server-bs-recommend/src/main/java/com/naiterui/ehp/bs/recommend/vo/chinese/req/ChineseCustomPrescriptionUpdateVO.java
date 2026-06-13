package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@ApiModel(value = "编辑中医常用方对象")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseCustomPrescriptionUpdateVO implements Serializable {

    private static final long serialVersionUID = 5371259264878235235L;

    @ApiModelProperty(value = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "医生ID")
//    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    @ApiModelProperty(value = "医生ucID")
//    @NotNull(message = "医生ID不能为空")
    private Long ucDoctorId;

    @ApiModelProperty(value = "处方命名")
    @NotBlank(message = "处方命名不能为空")
    private String name;

    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;

    @ApiModelProperty(value = "分组ID")
    @NotNull(message = "分组ID不能为空")
    private Long groupId;

    @ApiModelProperty(value = "分组名称")
    @NotBlank(message = "分组名称不能为空")
    private String groupName;

    @ApiModelProperty(value = "剂量类型：1 配方颗粒 2 丸剂")
    @NotNull(message = "剂量类型不能为空")
    private Integer dosageType;

    @ApiModelProperty(value = "药品详情")
    @NotEmpty(message = "药品详情不能为空")
    private List<MedicineDetail> medicineDetails;

    @ApiModelProperty(value = "小计")
    @NotNull(message = "小计不能为空")
    private Summation summation;

    @ApiModelProperty(value = "用法用量")
    @NotNull(message = "用法用量不能为空")
    private Usage usage;

    @ApiModelProperty(value = "服用禁忌")
    @NotBlank(message = "服用禁忌不能为空")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty("推荐方id")
    private Long prescriptionId;
}
