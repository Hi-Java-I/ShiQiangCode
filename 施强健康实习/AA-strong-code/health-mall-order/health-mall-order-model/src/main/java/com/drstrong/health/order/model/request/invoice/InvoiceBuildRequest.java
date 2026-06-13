package com.drstrong.health.order.model.request.invoice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName: InvoiceBuildRequest
 * @Author:fant
 * @Description: 申请开票请求对象
 * @Date:Create in 21:11 2023/9/6
 * @version: 发票改每刻1.0
 */
@Data
@NoArgsConstructor
@ApiModel(value = "InvoiceBuildRequest", description = "申请开票请求对象")
public class InvoiceBuildRequest implements Serializable {
    private static final long serialVersionUID = -5804122199989855684L;

    @ApiModelProperty("订单编号")
    @NotBlank(message = "订单编号不能为空")
    private String orderSn;

    @ApiModelProperty("开票金额")
    private BigDecimal invoiceAmount;

    /**
     * 开票状态(1:待开票,2:开票中,3:开票成功,4开票失败)
     */
    @ApiModelProperty("开票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("商品主图")
    private String masterImageUrl;

    @ApiModelProperty("抬头类型:0个人或事业单位，1企业")
    @NotNull(message = "抬头类型不能为空")
    //todo 范围校验
    private Integer invoiceTitleType;

    @ApiModelProperty("发票抬头")
    @NotBlank(message = "发票抬头不能为空")
    @Length(max = 100, message = "发票抬头不能超过100个字符")
    private String invoiceTitle;

    @ApiModelProperty("税号")
    @Length(max = 20, message = "税号过长")
    private String invoiceTaxNo;

    @ApiModelProperty("开户银行")
    @Length(max = 70, message = "开户银行过长")
    private String accountOpenBank;

    @ApiModelProperty("银行账号")
    @Length(max = 30, message = "银行账号过长")
    private String buyerAccount;

    @ApiModelProperty("企业地址")
    @Length(max = 80, message = "企业地址过长")
    private String businessAddress;

    @ApiModelProperty("企业电话")
    @Length(max = 20, message = "企业电话过长")
    private String businessPhone;

    @ApiModelProperty("邮箱")
    @Length(max = 255, message = "发票邮箱过长")
    private String receiveEmail;

}
