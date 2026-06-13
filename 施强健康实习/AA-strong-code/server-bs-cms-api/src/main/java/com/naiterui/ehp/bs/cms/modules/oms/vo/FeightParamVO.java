package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(description = "运费查询条件")
public class FeightParamVO implements java.io.Serializable {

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
    @ExcelProperty(value = "流水号",index = 7 )
    @ApiModelProperty(value = "支付流水号")
    private String paySerialNumber;

    @ApiModelProperty(value = "药店或者药房id")
    @ExcelIgnore
    private Long wpId;

    @ApiModelProperty(value = "类型：0药房，1药店")
    @ExcelIgnore
    private Integer wpType;

    @ApiModelProperty(value = "收款渠道")
    private Integer channelType;
    /**
     * 支付时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String payTimeFrom;
    /**
     * 支付时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String payTimeTo;

    /**
     * 退款时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "退款时间")
    private String refundAtFrom;
    /**
     * 退款时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "退款时间")
    private String refundAtTo;

    @ExcelIgnore
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdAtFrom;
    @ExcelIgnore
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdAtTo;

}

