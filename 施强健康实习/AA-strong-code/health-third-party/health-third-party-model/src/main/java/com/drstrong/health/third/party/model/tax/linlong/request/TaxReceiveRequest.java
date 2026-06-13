package com.drstrong.health.third.party.model.tax.linlong.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/17 20:20
 */
@Data
@ApiModel(description = "税务状态接收请求体")
@Valid
public class TaxReceiveRequest implements Serializable {
    private static final long serialVersionUID = 3439718754452949683L;

    @ApiModelProperty("供应商编号 1 霖珑云")
    @NotNull(message = "供应商编号不能为空")
    private Integer supplierId;

    @ApiModelProperty("公司编号")
    @NotNull(message = "公司编号不能为空")
    private Integer companyId;

    @ApiModelProperty("签署人身份证")
    @NotEmpty(message = "签署人身份证不能为空")
    private String idCard;

    @ApiModelProperty("意愿认证状态 1. 审核成功 2.审核失败")
    @NotNull(message = "意愿认证状态不能为空")
    private Integer auditStatus;

    @ApiModelProperty("意愿认证信息，失败时候返回原因")
    private String auditMessage;

    @ApiModelProperty("税务状态（根据三方状态定义枚举）")
    @NotNull(message = "税务状态不能为空")
    private Integer taxStatus;

    @ApiModelProperty("税务审核信息，失败时候返回原因")
    private String taxMessage;

    @ApiModelProperty("委托协议状态 1.已完成 2.未完成")
    private Integer entrustConStatus;
}
