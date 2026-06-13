package com.drstrong.health.order.constants.enums;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * CMS 后台页面展示的订单状态
 * <p> 该枚举仅用于 CMS 页面展示使用 </>
 *
 * @author liuqiuyi
 * @date 2022/8/9 14:51
 */
@Getter
@AllArgsConstructor
@ToString
public enum CmsPageOrderStatusEnum {

    WAIT_PAYMENT(1, "待付款", "用户下单成功,等待付款"),
    CANCELED_SUB_AUTO(51, "已取消（未支付超时自动取消）", "订单超时未支付,系统主动取消订单"),
    CANCELED_SUB_CUSTOMER(53, "已取消（未支付用户主动取消）", "订单未支付,用户主动取消订单"),
    WAIT_DELIVER_SUB_WAIT_CHECK(21, "待审核", "用户付款成功,等待订单审核通过"),
    WAIT_DELIVER_SUB_AUTO_PASS(22, "订单待推送", "系统自动审核通过,待推送订单至供应商"),
    CANCELED_SUB_CMS(52, "已取消（未推送供应商前取消）", "订单已支付,未推送至供应商前取消订单"),
    WAIT_DELIVER_SUB_PUSHING_THIRD(24, "订单推送中", "订单正在推送至三方供应商系统"),
    WAIT_DELIVER_SUB_PUSH_FAILED(26, "订单推送失败", ""),
    WAIT_SUPPLIER_CONFIRM(27, "待供应商确认订单", "订单推送成功,待供应商确认订单"),
    SUPPLIER_CANCEL(28, "供应商取消订单", ""),
    WAIT_DELIVER_SUB_PUSH_SUCCEED(2, "待发货", "供应商已确认订单,等待发货"),
    WAIT_RECEIVING_SUB_HAS_LOGISTICS(3, "已发货", "订单已发货,等待用户签收"),
    FINISHED_SUB_FINISHED(4, "已完成", "用户已签收,交易结束"),
    CANCELED_SUB_REFUND_ALL_AMOUNT(54, "已取消（已推送供应商后取消）", "订单已推送至供应商后发生退货,取消订单"),
    ;

    private Integer code;

    private String name;

    private String remark;

    /**
     * cms 页面展示的订单状态和 order 项目中实际订单状态的对应关系
     */
    private static final Map<CmsPageOrderStatusEnum, List<OrderStatusEnum>> ORDER_STATUS_ENUM_MULTIMAP = Maps.newHashMapWithExpectedSize(16);
    private static final Map<CmsPageOrderStatusEnum, List<B2cOrderStatusEnum>> B2C_ORDER_STATUS_ENUM_MULTIMAP = Maps.newHashMapWithExpectedSize(16);

    static {
        ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_PAYMENT, Lists.newArrayList(OrderStatusEnum.WAIT_PAYMENT_SUB_WAIT_PAYMENT, OrderStatusEnum.WAIT_PAYMENT_SUB_PAYMENT_FAIL, OrderStatusEnum.WAIT_PAYMENT));
        ORDER_STATUS_ENUM_MULTIMAP.put(CANCELED_SUB_AUTO, Lists.newArrayList(OrderStatusEnum.CANCELED_SUB_AUTO));
        ORDER_STATUS_ENUM_MULTIMAP.put(CANCELED_SUB_CUSTOMER, Lists.newArrayList(OrderStatusEnum.CANCELED_SUB_CUSTOMER));
        ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_DELIVER_SUB_WAIT_CHECK, Lists.newArrayList(OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK));
        ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_DELIVER_SUB_AUTO_PASS, Lists.newArrayList(OrderStatusEnum.WAIT_DELIVER_SUB_AUTO_PASS, OrderStatusEnum.WAIT_DELIVER_SUB_CMS_PASS));
        ORDER_STATUS_ENUM_MULTIMAP.put(CANCELED_SUB_CMS, Lists.newArrayList(OrderStatusEnum.CANCELED_SUB_CMS));
        ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_DELIVER_SUB_PUSHING_THIRD, Lists.newArrayList(OrderStatusEnum.WAIT_DELIVER_SUB_PUSHING_THIRD));
        ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_DELIVER_SUB_PUSH_FAILED, Lists.newArrayList(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED));
        ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_SUPPLIER_CONFIRM, Lists.newArrayList(OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED));
        ORDER_STATUS_ENUM_MULTIMAP.put(SUPPLIER_CANCEL, Lists.newArrayList(OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_FAILED));
        ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_DELIVER_SUB_PUSH_SUCCEED, Lists.newArrayList(OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED, OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED));
        ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_RECEIVING_SUB_HAS_LOGISTICS, Lists.newArrayList(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS, OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_NOT_LOGISTICS));
        ORDER_STATUS_ENUM_MULTIMAP.put(FINISHED_SUB_FINISHED, Lists.newArrayList(OrderStatusEnum.FINISHED_SUB_FINISHED));
        ORDER_STATUS_ENUM_MULTIMAP.put(CANCELED_SUB_REFUND_ALL_AMOUNT, Lists.newArrayList(OrderStatusEnum.CANCELED_SUB_REFUND_ALL_AMOUNT, OrderStatusEnum.CANCELED_SUB_REFUND_THIRD_SYSTEM));
    }

    static {
        B2C_ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_PAYMENT, Lists.newArrayList(B2cOrderStatusEnum.PENDING));
        B2C_ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_DELIVER_SUB_WAIT_CHECK, Lists.newArrayList(B2cOrderStatusEnum.WAIT_AUDIT));
        B2C_ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_DELIVER_SUB_PUSHING_THIRD, Lists.newArrayList(B2cOrderStatusEnum.AUDIT_COMPLETE));
        B2C_ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_SUPPLIER_CONFIRM, Lists.newArrayList(B2cOrderStatusEnum.ASSIGNED_COMPLETE));
        B2C_ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_DELIVER_SUB_PUSH_SUCCEED, Lists.newArrayList(B2cOrderStatusEnum.WAREHOUSE_CONFIRM));
        B2C_ORDER_STATUS_ENUM_MULTIMAP.put(WAIT_RECEIVING_SUB_HAS_LOGISTICS, Lists.newArrayList(B2cOrderStatusEnum.SHIPPING));
        B2C_ORDER_STATUS_ENUM_MULTIMAP.put(FINISHED_SUB_FINISHED, Lists.newArrayList(B2cOrderStatusEnum.RECEIVED));
    }

    /**
     * 根据 code 获取枚举
     *
     * @author liuqiuyi
     * @date 2022/8/9 16:28
     */
    public static CmsPageOrderStatusEnum getEnumByCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (CmsPageOrderStatusEnum cmsPageOrderStatusEnum : CmsPageOrderStatusEnum.values()) {
            if (Objects.equals(cmsPageOrderStatusEnum.getCode(), code)) {
                return cmsPageOrderStatusEnum;
            }
        }
        return null;
    }

    /**
     * 根据 cms 订单的枚举 code ,获取 order 系统中的枚举 code 集合
     *
     * @author liuqiuyi
     * @date 2022/8/9 15:22
     */
    public static List<Integer> getOrderStatusCodesByCmsEnumCode(Integer code) {
        CmsPageOrderStatusEnum cmsPageOrderStatusEnum = getEnumByCode(code);
        if (Objects.isNull(cmsPageOrderStatusEnum)) {
            return null;
        }
        return ORDER_STATUS_ENUM_MULTIMAP.getOrDefault(cmsPageOrderStatusEnum, Lists.newArrayList()).stream().map(OrderStatusEnum::getCode).collect(Collectors.toList());
    }

    /**
     * 根据 cms 订单的枚举 code ,获取 b2c 系统中的枚举 code 集合
     *
     * @author liuqiuyi
     * @date 2022/8/9 15:22
     */
    public static List<Integer> getB2cStatusCodesByCmsEnumCode(Integer code) {
        CmsPageOrderStatusEnum cmsPageOrderStatusEnum = getEnumByCode(code);
        if (Objects.isNull(cmsPageOrderStatusEnum)) {
            return null;
        }
        return B2C_ORDER_STATUS_ENUM_MULTIMAP.getOrDefault(cmsPageOrderStatusEnum, Lists.newArrayList()).stream().map(B2cOrderStatusEnum::getStatus).collect(Collectors.toList());
    }

    /**
     * 根据 order 服务的订单code,获取 cms 页面展示的订单状态枚举类
     *
     * @author liuqiuyi
     * @date 2022/8/9 16:25
     */
    public static Map<Integer, CmsPageOrderStatusEnum> getCmsPageOrderStatusEnumByOrderEnumCode(Set<Integer> codes) {
        if (CollectionUtils.isEmpty(codes)) {
            return Maps.newHashMap();
        }
        Map<Integer, CmsPageOrderStatusEnum> orderCodeCmsPageEnumMap = Maps.newHashMapWithExpectedSize(codes.size());
        // 循环取值
        for (Map.Entry<CmsPageOrderStatusEnum, List<OrderStatusEnum>> cmsPageOrderStatusEnumListEntry : ORDER_STATUS_ENUM_MULTIMAP.entrySet()) {
            CmsPageOrderStatusEnum cmsPageOrderStatusEnum = cmsPageOrderStatusEnumListEntry.getKey();
            List<OrderStatusEnum> orderStatusEnums = cmsPageOrderStatusEnumListEntry.getValue();
            orderStatusEnums.forEach(orderStatusEnum -> {
                if (codes.contains(orderStatusEnum.getCode())) {
                    orderCodeCmsPageEnumMap.put(orderStatusEnum.getCode(), cmsPageOrderStatusEnum);
                }
            });
        }
        return orderCodeCmsPageEnumMap;
    }

    /**
     * 根据 order 服务的订单code,获取 cms 页面展示的订单状态枚举类
     *
     * @author liuqiuyi
     * @date 2022/8/9 16:25
     */
    public static CmsPageOrderStatusEnum getCmsPageOrderStatusEnumByOrderEnumCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        Map<Integer, CmsPageOrderStatusEnum> cmsPageOrderStatusEnumByOrderEnumCode = getCmsPageOrderStatusEnumByOrderEnumCode(Sets.newHashSet(code));
        return cmsPageOrderStatusEnumByOrderEnumCode.get(code);
    }

    /**
     * 根据 b2c 服务的订单code,获取 cms 页面展示的订单状态枚举类
     *
     * @author liuqiuyi
     * @date 2022/8/9 16:25
     */
    public static Map<Integer, CmsPageOrderStatusEnum> getCmsPageOrderStatusEnumByB2cOrderEnumCode(Set<Integer> codes) {
        if (CollectionUtils.isEmpty(codes)) {
            return Maps.newHashMap();
        }
        Map<Integer, CmsPageOrderStatusEnum> orderCodeCmsPageEnumMap = Maps.newHashMapWithExpectedSize(codes.size());
        // 循环取值
        for (Map.Entry<CmsPageOrderStatusEnum, List<B2cOrderStatusEnum>> cmsPageOrderStatusEnumListEntry : B2C_ORDER_STATUS_ENUM_MULTIMAP.entrySet()) {
            CmsPageOrderStatusEnum cmsPageOrderStatusEnum = cmsPageOrderStatusEnumListEntry.getKey();
            List<B2cOrderStatusEnum> orderStatusEnums = cmsPageOrderStatusEnumListEntry.getValue();
            orderStatusEnums.forEach(orderStatusEnum -> {
                if (codes.contains(orderStatusEnum.getStatus())) {
                    orderCodeCmsPageEnumMap.put(orderStatusEnum.getStatus(), cmsPageOrderStatusEnum);
                }
            });
        }
        return orderCodeCmsPageEnumMap;
    }

    /**
     * 根据 b2c 服务的订单code,获取 cms 页面展示的订单状态枚举类
     *
     * @author liuqiuyi
     * @date 2022/8/9 16:25
     */
    public static CmsPageOrderStatusEnum getCmsPageOrderStatusEnumByB2cOrderEnumCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        Map<Integer, CmsPageOrderStatusEnum> cmsPageOrderStatusEnumByB2cOrderEnumCode = getCmsPageOrderStatusEnumByB2cOrderEnumCode(Sets.newHashSet(code));
        return cmsPageOrderStatusEnumByB2cOrderEnumCode.get(code);
    }

    /**
     * 获取订单备注信息
     * <p>
     * 如果枚举中定义的固定备注为空,则取传入的自定义备注
     * </>
     *
     * @author liuqiuyi
     * @date 2022/9/8 17:32
     */
    public String getOrderRemark(String customName) {
        if (StringUtils.isNotBlank(customName)) {
            return customName;
        }
        return this.getRemark();
    }
}
