package com.drstrong.health.order.service.cart.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.dao.mybatis.OrderShopCartMapper;
import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.facade.IShopCartFacade;
import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.model.request.cart.CartInfoRequest;
import com.drstrong.health.order.model.request.cart.DeleteMedicationCartRequest;
import com.drstrong.health.order.model.response.cart.CartInfoResponse;
import com.drstrong.health.order.service.cart.ShopCartRemoteService;
import com.google.common.collect.Lists;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 购物车远程 service
 *
 * @author liuqiuyi
 * @date 2021/12/29 16:50
 */
@Service
@Slf4j
public class ShopCartRemoteServiceImpl implements ShopCartRemoteService {

    @Resource
    private IShopCartFacade shopCartFacade;

    @Resource
    private OrderShopCartMapper orderShopCartMapper;

    @Override
    public void addChineseMedicationCart(AddChineseMedicationCartRequest request) {
        shopCartFacade.addChineseMedicationCart(request);
    }

    @Override
    public void deleteCartItemByRecomId(Long recomId) {
        LambdaQueryWrapper<OrderShopCartDO> queryWrapper = new LambdaQueryWrapper<OrderShopCartDO>()
                .eq(OrderShopCartDO::getBusinessId, recomId)
                .eq(OrderShopCartDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        List<OrderShopCartDO> orderShopCartDOList = orderShopCartMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(orderShopCartDOList)) {
            // 不存在购物车，无需清理
            log.info("清除购物车已过期且已求药的处方,该处方不存在购物车,无需清理,recomId {}", recomId);
            return;
        }
        orderShopCartMapper.updateDelFlagByRecomId(recomId);
    }

    @Override
    public void batchDeleteCartItem(DeleteMedicationCartRequest request) {
        log.info("invoke batchDeleteCartItem request:{}", JSONObject.toJSONString(request));
        if (CollectionUtils.isEmpty(request.getBusinessIdList())) {
            // 不存在购物车，无需清理
            log.info("batchDeleteCartItem 无需清理,businessIds: {}", request.getBusinessIdList());
            return;
        }
        LambdaUpdateWrapper<OrderShopCartDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(OrderShopCartDO::getBusinessId, request.getBusinessIdList())
                .eq(Objects.nonNull(request.getUserId()), OrderShopCartDO::getUserId, request.getUserId())
                .eq(Objects.nonNull(request.getBusinessType()), OrderShopCartDO::getBusinessType, request.getBusinessType())
                .eq(OrderShopCartDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .set(OrderShopCartDO::getDelFlag, DelFlagEnum.IS_DELETED.getCode())
                .set(OrderShopCartDO::getChangedAt, LocalDateTime.now())
                .setSql("version = version + 1");
        orderShopCartMapper.update(null, updateWrapper);
    }

    @Override
    public List<CartInfoResponse> getCartInfo(CartInfoRequest cartInfoRequest) {
        log.info("invoke getCartInfo cartInfoRequest:{}", JSONObject.toJSONString(cartInfoRequest));
        Ensure.that(cartInfoRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(cartInfoRequest.getUserId()).isNotNull().orThrowBusinessException("用户id不能为空");
        if (CollectionUtils.isEmpty(cartInfoRequest.getBusinessInfoList())){
            return Lists.newArrayList();
        }
        List<OrderShopCartDO> orderShopCartDOList = orderShopCartMapper.getCartInfo(cartInfoRequest);
        if (CollectionUtils.isNotEmpty(orderShopCartDOList)){
            return BeanUtil.copyToList(orderShopCartDOList, CartInfoResponse.class);
        }
        return Lists.newArrayList();
    }
}
