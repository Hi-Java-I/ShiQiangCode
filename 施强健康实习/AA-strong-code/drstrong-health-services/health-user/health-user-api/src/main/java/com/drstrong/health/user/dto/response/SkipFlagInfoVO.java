package com.drstrong.health.user.dto.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Accessors(chain = true)
@Data
public class SkipFlagInfoVO implements Serializable {

    /**
     * 页面跳转标识常量 0-跳转到推荐医生列表 1-跳转到三方群 2- 跳首页
     */
    public static final Integer SKIP_RECOMMEND_DOCTOR = 0;
    public static final Integer SKIP_GROUP = 1;
    public static final Integer SKIP_HOME_PAGE = 2;

    @ApiModelProperty(value = "医生ucUserId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "跳转标识：0-跳转到推荐医生列表 1-跳转到三方群 2- 跳首页")
    private Integer skipFlag;

    @ApiModelProperty(value = "群聊ID skipFlag为0时 为空")
    private String groupId;

}
