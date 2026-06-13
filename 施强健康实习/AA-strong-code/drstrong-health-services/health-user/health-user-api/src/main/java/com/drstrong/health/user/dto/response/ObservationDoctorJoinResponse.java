package com.drstrong.health.user.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("返回加入组信息")
public class ObservationDoctorJoinResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("是否加入临观组")
    private Boolean joinFlag;

    @ApiModelProperty("活动项目关联表ID activity_project_patient")
    private List<Long> activityProjectPatientIds;

    @ApiModelProperty("加入的有效活动ID")
    private List<Long> effectiveJoinProjectIds;

    public ObservationDoctorJoinResponse setDefaultResponse(Long ucDoctorId) {
        this.ucDoctorId = ucDoctorId;
        this.joinFlag = Boolean.FALSE;
        return this;
    }

}
