package com.drstrong.health.common.mq.patient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Accessors(chain = true)
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("同步患者信息 类")
public class PatientSynSimpleEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 姓名：<code>name</code>
     */
    private String name;

    /**
     * 性别：<code>gender</code>
     */
    private Integer gender;

    /**
     * 年龄：<code>age</code>
     */
    private Integer age;

    /**
     * 城市：<code>cityId</code>
     */
    private Integer cityId;

    /**
     * 电话：<code>phone</code>
     */
    private String phone;

    /**
     * 创建时间：<code>createAt</code>
     */
    private Date createAt;

    /**
     * 头像地址（全路径）：<code>headUrl</code>
     */
    private String headUrl;

    /**
     * 昵称：<code>nickName</code>
     */
    private String nickName;

    /**
     * 婚姻状态：<code>maritalStatus</code>
     */
    private Short maritalStatus;

    /**
     * 用户状态 0：正常；1：禁用：<code>accountStatus</code>
     */
    private Integer accountStatus;

    /**
     * 身份证号
     */
    private String idCard;
    /**
     * 出生日期
     */
    private Date birthday;
    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 认证状态,0:未认证,1:已认证
     */
    private Integer status;

    /**
     * 互联网医院机构id,1:海南,2:桐庐
     */
    private Integer agencyId;

    /**
     * 用户中心id
     */
    private Long ucUserId;

}
