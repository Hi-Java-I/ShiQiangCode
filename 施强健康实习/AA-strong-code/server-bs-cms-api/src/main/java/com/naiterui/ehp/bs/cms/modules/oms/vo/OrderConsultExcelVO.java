package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class OrderConsultExcelVO implements java.io.Serializable {

    private static final long serialVersionUID = 2998949456302720099L;
    
    @ColumnWidth(30)
    @ExcelProperty(value = "订单号", index = 0 )
    private String orderSn;

    @ColumnWidth(12)
    @ExcelProperty(value = "用户id", index = 1 )
    private Long userId;

    @ColumnWidth(11)
    @ExcelProperty(value = "用户名", index = 2 )
    private String userName;

    @ColumnWidth(11)
    @ExcelProperty(value = "医生名", index = 3 )
    private String doctorName;

    @ExcelIgnore
    private Integer agencyId;

    @ColumnWidth(21)
    @ExcelProperty(value = "所属互联网医院", index = 4 )
    private String agencyName;
    
    @ExcelProperty(value = "问诊费", index = 5 )
    private Float consultPrice;

    @ExcelProperty(value = "优惠券", index = 6 )
    private Float discountAmount;

    @ExcelProperty(value = "实付", index = 7 )
    private Float realPayAmount;

    @ColumnWidth(30)
    @ExcelProperty(value = "微信三方流水号", index = 8 )
    private String channelTradeSn;
    /**
     * 支付状态(0:未支付,1:已支付,2:退款)
     */
    @ExcelIgnore
    private Integer payStatus;

    /**
     *  问诊订单状态(0:待支付;1:进行中;2已结束;3:已取消;4:已删除 )
     */
    @ExcelIgnore
    private Integer status;

    @ExcelProperty(value = "订单状态", index = 9 )
    private String statusStr;
    /**
     * 支付状态(0:未支付,1:已支付,2:退款)
     */
    @ExcelProperty(value = "支付状态", index = 10 )
    private String payStatusStr;

    @ColumnWidth(23)
    @ExcelProperty(value = "创建时间", index = 11 )
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderTime;

    @ColumnWidth(23)
    @ExcelProperty(value = "支付时间", index = 12 )
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @ExcelIgnore
    @ApiModelProperty(value = "选择导出的数据")
    private List<Long> ids;

    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String orderTimeFrom;
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String orderTimeTo;

    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String payTimeFrom;
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String payTimeTo;
}

