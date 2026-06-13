package com.drstrong.health.user.dto.request.register;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class ErpRegisterRequest extends RegisterRequest {
    @NotEmpty(message = "erpId不能为空")
    @ApiModelProperty("erpId")
    private String erpId;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("公司Id")
    private Long companyId;

    @ApiModelProperty("医助工单类型 1:医助医生 2:测试医助 3:销售医助")
    private Integer workOrderType;
}
