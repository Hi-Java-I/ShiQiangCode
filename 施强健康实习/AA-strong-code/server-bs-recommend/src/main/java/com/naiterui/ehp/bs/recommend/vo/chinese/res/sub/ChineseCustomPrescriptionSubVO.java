package com.naiterui.ehp.bs.recommend.vo.chinese.res.sub;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@ApiModel(value = "中医常用方分组内列表对象")
public class ChineseCustomPrescriptionSubVO implements Serializable {
    private static final long serialVersionUID = 8613310092095932078L;
    @ApiModelProperty(value = "常用方ID")
    private Long id;
    @ApiModelProperty(value = "常用方名称")
    private String name;
    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "诊断")
    private String diagnoses;
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
    @ApiModelProperty(value = "诊断列表")
    private List<DiagnosesVO> diagnosesList;
}
