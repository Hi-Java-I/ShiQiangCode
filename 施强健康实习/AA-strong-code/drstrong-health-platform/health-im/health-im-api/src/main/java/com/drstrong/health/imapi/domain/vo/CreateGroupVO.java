package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 创建群聊返回群聊id
 * @author xushaohua
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateGroupVO implements Serializable {

    private static final long serialVersionUID = 1L;

    public CreateGroupVO (String groupId) {
        this.groupId = groupId;
    }


    /**
     * 群聊id
     */
    @ApiModelProperty(value = "群聊id",required = true)
    private String groupId;

    /**
     * 群聊id
     */
    @ApiModelProperty(value = "群主id",required = false)
    private String owner;

    /**
     * 群聊id
     */
    @ApiModelProperty(value = "患者id",required = false)
    private String patientId;
}
