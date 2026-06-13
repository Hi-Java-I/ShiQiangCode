package com.drstrong.health.third.party.model.invoice.maycur.request;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author zzw
 */
@Data
public class InvoicingRequest implements Serializable {
    private static final long serialVersionUID = 8917904356352095854L;

    /**
     * 单据编码
     * 默认：SQDJ01
     */
    @NotEmpty(message = "<formSubTypeBizCode>单据编码不能为空")
    @ApiModelProperty("单据编码 默认：SQDJ01")
    private String formSubTypeBizCode;

    /**
     * 外部系统中的开票申请单业务编码。必须系统内唯一，用于判断开票申请单是否已导入
     */
    @NotEmpty(message = "<bizCode>申请单业务编码不能为空")
    @ApiModelProperty("部系统中的开票申请单业务编码")
    private String bizCode;

    /**
     * 收票方bizCode（客户的业务编码）
     */
    @ApiModelProperty("收票方bizCode（客户的业务编码）")
    private String clientBizCode;

    /**
     * 收票方开票信息
     */
    @ApiModelProperty("收票方开票信息")
    private ClientLegalEntityOaDto clientLegalEntityOaDto;

    /**
     * 收票方抬头code，如果不传默认第一个
     */
    @ApiModelProperty("收票方抬头code，如果不传默认第一个")
    private String clientLegalEntityBizCode;

    /**
     * 公司主体code，测试环境默认2，生产传agencyId
     */
    @NotEmpty(message = "<legalEntityBizCode>公司主体code不能为空")
    @ApiModelProperty("公司主体code，测试环境默认2，生产传agencyId")
    private String legalEntityBizCode;

    /**
     * 预计开票时间
     */
    @NotNull(message = "<estimatedDate>预计开票时间不能为空")
    @ApiModelProperty("预计开票时间")
    private Long estimatedDate;

    /**
     * 商业发票：是否是商业发票
     */
//    @ApiModelProperty("是否是商业发票")
//    private Boolean hasEctInvoice;

    /**
     * 是否负数发票
     *
     * 红字发票必填传：true
     * 蓝票非必传
     */
    @ApiModelProperty("是否负数发票,红字发票必填传：true,蓝票非必传")
    private Boolean hasRedInvoice;

    /**
     * 发票类型，定义查看, 默认：普通电子发票传(VAT_ELECTRONIC)
     */
    @NotEmpty(message = "<estimatedInvoiceType>发票类型不能为空")
    @ApiModelProperty("发票类型，定义查看, 默认：普通电子发票传(VAT_ELECTRONIC)")
    private String estimatedInvoiceType;

    /**
     * 导入后的单据状态，为空默认已完成
     * DRAFT：未提交
     * APPROVING：审批中
     * COMPLETED：已完成
     */
    @ApiModelProperty("导入后的单据状态，为空默认已完成")
    private String status;


    /**
     * 提交人工号，单据状态为审批中时必填
     */
    @ApiModelProperty("提交人工号，单据状态为审批中时必填")
    private String submitterBizCode;

    /**
     * 开票申请人工号,默认：SQ01
     */
    @NotEmpty(message = "<applicantBizCode>开票申请人工号不能为空")
    @ApiModelProperty("开票申请人工号,默认：SQ01")
    private String applicantBizCode;

    /**
     * 开票备注
     */
    @ApiModelProperty("开票备注")
    private String applicationComment;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String comment;

    /**
     * 收票人电话
     */
    @ApiModelProperty("收票人电话")
    private String phoneNumber;

    /**
     * 收票邮箱
     */
    @ApiModelProperty("收票邮箱")
    private String email;

    /**
     * 收票地址
     */
    @ApiModelProperty("收票地址")
    private String address;

    /**
     * 商业发票号码：如果是商业发票需要填写商业发票号码
     */
    @ApiModelProperty("商业发票号码，如果是商业发票需要填写商业发票号码")
    private String ectInvoiceNumber;

    /**
     * 蓝字发票开票终端设备编号
     *
     * 1.桐庐医院默认传：661003705362
     * 2.海南医院默认传：661004175439
     * 3.全电发票类型不必传
     * 测试环境默认传：shebeibianhao001
     */
    @ApiModelProperty("蓝字发票开票终端设备编号")
    private String equipmentCode;

    /**
     * 是否自动发送邮件。
     * 若指定为true，并指定了收票邮箱，且该企业配置了发件邮箱，则会在开票申请单完全开票后自动向收票邮箱发送发票。
     * 不填写或指定为false时，将不会自动发送发票
     */
    @ApiModelProperty("是否自动发送邮件")
    private Boolean autoSendMail;

    /**
     * json
     * 自定义字段，key 表示字段的业务编码，value 表示字段的值。value 可以传字符串，数字，数组，也可以传json ,由导入的数据类型决定。
     */
    @ApiModelProperty("扩展字段")
    private JSONObject customObject;

    /**
     * 开票申请单明细说明
     */
    @ApiModelProperty("开票申请单明细说明")
    private List<InvoiceItems> items;
}
