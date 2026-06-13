package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.order.SubmitOrderDTO;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @ClassName: OrderCombineOrderDO
 * @Author:fant
 * @Description: 虚拟父订单表
 * @Date:Create in 20:48 2022/8/4
 * @version: v2.0
 */
@Data
@Accessors(chain = true)
@TableName("oms_order_combine")
public class OrderCombineDO implements Serializable {
    private static final long serialVersionUID = 1820207436131859803L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 虚拟父订单编号
     */
    private String orderSn;
    /**
     * b2c父订单id
     */
    private Long b2cOrderId;

    /**
     * b2c父订单编号
     */
    private String b2cOrderSn;

    /**
     * 商城父订单id
     */
    private Long mallOrderId;

    /**
     * 商城父订单编号
     */
    private String mallOrderSn;
    /**
     * 虚拟父订单状态：1待支付；2已支付；5已取消；默认1
     */
    private Integer orderStatus;

    /**
     * 实际支付总金额
     */
    private Integer payTotalAmount;
    /**
     * 运费金额
     */
    private Integer deliveryAmount;
    /**
     * 店铺id
     */
    private Long storeId;
    /**
     * 用户id
     */
    private Long userId;

    /**
     * 创建(提交)时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    private Boolean delFlag;

    /**
     * 版本号，用来做乐观锁控制
     */
    private Integer version;


    /**
     * 获取虚拟父订单支付状态
     *
     * @return
     */
    public Boolean getPayStatus() {
        if (OrderStatusEnum.WAIT_DELIVER.getCode().equals(orderStatus)) {
            return Boolean.TRUE;
        } else {
            return Boolean.FALSE;
        }
    }

    /**
     * 创建虚拟父订单
     * 供应链四期新增
     *
     * @param submitOrderDTO
     */
    public void createOrderCombineDO(SubmitOrderDTO submitOrderDTO) {
        this.orderSn = submitOrderDTO.getCombineOrderSn();
        this.b2cOrderId = null;
        this.b2cOrderSn = null;
        this.mallOrderId = submitOrderDTO.getParentOrder().getId();
        this.mallOrderSn = submitOrderDTO.getParentOrder().getOrderSn();
        this.orderStatus = OrderStatusEnum.WAIT_PAYMENT.getCode();
        this.payTotalAmount = submitOrderDTO.getPayTotalAmount();
        this.deliveryAmount = submitOrderDTO.getDeliveryAmount();
        this.storeId = submitOrderDTO.getStoreId();
        this.userId = submitOrderDTO.getUserId();
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = Boolean.FALSE;
        this.version = 1;
    }
}
