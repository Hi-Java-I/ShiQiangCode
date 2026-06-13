package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RepresentLeaveVO {

    @ApiModelProperty(value = "erp编号")
    private String erpId;

    @ApiModelProperty(value = "茴茴编号")
    private Long representId;

    @ApiModelProperty(value = "员工姓名")
    private String representName;

    @ApiModelProperty(value = "职位名称")
    private String jobName;

    @ApiModelProperty(value = "办事处")
    private String dptName;

    @ApiModelProperty(value = "离职日期")
    private LocalDateTime leaveDate;

    @ApiModelProperty(value = "医生数")
    private Integer doctorNum;

    @ApiModelProperty(value = "员工状态 98-拟离职，99-离职")
    private Integer stuffState;

}
