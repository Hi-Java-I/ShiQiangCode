package com.drstrong.health.order.model.dto;

import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoExtendVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: MallOrderConfirmDTO
 * @Author:fant
 * @Description: 商城订单提交返回对象
 * @Date:Create in 17:15 2022/8/11
 * @version: V2.0
 */
@Data
public class MallOrderConfirmDTO implements Serializable {
    private static final long serialVersionUID = -6030756000416142553L;

    /**
     * 中药预拆单结果
     */
    private List<MallSettlementChineseVO> chineseMedications;

    /**
     * 是否有地址信息
     */
    private Boolean hasAddress = Boolean.FALSE;
    /**
     * 地址信息
     */
    private OrderAddressVO address;

    /**
     * 收货地址的区域id
     */
    private Long cityId;

    /**
     * 商品总价
     */
    private BigDecimal productTotalAmount;
    /**
     * 支付总价
     */
    private BigDecimal mallTotalAmount;

    /**
     * 订单运费结果
     */
    private DeliveryAmountResultDTO deliveryAmountResult;
    /**
     * 供应商及价格map
     */
    Map<Long, BigDecimal> supplierIdAndProductTotalAmountMap;

    /**
     * 药材id及对应的product信息
     */
    private Map<Long, ChineseSkuInfoExtendVO> medicineIdAndSkuInfoMap;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 店铺id
     */
    private Long storeId;
    /**
     * 互联网医院id
     */
    private Integer agencyId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 父订单编号，如果是父订单，则此值为0
     */
    private String parentOrderSn;

    /**
     * 支付方式
     */
    private Integer payType;

    /**
     * 商城是否可以下单
     */
    private Boolean isCanOrder = Boolean.TRUE;
}
