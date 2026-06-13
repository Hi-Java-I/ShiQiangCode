package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivityJoinRequest {

    @ApiModelProperty("项目Code")
    @NotBlank(message = "项目Code不能为空")
    private String projectCode;

    @ApiModelProperty("项目Code")
    private List<String> projectCodes;

    @ApiModelProperty("用户类型")
    @NotNull(message = "用户类型不能为空")
    private Integer userType;

    @ApiModelProperty("项目ID")
    private Long projectId;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("医生ucId")
    private Long doctorUcUserId;

    @ApiModelProperty("患者ucId")
    private Long patientUcUserId;

    @ApiModelProperty("ucUserId")
    private Long ucUserId;

    @ApiModelProperty("展示类型 项目展示 0患者端不展示 1患者端展示")
    private Integer showType;

    @ApiModelProperty("医生手机号")
    private String doctorMobile;

    @ApiModelProperty("ucUserIds")
    private List<Long> ucUserIds;
}
