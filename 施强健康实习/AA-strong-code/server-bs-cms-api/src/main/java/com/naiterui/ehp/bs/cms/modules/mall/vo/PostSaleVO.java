package com.naiterui.ehp.bs.cms.modules.mall.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import com.naiterui.ehp.bs.cms.common.json.Url;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 *   售后订单表
 * </pre>
 *
 */
@Data
@ApiModel(description = "售后订单表")
public class PostSaleVO  implements java.io.Serializable {

    @ApiModelProperty(value = "主键")
    private Long id;

//    @TableField(strategy = FieldStrategy.NOT_EMPTY)
    @ApiModelProperty(value = "售后编号")
    private String salesSn;

    private Long orderId;
//    @TableField(strategy = FieldStrategy.NOT_EMPTY)
    @ApiModelProperty(value = "订单号",required = true)
    private String orderSn;

    @ApiModelProperty(value = "退款单号",required = true)
    private String refundOrderSn;

    @ApiModelProperty(value = "退款方式")
    private String refundPayName;

    @ApiModelProperty(value = "退款流水号")
    private String tradeSn;

    @ApiModelProperty(value = "售后类型(0:未收货，仅退款,1:已收货，仅退款,2:已收货，退款退货,3:未收货，退款退货)")
    private Integer salesType;

    @ApiModelProperty(value = "售后状态(0:待收货未退款(待收货),1:已收货待退款(待退款),2:(已结束)已退款,3:已取消,4:待收货已退款,5:需报损)")
    private Integer salesStatus;

    @ApiModelProperty(value = "商品单状态(0:订单已发货,1:订单已签收)")
    private Integer orderStatus;

    @ApiModelProperty(value = "中药材列表")
    private List<MedicineDetail> medicineDetails;

    @ApiModelProperty(value = "处方ID")
    private Long recomId;

    @ApiModelProperty(value = "1 西医处方 2 中医处方 3 商品")
    private Integer recomType;

    @ApiModelProperty(value = "实退金额（退款总额）")
    private String salesPay;

    @ApiModelProperty("应退金额(元)")
    private BigDecimal shouldRefund;

    @ApiModelProperty(value = "支付渠道 1 微信 2 宁波银行")
    private Integer channelType;

    @ApiModelProperty(value = "退货药店id")
    private Long pharmacyId;

    @ApiModelProperty(value = "退货药房id")
    private Long warehouseId;

    @ApiModelProperty(value = "退货药店/药房")
    private String wpName;

    @ApiModelProperty(value = "联系人")
    private String receiver;

    @ApiModelProperty(value = "联系电话")
    // @SensitiveMobile
    private String phone;

    @ApiModelProperty(value = "中宝回调状态：0-已同步，1-未同步")
    private Integer confirmStatus;

    @ApiModelProperty(value = "中宝回调是否修改金额")
    private boolean confirmTips;

    @ApiModelProperty(value = "售后原因")
    private String salesReason;

    @ApiModelProperty(value = "退款时间")
    private String refundAt;

    @ApiModelProperty(value = "退款时间")
    private String refundAtFrom;

    @ApiModelProperty(value = "退款时间")
    private String refundAtTo;

    @ApiModelProperty(value = "退货时间")
    private String returnedAt;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "创建时间")
    private String createdAtFrom;

    @ApiModelProperty(value = "创建时间")
    private String createdAtTo;

    @ApiModelProperty(value = "更新时间")
    private Date changedAt;

    @ApiModelProperty(value = "发起人")
    private String createdBy;

    @ApiModelProperty(value = "签名图片文件路径")
    private String sealImage;

    @ApiModelProperty(value = "实退邮费")
    private BigDecimal freight;

    @ApiModelProperty("应退邮费")
    private BigDecimal shouldRefundFreight;

    @ApiModelProperty(value = "原订单邮费")
    private BigDecimal realFreight;

    @ApiModelProperty(value = "售后订单明细")
    private List<PostSaleItemVO> salesItemVos=new ArrayList<>();

    @ApiModelProperty(value = "售后订单状态时间")
    private PostSaleOrderStatusVO postSaleOrderStatusVO;

    @ApiModelProperty(value = "取消订单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date cancleTime;

    @ApiModelProperty(value = "日志明细")
    private List<PostSaleLogVO> logVos=new ArrayList<>();

    @Url(config = "file.url.read-prefix.postsale", code = "3",type = "config")
    @ApiModelProperty("上传图片列表")
    private List<String> images;

    @ApiModelProperty("接收图片列表")
    private List<String> imageb2c;

    @ApiModelProperty(value = "退款方式: 0：线上，1：线下")
    private Integer refundMethod;

    @ApiModelProperty(value = "售后原因选择字典 sales_selection")
    private  Integer saleSelection;

    @ApiModelProperty(value = "售后原因选择描述")
    private  String saleSelectionStr;

    @ApiModelProperty(value = "药房/药店Id")
    private Long wpId;

    @ApiModelProperty(value = "类型：0药房，1药店")
    private Integer wpType;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "ture:已审核;false:未审核")
    private Boolean hasCheck;

    @Dict(type = "pay_type")
    @ApiModelProperty(value = "支付类型")
    private Integer payType;

}
