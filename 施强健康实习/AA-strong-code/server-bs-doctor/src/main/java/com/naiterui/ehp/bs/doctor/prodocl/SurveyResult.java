package com.naiterui.ehp.bs.doctor.prodocl;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("随访量表问卷结果")
public class SurveyResult implements java.io.Serializable {

    private static final long serialVersionUID = -28727053547295208L;
    @ApiModelProperty(value = "问卷发送记录id")
    private Long recordId;

    @ApiModelProperty(value = "问卷类型：1：随访计划问卷，2：直发问卷")
    private Integer recordType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "问卷填写时间")
    private Date createdAt;

    @ApiModelProperty(value = "标题")
    private String formName;

    @ApiModelProperty(value = "问题答案详情")
    private List<SurveyQa> qaList;
}
