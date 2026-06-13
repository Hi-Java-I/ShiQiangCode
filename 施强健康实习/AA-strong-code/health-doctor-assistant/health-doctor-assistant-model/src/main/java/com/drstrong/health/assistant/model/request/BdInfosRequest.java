package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

@Data
@ApiModel("查询BD信息请求类")
public class BdInfosRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("BD 的userIds")
    private Set<Long> ucUserIds;

}
