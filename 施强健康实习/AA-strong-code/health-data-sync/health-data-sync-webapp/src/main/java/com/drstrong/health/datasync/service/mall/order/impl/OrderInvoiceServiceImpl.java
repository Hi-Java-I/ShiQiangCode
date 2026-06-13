package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.text.StrFormatter;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderInvoiceMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OmsOrderInvoiceMapper;
import com.drstrong.health.datasync.model.ehp.entity.OrderInvoiceDO;
import com.drstrong.health.datasync.model.ehp.entity.SkuInvoiceEntity;
import com.drstrong.health.datasync.model.mall.order.entity.*;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.ehp.SkuInvoiceService;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderInvoiceService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.IOrderInvoiceItemService;
import com.drstrong.health.datasync.service.mall.order.IOrderItemService;
import com.drstrong.health.datasync.service.mall.product.impl.StoreSkuInfoServiceImpl;
import com.drstrong.health.datasync.service.mall.product.operation.ProductMedicineOperationImpl;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2022/11/17 13:53
 */
@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class OrderInvoiceServiceImpl extends ServiceImpl<OmsOrderInvoiceMapper, OmsOrderInvoiceDO> implements IOmsOrderInvoiceService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private IOmsOrderInvoiceService omsOrderInvoiceService;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private OrderInvoiceMapper orderInvoiceMapper;

    @Resource
    private IOmsOrderService omsOrderService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IOrderInvoiceItemService orderInvoiceItemService;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    @Resource
    SkuInvoiceService skuInvoiceService;

    @Resource
    StoreSkuInfoServiceImpl storeSkuInfoService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_order_invoice");
    }

    /**
     * 新增/保存订单发票数据+发票明细数据
     *
     * @param omsOrderInvoiceDO
     * @param typeAndNuonuoOrderSn
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_ORDER_LOCK_ORDER_INVOICE, name = "#typeAndNuonuoOrderSn", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateOrderInvoiceDO(OmsOrderInvoiceDO omsOrderInvoiceDO, List<OrderInvoiceItemDO> orderInvoiceItemDOList, String nuonuoOrderSn, String typeAndNuonuoOrderSn) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            OmsOrderInvoiceDO invoiceDO = getByOrderSnAndInvoiceTypeAndNuonuoOrderSn(omsOrderInvoiceDO.getOrderSn(), nuonuoOrderSn, omsOrderInvoiceDO.getInvoiceType());
            if (ObjectUtil.isNull(invoiceDO)) {
                omsOrderInvoiceDO.setId(getIncrementValue());
                baseMapper.insert(omsOrderInvoiceDO);
            } else {
                omsOrderInvoiceDO.setId(invoiceDO.getId());
                baseMapper.updateById(omsOrderInvoiceDO);
            }
            if (CollectionUtil.isNotEmpty(orderInvoiceItemDOList)) {
                //保存发票明细
                orderInvoiceItemService.saveOrderInvoiceItemDO(orderInvoiceItemDOList);
            }
            //mongo记录
            orderInfoMongoDAO.saveOrUpdateOrderInvoiceMongoDO(omsOrderInvoiceDO);
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新oms_order_invoice数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(omsOrderInvoiceDO), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 同步订单发票数据+发票明细数据
     *
     * @param id
     */
    @Override
    public void syncOmsOrderInvoiceInfo(Long id) {
        //获取最新数据
        OrderInvoiceDO orderInvoiceDO = orderInvoiceMapper.selectById(id);
        if (ObjectUtil.isNull(orderInvoiceDO)) {
            log.error("保存oms_order_invoice数据失败,老数据库中未查到相关信息,id:{}", id);
            return;
        }
        OmsOrderDO omsOrderDO = omsOrderService.getOmsOrderDoByOrderSn(orderInvoiceDO.getOrderSn());
        if (ObjectUtil.isNull(omsOrderDO)) {
            log.error("根据订单编号未获取到最新的订单信息，老的订单编号为:{}", orderInvoiceDO.getOrderSn());
            return;
        }
        String nuonuoOrderSn = getNuonuoOrderSn(orderInvoiceDO.getOrderSn(), orderInvoiceDO.getType(), orderInvoiceDO.getCreatedAt());
        Pair<OmsOrderInvoiceDO, List<OrderInvoiceItemDO>> pair = buildDataInfo(orderInvoiceDO, omsOrderDO);
        omsOrderInvoiceService.saveOrUpdateOrderInvoiceDO(pair.getKey(), pair.getValue(), nuonuoOrderSn, orderInvoiceDO.getType() + StrUtil.COLON + nuonuoOrderSn);
    }

    /**
     * 构建数据
     *
     * @param orderInvoiceDO
     * @return
     */
    private Pair<OmsOrderInvoiceDO, List<OrderInvoiceItemDO>> buildDataInfo(OrderInvoiceDO orderInvoiceDO, OmsOrderDO omsOrderDO) {
        OmsOrderInvoiceDO omsOrderInvoiceDO = new OmsOrderInvoiceDO();
        List<OrderInvoiceItemDO> orderInvoiceItemDOList = Lists.newArrayList();
        omsOrderInvoiceDO.setOrderId(omsOrderDO.getId());
        omsOrderInvoiceDO.setOrderSn(omsOrderDO.getOrderSn());
        omsOrderInvoiceDO.setUserId(omsOrderDO.getUserId());
        omsOrderInvoiceDO.setUserName(orderInvoiceDO.getName());
        omsOrderInvoiceDO.setUserPhone(orderInvoiceDO.getPhone());
        omsOrderInvoiceDO.setInvoiceTaxNo(orderInvoiceDO.getInvoiceTaxNo());
        omsOrderInvoiceDO.setBuyerName(orderInvoiceDO.getBuyerName());
        omsOrderInvoiceDO.setBuyerTel(orderInvoiceDO.getBuyerTel());
        omsOrderInvoiceDO.setBuyerAddress(orderInvoiceDO.getBuyerAddress());
        omsOrderInvoiceDO.setBuyerAccount(orderInvoiceDO.getBuyerAccount());
        omsOrderInvoiceDO.setInvoiceType(orderInvoiceDO.getType());
        omsOrderInvoiceDO.setInvoiceStatus(orderInvoiceDO.getStatus());
        omsOrderInvoiceDO.setInvoiceTitle(orderInvoiceDO.getInvoiceTitle());
        omsOrderInvoiceDO.setInvoiceTitleType(orderInvoiceDO.getInvoiceTitleType());
        omsOrderInvoiceDO.setApplyResultMsg(orderInvoiceDO.getApplyResultMsg());
        omsOrderInvoiceDO.setResultMsg(orderInvoiceDO.getResultMsg());
        omsOrderInvoiceDO.setApplyUrl(orderInvoiceDO.getApplyUrl());
        omsOrderInvoiceDO.setResultUrl(orderInvoiceDO.getResultUrl());
        omsOrderInvoiceDO.setInvoiceCode(orderInvoiceDO.getInvoiceCode());
        omsOrderInvoiceDO.setInvoiceNum(orderInvoiceDO.getInvoiceNum());
        omsOrderInvoiceDO.setInvoiceSerialNum(orderInvoiceDO.getInvoiceSerialNum());
        omsOrderInvoiceDO.setInvoiceFileUrl(orderInvoiceDO.getInvoiceFileUrl());
        omsOrderInvoiceDO.setReceiveEmail(orderInvoiceDO.getReceiveEmail());
        omsOrderInvoiceDO.setAccountOpenBank(orderInvoiceDO.getAccountOpenBank());
        omsOrderInvoiceDO.setBusinessPhone(orderInvoiceDO.getBusinessPhone());
        omsOrderInvoiceDO.setBusinessAddress(orderInvoiceDO.getBusinessAddress());
        omsOrderInvoiceDO.setExpireStatus(0);
        omsOrderInvoiceDO.setNuonuoOrderSn(getNuonuoOrderSn(omsOrderDO.getOrderSn(), omsOrderInvoiceDO.getInvoiceType(), orderInvoiceDO.getCreatedAt()));
        omsOrderInvoiceDO.setInvoiceAmount(orderInvoiceDO.getInvoiceAmount());
        omsOrderInvoiceDO.setIssueTime(DateUtils.dateToLocalDateTime(orderInvoiceDO.getChangedAt()));
        omsOrderInvoiceDO.setCreatedAt(DateUtils.dateToLocalDateTime(orderInvoiceDO.getCreatedAt()));
        omsOrderInvoiceDO.setCreatedBy(omsOrderDO.getCreatedBy().toString());
        omsOrderInvoiceDO.setChangedAt(DateUtils.dateToLocalDateTime(orderInvoiceDO.getChangedAt()));
        omsOrderInvoiceDO.setChangedBy(omsOrderDO.getCreatedBy().toString());
        omsOrderInvoiceDO.setDelFlag(DelFlagEnum.NO.getValue());

        List<OmsOrderItemDO> omsOrderItemDOList = orderItemService.getByOrderSn(omsOrderDO.getOrderSn());
        if (CollectionUtil.isNotEmpty(omsOrderItemDOList)) {
            // 查询健康用品 sku 税率和税收编码
            Map<Long, SkuInvoiceEntity> skuIdInvoiceInfoMap = querySkuInvoiceBySkuIds(omsOrderItemDOList, omsOrderDO.getOrderType());

            for (OmsOrderItemDO omsOrderItemDO : omsOrderItemDOList) {
                OrderInvoiceItemDO orderInvoiceItemDO = OrderInvoiceItemDO.builder()
                        .orderSn(omsOrderItemDO.getOrderSn())
                        .orderType(omsOrderDO.getOrderType())
                        .nuonuoOrderSn(omsOrderInvoiceDO.getNuonuoOrderSn())
                        .invoiceId(omsOrderInvoiceDO.getId())
                        .storeId(omsOrderDO.getStoreId())
                        .supplierId(omsOrderDO.getSupplierId())
                        .skuId(omsOrderItemDO.getSkuId())
                        .skuCode(omsOrderItemDO.getSkuCode())
                        .productName(omsOrderItemDO.getProductName())
                        .quantity(omsOrderItemDO.getQuantity())
                        .payAmount(omsOrderItemDO.getPayAmount().intValue())
                        .spec(omsOrderItemDO.getPackValue())
                        .taxFlag("1")
                        .createdAt(omsOrderInvoiceDO.getCreatedAt())
                        .createdBy(CanalDataOperationHandler.converUserId(omsOrderInvoiceDO.getCreatedBy()))
                        .changedAt(omsOrderInvoiceDO.getChangedAt())
                        .changedBy(CanalDataOperationHandler.converUserId(omsOrderInvoiceDO.getChangedBy()))
                        .delFlag(Boolean.FALSE)
                        .build();

                if (OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(omsOrderDO.getOrderType())) {
                    if (skuIdInvoiceInfoMap.containsKey(omsOrderItemDO.getSkuId())) {
                        SkuInvoiceEntity skuInvoiceEntity = skuIdInvoiceInfoMap.get(omsOrderItemDO.getSkuId());
                        orderInvoiceItemDO.setGoodsCode(skuInvoiceEntity.getInvoiceCode());
                        orderInvoiceItemDO.setTaxRate(skuInvoiceEntity.getTaxRate().toString());
                    }
                    orderInvoiceItemDO.setZeroRateFlag("0");
                    orderInvoiceItemDO.setTaxAmount("1");
                } else {
                    orderInvoiceItemDO.setGoodsCode(ProductMedicineOperationImpl.TAX_CODE);
                    orderInvoiceItemDO.setZeroRateFlag("1");
                    orderInvoiceItemDO.setTaxRate("0");
                    orderInvoiceItemDO.setFavouredPolicyFlag("0");
                    orderInvoiceItemDO.setFavouredPolicyName("免税");
                }
                orderInvoiceItemDOList.add(orderInvoiceItemDO);
            }
        }
        return Pair.of(omsOrderInvoiceDO, orderInvoiceItemDOList);
    }

    private String getNuonuoOrderSn(String orderSn, Integer invoiceType, Date createdAt) {
        LambdaQueryWrapper<OmsOrderInvoiceDO> queryWrapper = new LambdaQueryWrapper<OmsOrderInvoiceDO>()
                .eq(OmsOrderInvoiceDO::getOrderSn, orderSn)
                .eq(OmsOrderInvoiceDO::getInvoiceType, invoiceType)
                .eq(OmsOrderInvoiceDO::getDelFlag, DelFlagEnum.NO.getValue());
        OmsOrderInvoiceDO omsOrderInvoiceDO = baseMapper.selectOne(queryWrapper);

        LocalDateTime localDateTimeCreatedAt = DateUtils.dateToLocalDateTime(createdAt);
        if (Objects.nonNull(omsOrderInvoiceDO) && ObjectUtil.notEqual(omsOrderInvoiceDO.getCreatedAt(), localDateTimeCreatedAt)) {
            return "R" + orderSn + "-" + DateUtils.dateToStr(localDateTimeCreatedAt, "yyMMddHHmm");
        }
        return orderSn;
    }

    @Override
    public OmsOrderInvoiceDO getByOrderSnAndInvoiceTypeAndNuonuoOrderSn(String orderSn, String nuonuoOrderSn, Integer invoiceType) {
        LambdaQueryWrapper<OmsOrderInvoiceDO> queryWrapper = new LambdaQueryWrapper<OmsOrderInvoiceDO>()
                .eq(OmsOrderInvoiceDO::getInvoiceType, invoiceType)
                .eq(OmsOrderInvoiceDO::getOrderSn, orderSn)
                .eq(OmsOrderInvoiceDO::getNuonuoOrderSn, nuonuoOrderSn)
                .eq(OmsOrderInvoiceDO::getDelFlag, DelFlagEnum.NO.getValue());
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public OmsOrderInvoiceDO queryByOrderSnAndType(String orderSn, Integer type) {
        if (StrUtil.isBlank(orderSn) || ObjectUtil.isNull(type)) {
            log.error("查询oms_order_invoice表参数为空!param:{},{}", orderSn, type);
            return null;
        }
        LambdaQueryWrapper<OmsOrderInvoiceDO> queryWrapper = new LambdaQueryWrapper<OmsOrderInvoiceDO>()
                .eq(OmsOrderInvoiceDO::getOrderSn, orderSn)
                .eq(OmsOrderInvoiceDO::getInvoiceType, type)
                .eq(OmsOrderInvoiceDO::getDelFlag, DelFlagEnum.NO.getValue());
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrderInvoiceDO(String orderSn, Integer type) {
        OmsOrderInvoiceDO omsOrderInvoiceDO = queryByOrderSnAndType(orderSn, type);
        if (ObjectUtil.isNull(omsOrderInvoiceDO)) {
            log.info("oms_order_invoice表中未找到需要删除的数据!参数为:{},{}", orderSn, type);
            return;
        }
        omsOrderInvoiceDO.setDelFlag(DelFlagEnum.YES.getValue());
        baseMapper.updateById(omsOrderInvoiceDO);
    }

    @Override
    public Integer selectTotalByOrderId(Long orderId) {
        if (ObjectUtil.isNull(orderId)) {
            return 0;
        }
        LambdaQueryWrapper<OmsOrderInvoiceDO> queryWrapper = new LambdaQueryWrapper<OmsOrderInvoiceDO>()
                .eq(OmsOrderInvoiceDO::getOrderId, orderId)
                .eq(OmsOrderInvoiceDO::getDelFlag, DelFlagEnum.NO.getValue());
        return baseMapper.selectCount(queryWrapper);
    }

    @Override
    public String doCheckData(OmsOrderInvoiceDO source) {
        OmsOrderInvoiceDO targetOrderInvoiceDO = queryByOrderSnAndType(source.getOrderSn(), source.getInvoiceType());
        if (ObjectUtil.isNull(targetOrderInvoiceDO)) {
            return StrFormatter.format("oms_order_invoice中数据不存在,订单编号为:{},订单类型为:{}", source.getOrderSn(), source.getInvoiceType());
        }
        targetOrderInvoiceDO.setId(null);
        source.setCreatedAt(null);
        source.setChangedAt(null);
        targetOrderInvoiceDO.setCreatedAt(null);
        targetOrderInvoiceDO.setChangedAt(null);
        if (ObjectUtil.notEqual(source, targetOrderInvoiceDO)) {
            log.error("oms_order_invoice中数据异常,source:{},targetOrderInvoiceDO:{}", JSONUtil.toJsonStr(source), JSONUtil.toJsonStr(targetOrderInvoiceDO));
            return StrFormatter.format("oms_order_invoice中数据异常,请检查!订单编号为:{},订单类型为:{}", source.getOrderSn(), source.getInvoiceType());
        }
        return null;
    }

    @Override
    public void updateFlagOrDeleteByOrderSn(List<String> orderSnList, DelFlagEnum delFlagEnum, Integer deleteType) {
        if (ObjectUtil.equals(deleteType, 0)) {
            baseMapper.batchUpdateDelFlagByIds(orderSnList, delFlagEnum.getValue());
        } else if (ObjectUtil.equals(deleteType, 1)) {
            baseMapper.deleteData(orderSnList);
        }
    }

    @Override
    public List<OmsOrderInvoiceDO> getByOrderSnList(Set<String> orderSnList) {
        if (CollectionUtil.isEmpty(orderSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OmsOrderInvoiceDO> queryWrapper = new LambdaQueryWrapper<OmsOrderInvoiceDO>()
                .in(OmsOrderInvoiceDO::getOrderSn, orderSnList)
                .eq(OmsOrderInvoiceDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<OmsOrderInvoiceDO> getByOrderSn(String orderSn) {
        if (StrUtil.isEmpty(orderSn)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OmsOrderInvoiceDO> queryWrapper = new LambdaQueryWrapper<OmsOrderInvoiceDO>()
                .eq(OmsOrderInvoiceDO::getOrderSn, orderSn)
                .eq(OmsOrderInvoiceDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 查询健康用品的 sku 税率信息
     * <p>这里从老的表中获取数据
     *
     * @return key = newSkuId value.key = 税收编码 value.key=税率
     * @author liuqiuyi
     * @date 2024/3/24 10:15
     */
    private Map<Long, SkuInvoiceEntity> querySkuInvoiceBySkuIds(List<OmsOrderItemDO> omsOrderItemDOList, Integer orderType) {
        if (ObjectUtil.notEqual(OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode(), orderType)) {
            return Maps.newHashMap();
        }
        // 1.查询健康用品 sku 税率和税收编码
        Set<Long> skuIds = omsOrderItemDOList.stream().map(OmsOrderItemDO::getSkuId).collect(Collectors.toSet());
        // 2.查询老的 skuId 的对应关系
        Map<Long, Set<Long>> oldSkuIdNewSkuIdsMap = storeSkuInfoService.queryOldSkuIdBySkuIds(skuIds).stream()
                .collect(Collectors.groupingBy(StoreSkuInfoEntity::getOldSkuId, Collectors.mapping(StoreSkuInfoEntity::getId, Collectors.toSet())));
        // 3.根据老的 skuId 查询税收编码信息
        Map<Long, SkuInvoiceEntity> oldSkuIdInvoiceInfoMap = skuInvoiceService.listBySkuIds(oldSkuIdNewSkuIdsMap.keySet()).stream().collect(Collectors.toMap(SkuInvoiceEntity::getSkuId, dto -> dto, (v1, v2) -> v1));
        // 4.组装参数返回
        Map<Long, SkuInvoiceEntity> skuIdInvoiceInfoMap = Maps.newHashMapWithExpectedSize(omsOrderItemDOList.size());

        oldSkuIdInvoiceInfoMap.forEach((oldSkuId, skuInvoiceEntity) -> {
            if (!oldSkuIdNewSkuIdsMap.containsKey(oldSkuId)) {
                return;
            }
            Set<Long> newSkuIds = oldSkuIdNewSkuIdsMap.get(oldSkuId);
            for (Long newSkuId : newSkuIds) {
                skuIdInvoiceInfoMap.put(newSkuId, skuInvoiceEntity);
            }
        });
        return skuIdInvoiceInfoMap;
    }
}
