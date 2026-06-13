package com.naiterui.ehp.bs.cms.modules.oms.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/**
 * <pre>
 *      退货订单审核日志
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-02-19 10:27
 * @since 1.0.0
 */
@Data
@TableName("e_return_goods_order_audit_log")
public class ReturnGoodsOrderAuditLog implements java.io.Serializable {

    private static final long serialVersionUID = -3088010656080441816L;
    /**
     * 主键
     */
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderSn;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 乐观锁
     */
    private Integer version;


}
