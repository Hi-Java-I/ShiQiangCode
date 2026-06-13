package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.drstrong.health.order.constants.enums.OrderReceiverTypeEnum;
import com.drstrong.health.order.model.vo.OrderAddressVO;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 订单扩展表：收货人信息存储
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Accessors(chain = true)
@TableName("oms_order_receiver")
public class OrderReceiverDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 0:购物订单，1:退货订单
     */
    private Integer orderType;

    /**
     * b2c的地址id
     */
    private Long shippingInfoId;

    /**
     * 收货人姓名
     */
    private String receiverName;

    /**
     * 收货人电话
     */
    private String phone;

    /**
     * 收货人邮编
     */
    private String postCode;

    /**
     * 省份/直辖市
     */
    private String province;

    /**
     * 前端回写需要的cityId
     */
    private Long cityId;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String county;

    /**
     * 详细地址
     */
    private String detailAddress;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    private Boolean delFlag;



    public void createByAddress(Long userId,String orderParentSn, OrderReceiverTypeEnum orderReceiverTypeEnum, OrderAddressVO address) {
        this.orderSn = orderParentSn;
        this.orderType = orderReceiverTypeEnum.getCode();
        this.shippingInfoId = address.getShippingInfoId();
        this.receiverName = address.getReceiverName();
        this.phone = address.getPhone();
        this.postCode = address.getPostCode();
        this.province = address.getProvince();
        this.city = address.getCity();
        this.cityId = address.getCityId();
        this.county = address.getCounty();
        this.detailAddress = address.getDetailAddress();
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = false;

    }
}
