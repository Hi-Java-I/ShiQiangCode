package com.drstrong.health.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.order.dao.mybatis.OrderReceiverMapper;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.OrderReceiverDO;
import com.drstrong.health.order.model.response.UpdateOrderAddressResp;
import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.drstrong.health.order.remote.outer.plus.DeliveryRemotePlusService;
import com.drstrong.health.order.service.IOrderOperateHistoryService;
import com.drstrong.health.order.service.IOrderReceiverService;
import com.drstrong.health.order.service.IOrderService;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单扩展表：收货人信息存储 服务实现类
 */
@Service
@Slf4j
public class OrderReceiverServiceImpl extends CustomServiceImpl<OrderReceiverMapper, OrderReceiverDO> implements IOrderReceiverService {

    @Resource
    private IOrderService orderService;

    @Resource
    private DeliveryRemotePlusService deliveryRemotePlusService;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Override
    public OrderReceiverDO findReceiverByOrderSn(String parentOrderSn) {
        OrderReceiverDO result = new OrderReceiverDO();
        if (StringUtils.isBlank(parentOrderSn)) {
            return result;
        }
        QueryWrapper<OrderReceiverDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderReceiverDO::getOrderSn, parentOrderSn).eq(OrderReceiverDO::getDelFlag, false);
        return this.getOne(qw);
    }

    @Override
    public List<OrderReceiverDO> findReceiverByOrderSns(Set<String> orderSns) {
        if (CollectionUtils.isEmpty(orderSns)) {
            return Lists.newArrayList();
        }
        QueryWrapper<OrderReceiverDO> qw = new QueryWrapper<>();
        qw.lambda().in(OrderReceiverDO::getOrderSn, orderSns).eq(OrderReceiverDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    @Override
    public OrderAddressVO getOrderAddressVOByDO(String parentOrderSn) {
        OrderAddressVO orderAddressVO = new OrderAddressVO();
        if (StringUtils.isBlank(parentOrderSn)) {
            log.info("OrderReceiverServiceImpl getOrderAddressVOByDO orderSn isBlank");
            return orderAddressVO;
        }
        OrderReceiverDO orderReceiverDO = this.findReceiverByOrderSn(parentOrderSn);
        if (null == orderReceiverDO) {
            log.info("OrderReceiverServiceImpl getOrderAddressVOByDO orderReceiverDO is null");
            return orderAddressVO;
        }
        BeanUtils.copyProperties(orderReceiverDO, orderAddressVO);
        orderAddressVO.setFullAddressByVO(orderAddressVO);
        return orderAddressVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByOrderSnAndSyncToMongo(OrderAddressVO orderAddressVO) {
        // 调用商城的订单修改接口
        return updateMallOrderAddress(orderAddressVO);
    }

    /**
     * 更新商城订单的地址信息
     */
    private Boolean updateMallOrderAddress(OrderAddressVO orderAddressVO) {
        String orderSn = orderAddressVO.getOrderSn();
        //判断订单状态,如果不是待审核状态,不让修改订单地址
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (Objects.isNull(orderDO) || !Objects.equals(orderDO.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode())) {
            throw new BusinessException("当前订单状态不支持修改地址!");
        }
        OrderReceiverDO beforeOrderReceiverDO = this.findReceiverByOrderSn(orderDO.getParentOrderSn());
        //判断修改后的地址,店铺是否支持配送
        checkSupplierIsSupport(orderDO.getParentOrderSn(), orderDO.getStoreId(), orderAddressVO.getCityId(), Boolean.FALSE);
        // 3.修改地址,之前的逻辑
        boolean update = updateOrderAddressByParentOrderSn(orderAddressVO, orderDO.getParentOrderSn());
        //修改信息需要同步mongodb
        OrderReceiverDO orderReceiverDO = this.findReceiverByOrderSn(orderDO.getParentOrderSn());
        orderInfoMongoDAO.updateOrderReceiverMongoDO(cn.hutool.core.bean.BeanUtil.copyProperties(orderReceiverDO, OrderInfoMongoDO.OrderReceiverMongoDO.class));
        //操作日志
        String addressInfo = beforeOrderReceiverDO.getReceiverName() + beforeOrderReceiverDO.getPhone() + beforeOrderReceiverDO.getProvince() + beforeOrderReceiverDO.getCity() + beforeOrderReceiverDO.getCounty() + beforeOrderReceiverDO.getDetailAddress();
        orderOperateHistoryService.sendLog(orderAddressVO.getOperatorId(), orderDO.getOrderSubStatus(), orderDO.getOrderSn(), "行为:修改收货地址;备注:原收货地址为:" + addressInfo);
        return update;
    }

    /**
     * 校验父订单的所有子订单是否支持配送这个地区
     */
    private UpdateOrderAddressResp checkSupplierIsSupport(String parentOrderSn, Long storeId, Long cityId, Boolean patientEndFlag) {
        UpdateOrderAddressResp resp = new UpdateOrderAddressResp();
        resp.setResultFlag(Boolean.TRUE);
        // 1.先根据父订单号查询子订单信息
        List<OrderDO> orderDOList = orderService.findSubOrdersByParentOrderSn(parentOrderSn);
        if (CollectionUtils.isEmpty(orderDOList)) {
            throw new BusinessException("未找到子订单信息!");
        }
        List<Long> storeSupplierIds = deliveryRemotePlusService.getStoreSupplierIds(storeId, cityId);
        // 2.校验供应商是否能对该地区进行配送
        orderDOList.forEach(orderDO -> {
            if (!storeSupplierIds.contains(orderDO.getSupplierId())) {
                if (patientEndFlag) {
                    // 患者端文案
                    resp.setResultMsg("当前地址无法配送，请联系客服处理!");
                    resp.setResultFlag(Boolean.FALSE);
                } else {
                    // CMS文案
                    throw new BusinessException("当前供应商无法配送，请转派供应商或联系患者取消订单!");
                }
            }
        });
        return resp;
    }

    @Override
    public OrderReceiverDO findReceiverByOrderSnAndOrderType(String parentOrderSn, Integer orderType) {
        LambdaQueryWrapper<OrderReceiverDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderReceiverDO::getOrderSn, parentOrderSn)
                .eq(OrderReceiverDO::getOrderType, orderType)
                .eq(OrderReceiverDO::getDelFlag, false);
        return this.getOne(queryWrapper);
    }

    @Override
    public boolean updateOrderAddressByParentOrderSn(OrderAddressVO orderAddressVO, String parentOrderSn) {
        LambdaUpdateWrapper<OrderReceiverDO> updateWrapper = new LambdaUpdateWrapper<OrderReceiverDO>()
                .eq(OrderReceiverDO::getOrderSn, parentOrderSn)
                .eq(OrderReceiverDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .set(ObjectUtil.isNotEmpty(orderAddressVO.getShippingInfoId()), OrderReceiverDO::getShippingInfoId, orderAddressVO.getShippingInfoId())
                .set(OrderReceiverDO::getReceiverName, orderAddressVO.getReceiverName())
                .set(OrderReceiverDO::getPhone, orderAddressVO.getPhone())
                .set(OrderReceiverDO::getProvince, orderAddressVO.getProvince())
                .set(OrderReceiverDO::getCity, orderAddressVO.getCity())
                .set(OrderReceiverDO::getCounty, orderAddressVO.getCounty())
                .set(OrderReceiverDO::getCityId, orderAddressVO.getCityId())
                .set(OrderReceiverDO::getChangedBy, orderAddressVO.getOperatorId())
                .set(StringUtils.isNotBlank(orderAddressVO.getDetailAddress()), OrderReceiverDO::getDetailAddress, orderAddressVO.getDetailAddress());
        return update(updateWrapper);
    }

    /**
     * 患者实际修改收货地址并同步Mongo
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateOrderAddressResp updateByOrderSnAndSyncToMongoForPatient(String orderSn, OrderAddressVO orderAddressVO) {
        log.info("患者修改收货地址入参 orderSn:{}, orderAddressVO:{}", orderSn, orderAddressVO);
        checkUpdateAddressReq(orderAddressVO);
        // 父订单SN or 子订单SN
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (checkOrderStatusForUpdateAddress(orderDO)) {
            throw new BusinessException("当前订单状态不支持修改地址!");
        }
        Long storeId = orderDO.getStoreId();
        String parentOrderSn = orderDO.getParentOrderSn();
        // 需要打上操作日志的SN
        if (OrderConstant.PARENT_ORDER.equals(orderDO.getParentOrderSn())) {
            // 父订单
            parentOrderSn = orderDO.getOrderSn();
        }
        List<OrderDO> orderSnLogList = orderService.findSubOrdersByParentOrderSn(parentOrderSn);
        if (CollectionUtil.isNotEmpty(orderSnLogList)) {
            storeId = orderSnLogList.get(0).getStoreId();
        }
        // 收货地址父订单维度
        OrderReceiverDO beforeOrderReceiverDO = findReceiverByOrderSn(parentOrderSn);
        // 判断修改后的地址,店铺是否支持配送（父订单SN）
        UpdateOrderAddressResp resp = checkSupplierIsSupport(parentOrderSn, storeId, orderAddressVO.getCityId(), Boolean.TRUE);
        if (!resp.getResultFlag()) {
            return resp;
        }
        // 修改地址,之前的逻辑
        boolean update = updateOrderAddressByParentOrderSn(orderAddressVO, parentOrderSn);
        resp.setResultFlag(update);
        // 修改信息需要同步mongodb
        OrderReceiverDO orderReceiverDO = findReceiverByOrderSn(parentOrderSn);
        orderInfoMongoDAO.updateOrderReceiverMongoDO(BeanUtil.copyProperties(orderReceiverDO, OrderInfoMongoDO.OrderReceiverMongoDO.class));
        // 操作日志
        String addressInfo = beforeOrderReceiverDO.getProvince() + beforeOrderReceiverDO.getCity() + beforeOrderReceiverDO.getCounty() + beforeOrderReceiverDO.getDetailAddress();
        orderSnLogList.forEach(orderSnLog -> {
            orderOperateHistoryService.sendUserLog(orderAddressVO.getOperatorId(), orderSnLog.getOrderSubStatus(), orderSnLog.getOrderSn(), String.format("用户修改收货地址。原收货人姓名：%s；原收货手机号：%s；原收货地址：%s", beforeOrderReceiverDO.getReceiverName(), beforeOrderReceiverDO.getPhone(), addressInfo));
        });
        return resp;
    }

    /**
     * 入参基本校验
     */
    private void checkUpdateAddressReq(OrderAddressVO orderAddressVO) {
        if (ObjectUtil.isNull(orderAddressVO)) {
            throw new ParamValiateException("收货地址为空");
        }
        if (StrUtil.isEmpty(orderAddressVO.getReceiverName())) {
            throw new ParamValiateException("收货人姓名不能为空!");
        }
        if (StrUtil.isEmpty(orderAddressVO.getPhone())) {
            throw new ParamValiateException("手机号码不能为空!");
        }
        if (!PhoneUtil.isMobile(orderAddressVO.getPhone())) {
            throw new ParamValiateException("手机号码格式错误!");
        }
        if (StrUtil.isAllEmpty(orderAddressVO.getProvince(), orderAddressVO.getCity(), orderAddressVO.getCounty())) {
            throw new ParamValiateException("请选择对应的省市区!");
        }
        if (null == orderAddressVO.getCityId()) {
            throw new ParamValiateException("cityId不能为空!");
        }
        if (StrUtil.isEmpty(orderAddressVO.getOrderSn())) {
            throw new ParamValiateException("修改订单地址，订单编号不能为空!");
        }
    }

    /**
     * 不是待审核 && 不是待付款状态, 不让修改订单地址
     */
    private boolean checkOrderStatusForUpdateAddress(OrderDO orderDO) {
        return ObjectUtil.isNull(orderDO) || (ObjectUtil.notEqual(OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode(), orderDO.getOrderSubStatus())
                && ObjectUtil.notEqual(OrderStatusEnum.WAIT_PAYMENT.getCode(), orderDO.getOrderStatus()));
    }

    @Override
    public Map<Long, Long> getLastShippingIdByUcPatientIdList(List<Long> ucPatientIdList) {
        log.info("根据ucPatientId查询最近一次收货地址ID入参, phoneList:{}", ucPatientIdList);
        if (CollectionUtil.isEmpty(ucPatientIdList)) {
            return Maps.newHashMap();
        }
        // 使用 Guava 的 BiMap 替代普通 Map
        Map<Long, String> lastOrderByUserIdList = orderService.findLastOrderByUserIdList(ucPatientIdList);
        BiMap<Long, String> biMap = HashBiMap.create();
        // 确保订单 SN 唯一，否则会抛出异常
        biMap.putAll(lastOrderByUserIdList);
        if (biMap.isEmpty()) {
            return Maps.newHashMap();
        }
        // 通过 inverse() 方法直接获取反向映射（订单 SN -> 用户 ID）
        BiMap<String, Long> orderSnToUserIdMap = biMap.inverse();

        // 查询这些父订单的收货地址
        List<OrderReceiverDO> receivers = list(new LambdaQueryWrapper<OrderReceiverDO>()
                .in(OrderReceiverDO::getOrderSn, lastOrderByUserIdList.values())
                .eq(OrderReceiverDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .orderByDesc(OrderReceiverDO::getChangedAt));

        // 分组处理：每个订单SN取最新的收货地址，再关联用户ID
        return receivers.stream()
                // 过滤掉无法关联用户的记录
                .filter(receiver -> orderSnToUserIdMap.containsKey(receiver.getOrderSn()))
                // 按订单SN分组，取每组第一个（即changed_at最大的）
                .collect(Collectors.groupingBy(
                        OrderReceiverDO::getOrderSn,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                // 由于已排序，直接取第一个
                                list -> list.get(0)
                        )
                ))
                .entrySet().stream()
                // 转换为用户ID->收货地址ID的映射
                .collect(Collectors.toMap(
                        entry -> orderSnToUserIdMap.get(entry.getKey()),
                        entry -> entry.getValue().getShippingInfoId()
                ));
    }
}
