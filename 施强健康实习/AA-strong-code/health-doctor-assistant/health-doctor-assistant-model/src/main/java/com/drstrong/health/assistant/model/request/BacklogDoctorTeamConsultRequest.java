package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/5/15 11:23
 */
@Data
public class BacklogDoctorTeamConsultRequest implements Serializable {

    @ApiModelProperty("代办id")
    private Long backlogId;

    @ApiModelProperty("处理类型  0：拒绝 1：接诊")
    private Integer handType;

}
