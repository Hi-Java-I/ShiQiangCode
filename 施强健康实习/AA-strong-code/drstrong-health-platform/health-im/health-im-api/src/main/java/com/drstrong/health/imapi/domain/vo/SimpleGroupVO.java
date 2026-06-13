package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author devjys
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SimpleGroupVO implements Serializable {

    private static final long serialVersionUID = 3767984132297611081L;

    /**
     * 群聊id
     */
    @ApiModelProperty(value = "群聊id")
    private String groupId;

    /**
     * 群主id,群聊为 患者ID
     */
    @ApiModelProperty(value = "群主id,群聊为 患者ID")
    private Long owner;

    /**
     * groupBusinessId 私聊为医生ID
     */
    @ApiModelProperty(value = "业务ID 私聊为医生ID")
    private String groupBusinessId;

    /**
     * 群类型
     */
    @ApiModelProperty(value = "群聊类型")
    private Integer groupType;

}
