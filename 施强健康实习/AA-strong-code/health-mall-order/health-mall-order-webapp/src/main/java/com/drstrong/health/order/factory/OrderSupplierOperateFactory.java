package com.drstrong.health.order.factory;

import cn.hutool.core.text.StrFormatter;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.remote.outer.plus.SupplierRemotePlusService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.third.supplier.IOrderSupplierOperate;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 供应商订单操作工厂类
 *
 * @author liuqiuyi
 * @date 2022/8/19 17:33
 */
@Component
public class OrderSupplierOperateFactory {

    private static final Map<String, IOrderSupplierOperate> ENUM_OPERATE_MAP = Maps.newHashMap();

    @Resource
    private List<IOrderSupplierOperate> supplierOperateList;

    @Resource
    private IOrderService orderService;

    @Resource
    SupplierRemotePlusService supplierRemotePlusService;

    @PostConstruct
    public void postConstruct() {
        for (IOrderSupplierOperate orderSupplierOperate : supplierOperateList) {
            String code = Optional.ofNullable(orderSupplierOperate.getSupplierEnum())
                    .orElseThrow(() -> new BusinessException(StrFormatter.format("该处理类{}未声明供应商类型!!", orderSupplierOperate.getClass())))
                    .getCode();
            ENUM_OPERATE_MAP.put(code, orderSupplierOperate);
        }
    }

    /**
     * 根据供应商 id 获取操作类
     *
     * @param supplierCode 供应商 编码,
     * @author liuqiuyi
     * @date 2022/8/20 14:53
     */
    public IOrderSupplierOperate getOrderSupplierOperate(String supplierCode) {
        return Optional.ofNullable(ENUM_OPERATE_MAP.get(supplierCode)).orElseThrow(() -> new BusinessException(StrFormatter.format("未找到code为{}的供应商处理类!", supplierCode)));
    }

    /**
     * 获取供应商操作类,并且校验是否为启用状态
     *
     * @author liuqiuyi
     * @date 2024/3/6 14:02
     */
    public IOrderSupplierOperate getOrderSupplierOperateAndCheckStatus(String supplierCode) {
        IOrderSupplierOperate orderSupplierOperate = getOrderSupplierOperate(supplierCode);
        return supplierRemotePlusService.checkSupplierEnableStatus(null, supplierCode) ? orderSupplierOperate : null;
    }

    /**
     * 根据订单编号获取订单信息,并按照供应商分组
     *
     * @author liuqiuyi
     * @date 2022/9/2 19:40
     */
    public Map<Long, List<OrderDO>> getOrderByOrderSnToMap(List<String> orderSns) {
        if (CollectionUtils.isEmpty(orderSns)) {
            return Maps.newHashMap();
        }
        List<OrderDO> orderDoList = orderService.findByOrderSnList(orderSns);
        return orderDoList.stream().filter(orderDO -> Objects.nonNull(orderDO.getSupplierId())).collect(Collectors.groupingBy(OrderDO::getSupplierId));
    }
}