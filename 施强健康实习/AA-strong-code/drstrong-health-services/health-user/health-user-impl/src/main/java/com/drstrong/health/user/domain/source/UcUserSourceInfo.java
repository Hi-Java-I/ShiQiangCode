package com.drstrong.health.user.domain.source;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class UcUserSourceInfo implements Serializable {
    private static final long serialVersionUID = -1009792451450885280L;

    private String code;

    private Long inviterId;

    private Integer source;

    private Integer inviteeAccountType;

    private Integer inviterAccountType;

    private String wechatScene;

    private String inviteeUnionId;

    private String inviteeOpenId;

    private String remarks;

    private Long ucDoctorId;

    private Boolean unBound;

    @ApiModelProperty(value = "项目id")
    private Long projectId;

    @ApiModelProperty(value = "机构id")
    private Long orgId;

    @ApiModelProperty("治疗方案编号")
    private String prescriptionSn;
}
