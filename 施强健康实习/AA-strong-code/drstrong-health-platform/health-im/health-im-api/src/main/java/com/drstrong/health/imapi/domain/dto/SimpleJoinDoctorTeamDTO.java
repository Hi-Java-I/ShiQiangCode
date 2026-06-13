package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;


@Data
@Accessors(chain = true)
@ApiModel
public class SimpleJoinDoctorTeamDTO {

    @ApiModelProperty("医生ucId")
    @NotNull(message = "医生ucId不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("医生ucId")
    @NotNull(message = "医生Id不能为空")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    @NotEmpty(message = "医生姓名不能为空")
    private String doctorName;

    @ApiModelProperty("医生头像")
    @NotEmpty(message = "医生头像不能为空")
    private String headUrl;

    @ApiModelProperty("groupIds")
    @Size(min = 1, message = "groupIds不能为空")
    private List<String> groupIds;

}
