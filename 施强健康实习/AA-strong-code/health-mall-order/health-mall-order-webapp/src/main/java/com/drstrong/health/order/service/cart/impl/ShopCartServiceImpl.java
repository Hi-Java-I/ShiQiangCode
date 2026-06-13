package com.drstrong.health.order.service.cart.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.vo.prescription.TreatmentPlanInfoVO;
import com.drstrong.health.order.constants.constant.PrescriptionOperateConstant;
import com.drstrong.health.order.constants.enums.CartProductTypeEnum;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.dao.mybatis.OrderShopCartMapper;
import com.drstrong.health.order.dao.mysql.OmsOrderShopCartItemDO;
import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.model.old.prescription.CartPrescriptionDTO;
import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.model.request.cart.CartQuestRequest;
import com.drstrong.health.order.model.vo.VirtualGoodsInfo;
import com.drstrong.health.order.remote.outer.plus.PrescriptionRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.ProductChinesePlusService;
import com.drstrong.health.order.service.IOmsOrderShopCartItemService;
import com.drstrong.health.order.service.cart.ShopCartService;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.product.model.response.result.BusinessException;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.b2c.VirtualGoodsDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

/**
 * 购物车 service 实现类
 *
 * @author liuqiuyi
 * @date 2021/12/21 20:46
 */
@Service
@Slf4j
public class ShopCartServiceImpl extends ServiceImpl<OrderShopCartMapper, OrderShopCartDO> implements ShopCartService {

    @Resource
    OrderShopCartMapper orderShopCartMapper;

    @Resource
    PrescriptionRemotePlusService prescriptionRemotePlusService;

    @Resource
    ProductChinesePlusService productChinesePlusService;

    @Resource
    private IOmsOrderShopCartItemService omsOrderShopCartItemService;

    /**
     * 查询用户购物车的公共方法
     *
     * @param cartQuestRequest 查询参数
     * @return 购物车信息
     * @author liuqiuyi
     * @date 2021/12/21 20:57
     */
    @Override
    public List<OrderShopCartDO> listByParam(CartQuestRequest cartQuestRequest) {
        return orderShopCartMapper.selectList(buildQueryParam(cartQuestRequest));
    }

    private LambdaQueryWrapper<OrderShopCartDO> buildQueryParam(CartQuestRequest cartQuestRequest) {
        LambdaQueryWrapper<OrderShopCartDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderShopCartDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        if (Objects.nonNull(cartQuestRequest.getShopCartId())) {
            queryWrapper.eq(OrderShopCartDO::getId, cartQuestRequest.getShopCartId());
        }
        if (CollectionUtils.isNotEmpty(cartQuestRequest.getShopCartIdList())) {
            queryWrapper.in(OrderShopCartDO::getId, cartQuestRequest.getShopCartIdList());
        }
        if (Objects.nonNull(cartQuestRequest.getUserId())) {
            queryWrapper.eq(OrderShopCartDO::getUserId, cartQuestRequest.getUserId());
        }
        if (Objects.nonNull(cartQuestRequest.getBusinessId())) {
            queryWrapper.eq(OrderShopCartDO::getBusinessId, cartQuestRequest.getBusinessId());
        }
        if (CollectionUtils.isNotEmpty(cartQuestRequest.getBusinessIdList())) {
            queryWrapper.in(OrderShopCartDO::getBusinessId, cartQuestRequest.getBusinessIdList());
        }
        if (Objects.nonNull(cartQuestRequest.getCartProductTypeEnum())) {
            queryWrapper.eq(OrderShopCartDO::getBusinessType, cartQuestRequest.getCartProductTypeEnum().getCode());
        }
        if (CollUtil.isNotEmpty(cartQuestRequest.getCartProductTypeEnumList())) {
            queryWrapper.in(OrderShopCartDO::getBusinessType, cartQuestRequest.getCartProductTypeEnumList().stream().map(CartProductTypeEnum::getCode).collect(Collectors.toList()));
        }
        //处方药过滤过期时间
        if (CollUtil.isNotEmpty(cartQuestRequest.getCartProductTypeEnumList()) && cartQuestRequest.getCartProductTypeEnumList().contains(CartProductTypeEnum.CHINESE_MEDICINE) || cartQuestRequest.getCartProductTypeEnumList().contains(CartProductTypeEnum.AGREEMENT_PRESCRIPTION)) {
            queryWrapper.ge(OrderShopCartDO::getExpireAt, new Date());
        }
        return queryWrapper;
    }

    @Override
    public void updateDelFlagByOperaType(Set<Long> prescriptionIds, Integer operaType) {
        if (CollectionUtils.isEmpty(prescriptionIds) || Objects.isNull(operaType)) {
            log.error("invoke ShopCartServiceImpl.updateDelFlagByOperaType() param is null,param:{},{}", prescriptionIds, operaType);
            return;
        }
        DelFlagEnum delFlagEnum = null;
        if (Objects.equals(PrescriptionOperateConstant.TO_PAY, operaType)) {
            delFlagEnum = DelFlagEnum.IS_DELETED;
        } else {
            delFlagEnum = DelFlagEnum.UN_DELETED;
        }
        int updateCount = orderShopCartMapper.updateDelFlagByPrescription(prescriptionIds, delFlagEnum.getCode());
        if (updateCount <= 0) {
            log.error("invoke ShopCartServiceImpl.updateDelFlagByOperaType() an error occurred,param:{},{}", prescriptionIds, operaType);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addChineseMedicationCart(AddChineseMedicationCartRequest request) {
        // 1.参数校验
        if (Objects.isNull(request) ||
                Objects.isNull(request.getRecommendType()) ||
                Objects.isNull(request.getUcPatientId()) ||
                Objects.isNull(request.getAgencyId()) ||
                Objects.isNull(request.getExpireAt()) ||
                Objects.isNull(request.getPrescriptionId())) {
            log.error("处方添加购物车参数异常！param：{}", JSONUtil.toJsonStr(request));
            throw new BusinessException("处方添加购物车参数异常");
        }
        // 2.判断是否重复插入
        CartQuestRequest cartQuestRequest = new CartQuestRequest();
        cartQuestRequest.setBusinessId(request.getPrescriptionId());
        cartQuestRequest.setCartProductTypeEnum(CartProductTypeEnum.getEnumByCode(request.getRecommendType()));
        List<OrderShopCartDO> orderShopCartDOS = this.listByParam(cartQuestRequest);
        if (CollectionUtils.isNotEmpty(orderShopCartDOS)) {
            log.error("购物车重复插入！，参数为：{}", JSONUtil.toJsonStr(request));
            return;
        }
        // 3.获取店铺ID
        List<AgencyStoreVO> agencyStoreVOList = productChinesePlusService.listStoreByAgencyIds(Sets.newHashSet(request.getAgencyId().longValue()));
        if (CollectionUtils.isEmpty(agencyStoreVOList)) {
            log.error("互联网医院id转换店铺id失败 request：{}", JSONUtil.toJsonStr(request));
            throw new BusinessException("互联网医院id转换店铺id失败");
        }
        // 4.保存数据
        log.info("处方添加购物车：request：{}", JSONUtil.toJsonStr(request));
        OrderShopCartDO orderShopCartDO = new OrderShopCartDO();
        orderShopCartDO.setBusinessId(request.getPrescriptionId());
        orderShopCartDO.setBusinessType(request.getRecommendType());
        orderShopCartDO.setUserId(request.getUcPatientId());
        orderShopCartDO.setExpireAt(request.getExpireAt());
        orderShopCartDO.setCreatedBy(request.getUcPatientId().toString());
        orderShopCartDO.setChangedBy(request.getUcPatientId().toString());
        orderShopCartDO.setCreatedAt(LocalDateTime.now());
        orderShopCartDO.setChangedAt(LocalDateTime.now());
        orderShopCartDO.setStoreId(agencyStoreVOList.get(0).getStoreId());
        save(orderShopCartDO);
        // 处理虚拟商品
        dealVirtualGoods(request, orderShopCartDO);
    }

    private void dealVirtualGoods(AddChineseMedicationCartRequest request, OrderShopCartDO orderShopCartDO) {
        if (null != request.getVirtualGoods() && Objects.nonNull(request.getVirtualGoods().getQuantity()) && request.getVirtualGoods().getQuantity() > 0) {
            VirtualGoodsDTO virtualGoods = request.getVirtualGoods();
            OmsOrderShopCartItemDO orderShopCartItemDO = new OmsOrderShopCartItemDO();
            orderShopCartItemDO.setUserId(request.getUcPatientId());
            orderShopCartItemDO.setCartId(orderShopCartDO.getId());
            orderShopCartItemDO.setByCount(virtualGoods.getQuantity());
            orderShopCartItemDO.setProductType(ProductTypeEnum.VIRTUAL_GOODS.getCode());
            orderShopCartItemDO.setSkuCode(virtualGoods.getSkuCode());
            omsOrderShopCartItemService.save(orderShopCartItemDO);
        }
    }

    /**
     * 根据购物车ID获取处方/信息校验
     *
     * @param cartItemIdList oms_order_shop_cart.id
     * @return
     */
    @Override
    public CartPrescriptionDTO getPrescriptionInfoByCartIds(Set<Long> cartItemIdList) {
        if (CollectionUtils.isEmpty(cartItemIdList)) {
            throw new BusinessException("当前购物车ID为空!");
        }
        List<OrderShopCartDO> orderShopCartDOList = this.listByIds(cartItemIdList);
        if (CollectionUtils.isEmpty(orderShopCartDOList)) {
            throw new BusinessException("当前购物车商品已下单,请勿重复购买!");
        }
        Map<Long, Long> businessIdAndCartIdMap = orderShopCartDOList.stream().collect(toMap(OrderShopCartDO::getBusinessId, OrderShopCartDO::getId));
        Set<Long> storeIds = orderShopCartDOList.stream().map(OrderShopCartDO::getStoreId).collect(Collectors.toSet());
        if (storeIds.size() > 1) {
            throw new BusinessException("不同店铺不可一起下单!");
        }
        //获取处方信息
        List<TreatmentPlanInfoVO> treatmentPlanInfoVOList = prescriptionRemotePlusService.getPrescriptionDeatil(orderShopCartDOList);
        if (CollectionUtils.isEmpty(treatmentPlanInfoVOList)) {
            throw new BusinessException("购物车处方信息为空!");
        }
        List<TreatmentPlanInfoVO.PrescriptionDetailVO> prescriptionDetailVOList = treatmentPlanInfoVOList.stream().flatMap(s -> s.getPrescriptionDetailList().stream()).collect(Collectors.toList());
        Map<Integer, List<TreatmentPlanInfoVO.PrescriptionDetailVO>> recomTypeAndMallPrescriptionDTOsMap = prescriptionDetailVOList.stream().collect(groupingBy(TreatmentPlanInfoVO.PrescriptionDetailVO::getPrescriptionType));
        Map<Integer, Set<Long>> prescriptionInfo = Maps.newHashMap();
        recomTypeAndMallPrescriptionDTOsMap.forEach((recomType, mallPrescriptionDTOs) -> prescriptionInfo.put(recomType, mallPrescriptionDTOs.stream().map(TreatmentPlanInfoVO.PrescriptionDetailVO::getPrescriptionId).collect(Collectors.toSet())));
        //虚拟商品(问诊费用)
        List<VirtualGoodsInfo> virtualGoodsInfoList = Lists.newArrayList();
        List<OmsOrderShopCartItemDO> omsOrderShopCartItemDOList = omsOrderShopCartItemService.queryByCartIdsAndProductType(cartItemIdList, CartProductTypeEnum.VIRTUAL_PRODUCT.getCode());
        if (CollectionUtil.isNotEmpty(omsOrderShopCartItemDOList)) {
            Map<Long, OrderShopCartDO> cartItemIdAndOrderShopCartDOMap = orderShopCartDOList.stream().collect(toMap(OrderShopCartDO::getId, Function.identity()));
            for (OmsOrderShopCartItemDO omsOrderShopCartItemDO : omsOrderShopCartItemDOList) {
                VirtualGoodsInfo virtualGoodsInfo = VirtualGoodsInfo.builder()
                        .skuCode(omsOrderShopCartItemDO.getSkuCode())
                        .quantity(omsOrderShopCartItemDO.getByCount())
                        .productType(omsOrderShopCartItemDO.getProductType())
                        .recommendId(cartItemIdAndOrderShopCartDOMap.get(omsOrderShopCartItemDO.getCartId()).getBusinessId())
                        .build();
                virtualGoodsInfoList.add(virtualGoodsInfo);
            }
        }
        return CartPrescriptionDTO.builder()
                .agencyId(treatmentPlanInfoVOList.iterator().next().getAgencyId())
                .storeId(storeIds.iterator().next())
                .treatmentPlanInfoVOList(treatmentPlanInfoVOList)
                .prescriptionInfo(prescriptionInfo)
                .businessIdAndCartIdMap(businessIdAndCartIdMap)
                .virtualGoodsInfoList(virtualGoodsInfoList)
                .build();
    }

    /**
     * 查询用户可以购买的购物车信息
     * <p/>如果是中西药处方,会过滤掉已过期的处方
     *
     * @param userId
     * @param cartIds
     * @author liuqiuyi
     * @date 2023/9/19 16:47
     */
    @Override
    public List<OrderShopCartDO> queryUserCanByItem(Long userId, Set<Long> cartIds) {
        if (Objects.isNull(userId) || CollectionUtil.isEmpty(cartIds)) {
            log.info("查询用户购物车参数为空");
            return Lists.newArrayList();
        }
        // 根据用户ID和购物车ID列表查询未删除的订单购物车信息
/*        List<OrderShopCartDO> orderShopCartDOList = lambdaQuery().eq(OrderShopCartDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(OrderShopCartDO::getUserId, userId)
                .in(CollectionUtil.isNotEmpty(cartIds), OrderShopCartDO::getId, cartIds)
                .ge(OrderShopCartDO::getExpireAt, new Date())
                .list();*/
        // 如果查询结果为空，则返回空列表，否则返回查询结果
        return this.baseMapper.queryUserCanByItem(userId, cartIds);
        //return CollectionUtil.isEmpty(orderShopCartDOList) ? Lists.newArrayList() : orderShopCartDOList;
    }

    @Override
    public List<OrderShopCartDO> queryUserCanByItemV2(Long userId, Set<Long> cartIds) {
        if (Objects.isNull(userId)) {
            log.info("查询用户购物车参数为空");
            return Lists.newArrayList();
        }
        // 根据用户ID和购物车ID列表查询未删除的订单购物车信息
        List<OrderShopCartDO> orderShopCartDOList = lambdaQuery().eq(OrderShopCartDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(OrderShopCartDO::getUserId, userId)
                .in(CollectionUtil.isNotEmpty(cartIds), OrderShopCartDO::getId, cartIds)
                .ge(OrderShopCartDO::getExpireAt, new Date())
                .list();
        // 如果查询结果为空，则返回空列表，否则返回查询结果
        return CollectionUtil.isEmpty(orderShopCartDOList) ? Lists.newArrayList() : orderShopCartDOList;
    }

    /**
     * 批量插入
     *
     * @param orderShopCartDOList
     * @author liuqiuyi
     * @date 2023/10/24 15:22
     */
    @Override
    public void batchInsert(List<OrderShopCartDO> orderShopCartDOList) {
        if (CollectionUtil.isEmpty(orderShopCartDOList)) {
            log.warn("批量保存患者购物车参数为空");
            return;
        }
        int i = baseMapper.batchInsert(orderShopCartDOList);
        if (i <= 0) {
            throw new com.drstrong.health.common.exception.BusinessException("批量插入购物车失败");
        }
    }
}
