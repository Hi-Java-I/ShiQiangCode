package com.drstrong.health.third.party.model.invoice.maycur.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * @author zzw
 */
@Data
public class ClientLegalEntityOaDto implements Serializable {

    private static final long serialVersionUID = -2468786301296797237L;

    /**
     * 名称
     */
    @NotEmpty(message = "<invoiceTitle>名称不能为空")
    @ApiModelProperty("名称")
    private String invoiceTitle;

    /**
     * 税号
     */
    @ApiModelProperty("税号")
    private String dutyParagraph;

    /**
     * 地址
     */
    @ApiModelProperty("地址")
    private String address;

    /**
     * 电话
     */
    @ApiModelProperty("电话")
    private String phone;

    /**
     * 账号
     */
    @ApiModelProperty("账号")
    private String account;

    /**
     * 开户行
     */
    @ApiModelProperty("开户行")
    private String bankBranchName;
}
