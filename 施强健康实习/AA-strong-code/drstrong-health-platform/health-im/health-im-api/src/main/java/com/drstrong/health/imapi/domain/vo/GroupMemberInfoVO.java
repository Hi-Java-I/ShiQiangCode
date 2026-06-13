package com.drstrong.health.imapi.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 群聊成员基本信息
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class GroupMemberInfoVO {

    /**
     * 群成员身份类型：1医生,0患者,6医助,8医生辅助账号
     */
    @ApiModelProperty(value = "群成员身份类型：1 医生，0患者，6医助,8医生辅助账号",required = true)
    private Integer identityType;

    /**
     * 环信username  即平台的用户id
     */
    @ApiModelProperty(value = "环信username  即平台的用户id",required = true)
    @JsonSerialize(using = ToStringSerializer.class)
    private String userId;

    /**
     * 环信username  即平台的用户id
     */
    @ApiModelProperty(value = "用户中心id",required = true)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long ucUserId;

    /**
     * ERP ID
     */
    @ApiModelProperty("ERP ID")
    private String erpId;

    /**
     * 用户姓名
     */
    @ApiModelProperty(value = "用户姓名",required = true)
    private String username;

    /**
     * 用户实名
     */
    @ApiModelProperty(value = "用户实名")
    private String realName;

    /**
     * 用户备注名
     */
    @ApiModelProperty(value = "用户备注名")
    private String remarkName;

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
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date joinTime;

    /**
     * 是否被禁言
     */
    @ApiModelProperty(value = "是否被禁言",required = true)
    private Boolean blockSendFlag;

    /**
     * 年龄
     */
    @ApiModelProperty(value = "年龄",required = true)
    private Integer age;

    /**
     * 性别
     */
    @ApiModelProperty(value = "性别, 0女1男",required = true)
    private Integer gender;

    /**
     * businessId
     */
    @ApiModelProperty(value = "businessId 老id",required = true)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long businessId;

    /**
     * 是否被删除 0 否  1 被删除
     */
    private Boolean deleteFlag;

    @ApiModelProperty(value = "地址信息",required = false)
    private String address;

    /**
     * 群成员账号状态：0-正常，1-禁用，2-注销
     */
    @ApiModelProperty(value = "群成员账号状态：0-正常，1-禁用，2-注销")
    private Integer accountStatus;

    @ApiModelProperty(value = "实名认证状态 0 未认证 1 已认证")
    private Integer status;

}
