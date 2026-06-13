package com.drstrong.health.third.party.model.invoice.maycur.request;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author zzw
 */
@Data
public class InvoiceItems implements Serializable {

    /**
     * 业务编码
     */
    @ApiModelProperty("业务编码")
    private String bizCode;

    /**
     * 产品bizcode
     * <p>
     * 默认传：2309080001
     * 云票虚拟物料用来接数据
     */
    @NotEmpty(message = "<productBizCode>产品bizcode不能为空")
    @ApiModelProperty("产品bizcode，默认传：2309080001")
    private String productBizCode;

    /**
     * 规格型号，发票上需体现的规格型号
     */
    @ApiModelProperty("规格型号，发票上需体现的规格型号")
    private String applicationVariant;

    /**
     * 税率
     */
    @ApiModelProperty("税率,没有则不传")
    private Double taxPercent;

    /**
     * 开票名称
     */
    @ApiModelProperty("开票名称")
    private String invoiceName;

    /**
     * 数量
     */
    @NotNull(message = "<quantity>数量不能为空")
    @ApiModelProperty("数量")
    private BigDecimal quantity;

    /**
     * 币种 默认：CNY
     */
    @NotEmpty(message = "<forexName>币种不能为空")
    @ApiModelProperty("币种 默认：CNY")
    private String forexName;

    /**
     * 外汇汇率 默认：1
     */
    @NotNull(message = "<exchangeRate>外汇汇率不能为空")
    @ApiModelProperty("外汇汇率 默认：1")
    private Double exchangeRate;

    /**
     * 税收分类编码【短码/长码】，若填写则以填写值为主；若不填写则从产品信息中带出税收分类编码
     * <p>
     * 施强物料上对应的税收分类
     */
    @ApiModelProperty("物料上对应的税收分类")
    private String taxClassShortCode;

    /**
     * 单位
     * <p>
     * 施强物料上对应的单位
     */
    @ApiModelProperty("物料上对应的单位")
    private String applicationUnit;

    /**
     * 自定义字段，key 表示字段的业务编码，value 表示字段的值。value 可以传字符串，数字，数组，也可以传json ,由导入的数据类型决定。
     */
    @ApiModelProperty("扩展字段")
    private JSONObject customObject;

    /**
     * 字段顺序级别（序号）
     * 不传或者相同随机排序
     */
    @ApiModelProperty("字段顺序级别")
    private Integer sortIndex;

    /**
     * 开票单条明细含税金额，优先级：1
     */
    @ApiModelProperty("开票单条明细含税金额")
    private BigDecimal priceWithTax;

    /**
     * 开票单条明细含税金额，优先级：2
     */
    @ApiModelProperty("开票单条明细含税金额")
    private BigDecimal priceWithoutTax;

    /**
     * 开票单条明细含税金额，优先级：3
     * <p>
     * 目前只传含税总额
     */
    @ApiModelProperty("开票单条明细含税金额，目前只传含税总额")
    private BigDecimal amountWithTax;

    /**
     * 开票单条明细未税金额，优先级：4
     */
    @ApiModelProperty("开票单条明细未税金额")
    private BigDecimal amountWithoutTax;

    /**
     * 业务员工号（传多个默认只取第一个）
     */
    @ApiModelProperty("业务员工号")
    private String[] businessUser;

    /**
     * 开票备注
     */
    @ApiModelProperty("开票备注")
    private String invoiceComment;

    /**
     * groupId	分组编号
     */
    @ApiModelProperty("分组编号")
    private String groupId;

    /**
     * 是否为折扣行，折扣行不校验&导入其他字段，折扣行前一行为被折扣行
     */
    @ApiModelProperty("是否为折扣行")
    private Boolean discount;

    /**
     * 折扣金额，含税
     */
    @ApiModelProperty("折扣金额，含税")
    private BigDecimal discountAmount;

    /**
     * 折扣率
     */
    @ApiModelProperty("折扣率")
    private Double discountRate;

    /**
     * 优惠政策
     * <p>
     * TAX_FREE  ：免税
     * NOT_TAXED   ：不征税
     * NORMAL_ZERO_RATE_TAX   ：普通零税率
     */
    @ApiModelProperty("优惠政策，税率为零或没有传：TAX_FREE")
    private String favarablePolicyType;

    /**
     * 原发票信息集合数组
     */
    @ApiModelProperty("原发票信息集合数组")
    private List<OriginInvoice> blueInvoiceDto;

    /**
     * 原开票设备编号，填写则会校验，不填写不校验
     */
    @ApiModelProperty("原开票设备编号")
    private String taxEquipmentCode;
}
