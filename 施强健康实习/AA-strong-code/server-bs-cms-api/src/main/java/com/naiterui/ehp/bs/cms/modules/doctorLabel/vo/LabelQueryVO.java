package com.naiterui.ehp.bs.cms.modules.doctorLabel.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "标签分析查询传参")
public class LabelQueryVO {

    @ApiModelProperty(value = "标签集合")
    private List<LabelInfoVO> labels;
    @ApiModelProperty(value = "字段集合")
    private List<FieldInfoVO> fields;
    @ApiModelProperty(value = "开始时间")
    private String dateGte;

    @ApiModelProperty(value = "结束时间")
    private String dateLte;

    @ApiModelProperty(value = "当前页码")
    private Integer pageNo;

    @ApiModelProperty(value = "每页条数")
    private Integer pageSize;

}
