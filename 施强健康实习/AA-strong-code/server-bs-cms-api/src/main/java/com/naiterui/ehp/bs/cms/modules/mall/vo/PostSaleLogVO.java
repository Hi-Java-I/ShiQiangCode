package com.naiterui.ehp.bs.cms.modules.mall.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * <pre>
 *      售后订单变更日志表
 * </pre>
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class PostSaleLogVO implements java.io.Serializable {
    
    public static final String CONFIRM_RECEIPT = "确认收货";
    public static final String CONFIRM_REFUND = "确认退款";
    public static final String CANCLE_POSTSALE = "取消订单";

    @ApiModelProperty(value = " 订单ID")
    private Long salesId;

    @ApiModelProperty(value = " 操作内容")
    private String content;

    @ApiModelProperty(value = " 操作之前订单状态")
    private String beforeOrderStatus;

    @ApiModelProperty(value = " 操作之后订单状态")
    private Integer afterOrderStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date changedAt;
    @ApiModelProperty(value = "修改人")
    private String changedBy;
}
