package com.naiterui.ehp.bs.doctor.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Date;

/**
 * 医生坐诊机构信息DTO
 */
@Accessors(chain = true)
@Data
@ApiModel("医生坐诊机构信息DTO")
public class DrOutpatientInfoDTO {

    @ApiModelProperty("坐诊机构ID")
    @NotNull(message = "坐诊机构ID 不能为空")
    private Long drOutpatientInfoId;

    @ApiModelProperty("医生UCID")
    @NotNull(message = "医生ucId 不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("预约挂号开关:0-开，1-关")
    @NotNull(message = "预约挂号开关 不能为空")
    @Range(min = 0, max = 1, message = "预约开关值必须是0或1")
    private Integer registerFlag;

    @ApiModelProperty("出诊时间")
    @NotNull(message = "出诊时间 不能为空")
//    @Pattern(regexp = "^\\{\"\\d\":\\[\\d,\\d,\\d](,\"\\d\":\\[\\d,\\d,\\d])*}$", message = "出诊时间格式不正确")
    private String consultationTime;

    @ApiModelProperty("操作用户角色")
    private Integer ucRole;

    @ApiModelProperty("操作用户ID")
    private Long ucUserId;

}