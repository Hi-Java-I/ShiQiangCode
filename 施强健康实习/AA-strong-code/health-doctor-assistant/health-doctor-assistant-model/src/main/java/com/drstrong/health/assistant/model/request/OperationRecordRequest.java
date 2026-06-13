package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("操作记录实体类")
public class OperationRecordRequest implements Serializable {

    @ApiModelProperty(value = "操作的业务ID")
    @NotNull(message = "操作的业务ID不能为空")
    private Long operationBusinessId;

    @ApiModelProperty(value = "操作记录业务类型：1-医助操作工单记录  可以不传 不传默认1")
    private Integer operationType = 1;

    @ApiModelProperty(value = "操作人角色  不需要传")
    private Integer operationRole;

    @ApiModelProperty(value = "操作人ucUserId  不需要传")
    private Long operationUserId;

    @ApiModelProperty(value = "操作人姓名")
    private String operationName;

    @ApiModelProperty(value = "操作描述 根据情况传  可以不描述为空")
    private String operationDesc;

}
