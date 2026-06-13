package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OmsOrderItemMapper;
import com.drstrong.health.datasync.model.mall.order.entity.LogisticsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderInvoiceDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderItemDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderItemPrescriptionDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderReceiverDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderItemDO;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderInvoiceService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.IOrderItemPrescriptionService;
import com.drstrong.health.datasync.service.mall.order.IOrderItemService;
import com.drstrong.health.datasync.service.mall.order.IOrderReceiverService;
import com.drstrong.health.datasync.service.mall.order.LogisticsOrderService;
import com.drstrong.health.datasync.service.mall.order.OrderDataProcessService;
import com.drstrong.health.datasync.service.mall.postsale.PostSaleOrderService;
import com.drstrong.health.datasync.service.mall.postsale.PostsaleOrderItemService;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.response.result.BusinessException;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description OrderDataProcessServiceImpl
 * @since 2024/2/4
 */
@Service
@Slf4j
public class OrderDataProcessServiceImpl implements OrderDataProcessService {

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private IOmsOrderService omsOrderService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private LogisticsOrderService logisticsOrderService;

    @Resource
    private IOmsOrderInvoiceService omsOrderInvoiceService;

    @Resource
    private PostSaleOrderService postSaleOrderService;

    @Resource
    private PostsaleOrderItemService postsaleOrderItemService;

    @Resource
    private OmsOrderItemMapper omsOrderItemMapper;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Autowired
    @Qualifier("mongoMallOrderTemplate")
    protected MongoTemplate mongoTemplate;

    @Value("${chinese.backstage.category.id}")
    private Long chineseBackstageCategoryId;

    private static final Integer MAX_SYNC_SIZE = 1000;

    /**
     * 同步中药订单相关数据到mongo中
     *
     * @param orderSnList 订单编号
     */
    @Override
    public void syncOrderInfoMongoDO(List<String> orderSnList) {
        if (CollectionUtil.isEmpty(orderSnList) || orderSnList.size() > MAX_SYNC_SIZE) {
            throw new BusinessException("单次同步的订单号不能为空，且列表不得大于" + MAX_SYNC_SIZE);
        }
        for (String orderSn : orderSnList) {
            // 1.订单基础信息
            OmsOrderDO omsOrderDo = omsOrderService.getOmsOrderDoByOrderSn(orderSn);
            if (Objects.isNull(omsOrderDo)) {
                log.warn("未查询到订单信息，请检查，订单编号为：{}", orderSn);
                continue;
            }
            OrderInfoMongoDO.OrderMongoDO orderMongoDO = BeanUtil.copyProperties(omsOrderDo, OrderInfoMongoDO.OrderMongoDO.class);
            // 2.订单详情
            List<OmsOrderItemDO> orderItemDOList = orderItemService.getByOrderSn(orderSn);
            List<OrderInfoMongoDO.OrderItemMongoDO> orderItemMongoDOS = BeanUtil.copyToList(orderItemDOList, OrderInfoMongoDO.OrderItemMongoDO.class);
            List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.getByOrderSnList(Sets.newHashSet(orderSn));
            if (CollectionUtil.isNotEmpty(orderItemPrescriptionDOList)) {
                for (OrderInfoMongoDO.OrderItemMongoDO orderItemMongoDO : orderItemMongoDOS) {
                    OrderItemPrescriptionDO orderItemPrescriptionDO = orderItemPrescriptionDOList.iterator().next();
                    orderItemMongoDO.setBusinessId(orderItemPrescriptionDO.getBusinessId());
                    orderItemMongoDO.setBusinessSn(orderItemPrescriptionDO.getBusinessSn());
                    orderItemMongoDO.setBusinessType(orderItemPrescriptionDO.getBusinessType());
                }
            }

            // 3.订单收货信息
            OrderReceiverDO orderReceiverDO = orderReceiverService.queryByOrderSn(orderMongoDO.getParentOrderSn());
            OrderInfoMongoDO.OrderReceiverMongoDO orderReceiverMongoDO = Optional.ofNullable(orderReceiverDO)
                    .map(receiverDO -> BeanUtil.copyProperties(receiverDO, OrderInfoMongoDO.OrderReceiverMongoDO.class))
                    .orElse(new OrderInfoMongoDO.OrderReceiverMongoDO());
            // 4.订单物流信息
            LogisticsOrderDO logisticsOrderDO = logisticsOrderService.getByOrderSn(orderSn);
            OrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO = Optional.ofNullable(logisticsOrderDO).map(logisticsDO -> BeanUtil.copyProperties(logisticsDO, OrderInfoMongoDO.LogisticsOrderMongoDO.class))
                    .orElse(new OrderInfoMongoDO.LogisticsOrderMongoDO());
            // 5.订单发票信息
            List<OmsOrderInvoiceDO> omsOrderInvoiceDoList = omsOrderInvoiceService.getByOrderSn(orderSn);
            omsOrderInvoiceDoList.forEach(omsOrderInvoiceDO -> {
                if (StrUtil.equals("system", omsOrderInvoiceDO.getCreatedBy())) {
                    omsOrderInvoiceDO.setCreatedBy("0");
                }
                if (StrUtil.equals("system", omsOrderInvoiceDO.getChangedBy())) {
                    omsOrderInvoiceDO.setChangedBy("0");
                }
            });
            List<OrderInfoMongoDO.OrderInvoiceMongoDO> orderInvoiceMongoDOS = BeanUtil.copyToList(omsOrderInvoiceDoList, OrderInfoMongoDO.OrderInvoiceMongoDO.class);
            // 6.订单的售后信息
            List<PostsaleOrderDO> postSaleOrderDoList = postSaleOrderService.getByOrderSn(orderSn);
            List<OrderInfoMongoDO.PostsaleMongoDO> postSaleMongoDOList = BeanUtil.copyToList(postSaleOrderDoList, OrderInfoMongoDO.PostsaleMongoDO.class);
            // 6.订单售后详情
            Set<String> postSaleSnList = postSaleOrderDoList.stream().map(PostsaleOrderDO::getPostsaleSn).collect(Collectors.toSet());
            List<PostsaleOrderItemDO> postSaleOrderItemDOList = postsaleOrderItemService.getByPostsaleSnList(postSaleSnList);
            List<OrderInfoMongoDO.PostsaleItemMongoDO> postsaleItemMongoDOS = BeanUtil.copyToList(postSaleOrderItemDOList, OrderInfoMongoDO.PostsaleItemMongoDO.class);

            OrderInfoMongoDO orderInfoMongoDO = OrderInfoMongoDO.builder()
                    .orderBaseInfo(orderMongoDO)
                    .orderItemList(orderItemMongoDOS)
                    .orderReceiverInfoMongo(orderReceiverMongoDO)
                    .logisticsOrderMongoDO(logisticsOrderMongoDO)
                    .orderInvoiceMongoDOList(orderInvoiceMongoDOS)
                    .postsaleMongoDOList(postSaleMongoDOList)
                    .postsaleItemMongoDOList(postsaleItemMongoDOS)
                    .delFlag(Boolean.FALSE).build();
            orderInfoMongoDAO.saveOrUpdateOrderMongo(orderInfoMongoDO);
        }
        log.info("mongo数据更新或新增完成，订单编号为：{}", JSONUtil.toJsonStr(orderSnList));
    }

    @Override
    public void syncChineseOrderItemBusinessId(String orderSn) {
        OrderItemPrescriptionDO chineseOrderItemPrescription = orderItemPrescriptionService.getChineseOrderItemPrescription(orderSn);
        if (Objects.isNull(chineseOrderItemPrescription)) {
            log.info("根据中药订单编号未获取到订单关联的处方信息，不处理，订单编号为：{}", orderSn);
            return;
        }
        List<OmsOrderItemDO> orderItemDOList = orderItemService.getByOrderSn(orderSn);
        List<OmsOrderItemDO> needUpdateList = orderItemDOList.stream().filter(omsOrderItemDO -> Objects.isNull(omsOrderItemDO.getBusinessId()) || Objects.equals(0L, omsOrderItemDO.getBusinessId()))
                .map(omsOrderItemDO -> omsOrderItemDO.setBusinessId(chineseOrderItemPrescription.getBusinessId()))
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(needUpdateList)) {
            orderItemService.updateBatchById(needUpdateList);
        }
    }


    @Override
    public void fixOrderCategoryId(Long orderItemId) {
        LambdaQueryWrapper<OmsOrderItemDO> queryWrapper = new LambdaQueryWrapper<OmsOrderItemDO>()
                .eq(OmsOrderItemDO::getId, orderItemId)
                .eq(OmsOrderItemDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(OmsOrderItemDO::getProductCategoryId, 0)
                .eq(OmsOrderItemDO::getProductType, ProductTypeEnum.CHINESE.getCode());
        OmsOrderItemDO omsOrderItemDO = omsOrderItemMapper.selectOne(queryWrapper);
        if (Objects.isNull(omsOrderItemDO)) {
            return;
        }
        omsOrderItemDO.setProductCategoryId(chineseBackstageCategoryId);
        int update = omsOrderItemMapper.updateById(omsOrderItemDO);
        if (update != 1) {
            log.error("fixOrderCategoryId error,orderItemId:{}", orderItemId);
            return;
        }
        OrderItemPrescriptionDO orderItemPrescriptionDO = orderItemPrescriptionService.queryByOrderSnAndSkuCodeAndBusinessId(omsOrderItemDO.getOrderSn(), omsOrderItemDO.getSkuCode(), omsOrderItemDO.getBusinessId());
        //更新mongo
        orderInfoMongoDAO.saveOrUpdateOrderItemMongoDO(omsOrderItemDO, Objects.nonNull(orderItemPrescriptionDO) ? orderItemPrescriptionDO.getBusinessSn() : null, Objects.nonNull(orderItemPrescriptionDO) ? orderItemPrescriptionDO.getBusinessType() : null);
    }
}
