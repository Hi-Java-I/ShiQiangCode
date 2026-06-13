package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BindUserSourceInfo {

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("机构id")
    private Long orgId;

    /**
     * @link com.drstrong.health.user.enums.UcUserSourceEnum
     */
    @ApiModelProperty("来源 UcUserSourceEnum")
    private Integer source;

    @ApiModelProperty("用户id")
    private Long ucUserId;

    @ApiModelProperty("用户unionId")
    private String unionId;

    /**
     * @link com.drstrong.health.user.enums.ActivityUserBindSourceEnum
     */
    @ApiModelProperty("绑定来源 ActivityUserBindSourceEnum")
    private Integer bindType;

    @ApiModelProperty("用户类型 AccountTypeEnum")
    private Integer userType;
}
