package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel(value = "中医常用方列表查询对象")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseCustomPrescriptionQueryVO implements Serializable {

    private static final long serialVersionUID = -8908140557038524582L;
    @ApiModelProperty(value = "医生ID")
//    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    @ApiModelProperty(value = "医生ucID")
//    @NotNull(message = "医生ID不能为空")
    private Long ucDoctorId;

    @ApiModelProperty(value = "搜索关键词")
    private String keyword;

}
