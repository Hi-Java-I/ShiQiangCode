package com.naiterui.ehp.bs.cms.modules.sys.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@ApiModel(value = "医生列表VO")
@Data
public class DoctorVO implements Serializable {

    private static final long serialVersionUID = -3722336011450081643L;

    @ApiModelProperty(value = "医生ID")
    private Integer id ;

    @ApiModelProperty(value = "医生姓名")
    private String name ;

    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private String title;

    @ApiModelProperty(value = "所属医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "账户中心的医生ID")
    private Long ucDoctorId;
}
