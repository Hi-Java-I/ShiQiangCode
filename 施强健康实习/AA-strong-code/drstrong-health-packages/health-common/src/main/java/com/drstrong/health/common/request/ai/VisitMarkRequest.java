package com.drstrong.health.common.request.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("拜访打标")
public class VisitMarkRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    // ========== 必传字段 ==========

    @ApiModelProperty("拜访日期")
    private String visit_date;

    @ApiModelProperty("医生ID")
    private String doctor_id;

    @ApiModelProperty("医生姓名")
    private String doctor_name;

    @ApiModelProperty("申请人（BD姓名）")
    private String bd_name;

    @ApiModelProperty("拜访内容")
    private String visit_content;

    // ========== 可选字段 ==========

    @ApiModelProperty("岗位")
    private String position;

    @ApiModelProperty("所属公司")
    private String company;

    @ApiModelProperty("所属部门")
    private String department;

    @ApiModelProperty("拜访方式")
    private String visit_method;

    @ApiModelProperty("原始")
    private String visit_purpose;

    // ========== 协访字段 ==========

    @ApiModelProperty("协访内容")
    private String co_visit_content;

    @ApiModelProperty("协访人")
    private String co_visit_person;

    @ApiModelProperty("协访时间（格式：yyyy-MM-dd HH:mm:ss）")
    private String co_visit_time;

}
