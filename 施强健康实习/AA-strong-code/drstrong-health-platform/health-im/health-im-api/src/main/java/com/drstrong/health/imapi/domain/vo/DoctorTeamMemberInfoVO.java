package com.drstrong.health.imapi.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 医生团队群成员基本信息
 * @author xushaohua
 */
@Data
public class DoctorTeamMemberInfoVO {

    /**
     *   群成员身份类型：1 医生，0患者，6医助
     */
    @ApiModelProperty(value = "群成员身份类型：1 医生，0患者，6医助",required = true)
    private Integer identityType;

    /**
     * 环信username  即平台的用户id
     */
    @ApiModelProperty(value = "环信username  即平台的用户id",required = true)
    private String userId;

    /**
     * 用户姓名
     */
    @ApiModelProperty(value = "用户姓名",required = true)
    private String username;

    /**
     * 头像地址
     */
    @ApiModelProperty(value = "头像地址",required = true)
    private String headUrl;

    /**
     * 加群时间
     */
    @ApiModelProperty(value = "加群时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date joinTime;

    /**
     * 是否被禁言
     */
    @ApiModelProperty(value = "是否被禁言",required = true)
    private Boolean blockSendFlag;

    /**
     * businessId
     */
    @ApiModelProperty(value = "businessId 老id",required = true)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long businessId;

    /**
     * 是否被删除 0 否  1 被删除
     */
    private Boolean deleteFlag = Boolean.FALSE;
}
