package com.naiterui.ehp.bs.recommend.vo.chinese;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class CMSWesternCustomPrescriptionVO implements Serializable {

    private static final long serialVersionUID = 2070880160733915801L;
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
}
