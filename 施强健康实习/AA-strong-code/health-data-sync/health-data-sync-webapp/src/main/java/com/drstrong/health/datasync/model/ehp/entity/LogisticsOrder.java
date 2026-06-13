package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@Accessors(chain = true)
@TableName("e_logistics_order")
public class LogisticsOrder implements Serializable {

    private static final long serialVersionUID = -638393116719669533L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单Id
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderSn;

    /**
     * 物流单号
     */
    private String deliveryId;

    @TableField("e_logistics_company_id")
    private Long logisticsCompanyId;

    /**
     * 0:正常配送单 1:上门取件 2:退货单
     */
    private Integer type;

    /**
     * 0: 正常  1：异常
     */
    private Integer status;

    /**
     * 订单备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 是否删除
     */
    private Integer delFlag = 0;

    /**
     * 乐观锁
     */
    private Integer version;

}