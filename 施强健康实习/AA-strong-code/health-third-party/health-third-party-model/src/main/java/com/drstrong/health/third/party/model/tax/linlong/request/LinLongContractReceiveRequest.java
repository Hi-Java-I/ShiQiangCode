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
 * @data 2022/9/17 17:48
 */
@Data
@ApiModel(description = "合同接收请求体")
@Valid
public class LinLongContractReceiveRequest implements Serializable {
    private static final long serialVersionUID = -5797739420262430448L;
    @ApiModelProperty("供应商编号 1 霖珑云")
    @NotNull(message = "供应商编号不能为空")
    private Integer supplierId;

    @ApiModelProperty("公司编号")
    @NotNull(message = "公司编号不能为空")
    private Integer companyId;

    @ApiModelProperty("签署人身份证")
    @NotEmpty(message = "签署人身份证不能为空")
    private String idCard;

    @ApiModelProperty("合同编号")
    @NotEmpty(message = "合同编号不能为空")
    private String contractNo;

    @ApiModelProperty("合同名称")
    private String contractName;

    @ApiModelProperty("合同类型 1.委托注册协议 2.业务承揽协议")
    @NotNull(message = "合同类型")
    private Integer contractType;

    @ApiModelProperty("合同状态 1.已完成 2.未完成")
    @NotNull(message = "合同状态")
    private Integer contractStatus;

    @ApiModelProperty("合同创建时间")
    @NotNull(message = "合同创建不能为空")
    private Long createTime;

    @ApiModelProperty("合同签署时间")
    private Long signTime;

    @ApiModelProperty("合同有效开始日")
    private Long contractFrom;

    @ApiModelProperty("合同有效结束日")
    private Long contractTo;

    @ApiModelProperty("合同地址")
    @NotEmpty(message = "合同地址不能为空")
    private String contractUrl;
}
