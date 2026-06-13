package com.drstrong.health.cure.vo.old;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class OrderConsultExcelVO implements java.io.Serializable {

    private static final long serialVersionUID = 2998949456302720099L;

    private String orderSn;

    private Long userId;

    private String userName;

    private String doctorName;

    private String channelTradeSn;

    private Integer agencyId;

    private String agencyName;

    private Float consultPrice;

    private Float discountAmount;

    private Float realPayAmount;
    /**
     * 支付状态(0:未支付,1:已支付,2:退款)
     */
    private Integer payStatus;

    /**
     *  问诊订单状态(0:待支付;1:进行中;2已结束;3:已取消;4:已删除 )
     */
    private Integer status;

    private String statusStr;
    /**
     * 支付状态(0:未支付,1:已支付,2:退款)
     */
    private String payStatusStr;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @ApiModelProperty(value = "选择导出的数据")
    private List<Long> ids;


    @JsonFormat(pattern = "yyyy-MM-dd")
    private String orderTimeFrom;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private String orderTimeTo;


    @JsonFormat(pattern = "yyyy-MM-dd")
    private String payTimeFrom;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private String payTimeTo;
}

