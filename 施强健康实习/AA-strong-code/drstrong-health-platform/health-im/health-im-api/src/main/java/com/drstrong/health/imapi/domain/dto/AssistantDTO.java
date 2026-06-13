package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description: 群成员信息
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Accessors(chain = true)
@Data
public class AssistantDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *   医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    @NotNull(message = "医生id不能为空")
    private Long doctorId;

    /**
     *  医助id
     */
    @ApiModelProperty(value = "医助id",required = true)
    @NotNull(message = "医生助理id不能为空")
    private Long assistantId;

    /**
     *   1 医生，0患者，6销售 7 医助
     */
    @ApiModelProperty(value = "群成员类型不能为空 1 医生，0患者，6医助",required = true)
    @NotNull(message = "群成员类型不能为空")
    private Integer identityType;

    /**
     * 名字
     */
    @ApiModelProperty(value = "群成员姓名",required = true)
    @NotEmpty(message = "群成员姓名不能为空")
    private String username;

    /**
     * 头像地址
     */
    @ApiModelProperty(value = "群成员头像",required = true)
    private String headUrl;
}
