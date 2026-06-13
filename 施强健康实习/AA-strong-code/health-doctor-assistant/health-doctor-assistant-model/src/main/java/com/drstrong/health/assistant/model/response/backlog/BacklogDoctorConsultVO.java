package com.drstrong.health.assistant.model.response.backlog;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/5/15 11:30
 */
@Data
public class BacklogDoctorConsultVO implements Serializable {

    @ApiModelProperty(value = "三方群聊id")
    private String groupId;

}
