package com.drstrong.health.order.model.dto;

import com.drstrong.health.order.model.entity.OrderDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName: MallOrderSubmitDTO
 * @Author:fant
 * @Description: 商城订单提交dto对象
 * @Date:Create in 16:45 2022/8/10
 * @version: v2.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MallOrderSubmitDTO implements Serializable {

    private static final long serialVersionUID = -6638356509629902314L;

    /**
     * 父订单编号
     */
    private String parentOrderSn;
    /**
     * 父订单id
     */
    private Long parentOrderId;

    /**
     * 互联网医院id
     */
    private Integer agencyId;
    /**
     * 父订单信息
     */
    private OrderDO parentOrder;
    /**
     * 子订单信息
     */
    private  SubOrdersAndItemsCombineDTO subOrdersAndItemsCombineDTO;


}
