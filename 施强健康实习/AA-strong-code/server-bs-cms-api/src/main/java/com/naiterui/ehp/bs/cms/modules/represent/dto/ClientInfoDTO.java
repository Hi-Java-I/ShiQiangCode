package com.naiterui.ehp.bs.cms.modules.represent.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/11/4
 * @Description:
 */
@Data
@ApiModel(value = "员工信息")
public class ClientInfoDTO {
    @ApiModelProperty(value = "员工姓名")
    private String representName;
    @ApiModelProperty(value = "客户姓名")
    private String clientName;
    @ApiModelProperty(value = "客户茴茴编号")
    private Long clientId;
    @ApiModelProperty(value = "医院")
    private String hospitalName;
}