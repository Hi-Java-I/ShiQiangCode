package com.drstrong.health.common.vo.activityGroup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Accessors(chain = true)
@Data
public class ProjectManagerConfigVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "用户角色")
    private Integer role;

    @ApiModelProperty(value = "用户中心ID")
    private Long ucUserId;

}
