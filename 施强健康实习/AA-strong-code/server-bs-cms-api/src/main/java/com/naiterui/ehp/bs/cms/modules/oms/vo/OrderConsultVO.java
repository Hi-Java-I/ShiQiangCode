package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;

@Data
@ApiModel(description = "问诊订单")
public class OrderConsultVO implements java.io.Serializable {
    private static final Logger LOGGER = LoggerFactory.getLogger(PageParamsVO.class);

    private static final long serialVersionUID = -7761538073436017340L;
    @ApiModelProperty(value = "订单ID")
    private Long id;
    @ApiModelProperty(value = "订单号")
    private String orderSn;
    
    @ApiModelProperty(value = "下单用户id")
    private Long userId;
    
    @ApiModelProperty(value = "用户名称")
    private String userName;
    
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "微信三方流水号")
    private String channelTradeSn;
    
    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;
    
    @ApiModelProperty(value = "互联网医院名字")
    private String agencyName;
    
    @ApiModelProperty(value = "互联网医院名字")
    private String consultPrice;
    
    @ApiModelProperty(value = "问诊订单支付状态(1:待支付;2支付成功;3:支付失败;4:支付中;5:关闭5;6退款,7：免费,8:取消)")
    @Dict(type = "consult_pay_status")
    private Integer payStatus;

    @ApiModelProperty(value = "问诊订单状态(0:待支付;1:进行中;2已结束;3:已取消;4:已删除 )")
    private Integer status;

    @ApiModelProperty(value = "订单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderTime;
    
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @ApiModelProperty(value = "订单时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String orderTimeFrom;
    @ApiModelProperty(value = "订单时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String orderTimeTo;

    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String payTimeFrom;
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String payTimeTo;

    @ApiModelProperty(value = "选择导出的数据")
    private List<String> orderSns;

}

