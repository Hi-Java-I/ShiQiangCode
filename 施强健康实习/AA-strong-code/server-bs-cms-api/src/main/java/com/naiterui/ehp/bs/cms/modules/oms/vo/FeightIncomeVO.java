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
@ApiModel(description = "运费收入明细")
public class FeightIncomeVO implements java.io.Serializable {

    private static final long serialVersionUID = 1965125238050057446L;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单号", index = 0 )
    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ColumnWidth(25)
    @ExcelProperty(value = "所属互联网医院", index = 1 )
    @ApiModelProperty(value = "所属互联网医院")
    private String agencyName;

    @ColumnWidth(25)
    @ApiModelProperty(value = "所属药房")
    @ExcelProperty(value = "所属药房/药店", index = 2 )
    private String wpName;


    @ExcelProperty(value = "运费", index = 3 )
    @ApiModelProperty(value = "运费")
    private String freight;


    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间", index = 4 )
    @ApiModelProperty(value = "订单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;


    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间", index = 5 )
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    @ColumnWidth(25)
    @ApiModelProperty(value = "收款渠道")
    @ExcelProperty(value = "收款渠道", index = 6 )
    private String channelTypeStr;

    @ExcelIgnore
    private Integer channelType;
    @ColumnWidth(25)
    @ExcelProperty(value = "流水号",index = 7 )
    @ApiModelProperty(value = "支付流水号")
    private String paySerialNumber;

    @ExcelIgnore
    @ApiModelProperty(value = "订单状态Id(1:待付款,2:待发货,3:已发货,4:已完成,5:已取消,6:退货中,7:已退货,8:已关闭)")
    private Integer orderStatus;

    @ColumnWidth(12)
    @ExcelProperty(value = "订单状态", index = 8)
    private String orderStatusStr;

    @ExcelIgnore
    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;


    @ApiModelProperty(value = "药店或者药房id")
    @ExcelIgnore
    private Long wpId;

    @ApiModelProperty(value = "类型：0药房，1药店")
    @ExcelIgnore
    private Integer wpType;
    @ExcelIgnore
    private Integer returned;

}

