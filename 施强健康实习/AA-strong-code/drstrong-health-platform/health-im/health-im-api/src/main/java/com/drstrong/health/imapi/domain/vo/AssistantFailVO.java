package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @description: 群成员信息
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Accessors(chain = true)
@Data
public class AssistantFailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *  群聊id
     */
    @ApiModelProperty(value = "群聊id",required = true)
    private String  groupId;

    /**
     *   医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    private Long doctorId;

    /**
     *  医助id
     */
    @ApiModelProperty(value = "医助id",required = true)
    private Long assistantId;

    /**
     *   1 医生，0患者，6医助
     */
    @ApiModelProperty(value = "群成员类型不能为空 1 医生，0患者，6医助",required = true)
    private Integer identityType;

    /**
     * 名字
     */
    @ApiModelProperty(value = "医助姓名",required = true)
    private String username;

    /**
     * 头像地址
     */
    @ApiModelProperty(value = "群成员头像",required = true)
    private String headUrl;

    /**
     * 失败原因
     */
    @ApiModelProperty(value = "失败原因",required = true)
    private String failMsg;
}
