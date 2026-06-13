package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel(description = "运费退款")
public class FeightRefundVO implements java.io.Serializable {

    private static final long serialVersionUID = 1965125238050057446L;

    @ApiModelProperty(value = "售后单号")
    @ExcelProperty(value = "售后单号", index = 0 )
    private String salesSn;
    @ColumnWidth(20)
    @ExcelProperty(value = "订单号", index = 1 )
    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ExcelIgnore
    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ColumnWidth(25)
    @ExcelProperty(value = "所属互联网医院", index = 2 )
    @ApiModelProperty(value = "所属互联网医院")
    private String agencyName;

    @ColumnWidth(25)
    @ApiModelProperty(value = "所属药房")
    @ExcelProperty(value = "所属药房/药店", index = 3 )
    private String wpName;

    @ColumnWidth(25)
    @ApiModelProperty(value = "收款渠道")
    @ExcelProperty(value = "收款渠道", index = 4 )
    private String channelTypeStr;

    @ExcelIgnore
    private Integer channelType;


    @ApiModelProperty("应退邮费(元)")
    @ExcelProperty(value = "应退邮费(元)", index = 5 )
    private BigDecimal shouldRefundFreight;

    @ExcelProperty(value = "实退运费(元)", index = 6 )
    @ApiModelProperty(value = "实退运费(元)")
    private String freight;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间", index = 7 )
    @ApiModelProperty(value = "订单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;


    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间", index = 8 )
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @ColumnWidth(25)
    @ExcelProperty(value = "流水号",index = 9 )
    @ApiModelProperty(value = "支付流水号")
    private String paySerialNumber;

    @ColumnWidth(20)
    @ExcelProperty(value = "退款时间", index = 10 )
    @ApiModelProperty(value = "退款时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date refundAt;

    @ExcelIgnore
    @ApiModelProperty(value = "售后状态")
    private Integer salesStatus;

    @ColumnWidth(12)
    @ExcelProperty(value = "售后状态", index = 11)
    private String salesStatusStr;


    @ApiModelProperty(value = "药店或者药房id")
    @ExcelIgnore
    private Long wpId;

    @ApiModelProperty(value = "类型：0药房，1药店")
    @ExcelIgnore
    private Integer wpType;


}

