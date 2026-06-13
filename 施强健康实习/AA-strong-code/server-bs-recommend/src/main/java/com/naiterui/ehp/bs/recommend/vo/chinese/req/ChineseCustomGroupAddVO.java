package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel(value = "添加中医常用方分组对象")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseCustomGroupAddVO implements Serializable {
    private static final long serialVersionUID = -1316983462353496767L;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "分组名称")
    @NotBlank(message = "分组名称不能为空")
    private String groupName;

}
