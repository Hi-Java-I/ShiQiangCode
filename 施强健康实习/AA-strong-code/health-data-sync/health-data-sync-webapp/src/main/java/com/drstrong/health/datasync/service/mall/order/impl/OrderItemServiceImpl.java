package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.lang.Pair;
import cn.hutool.core.text.StrFormatter;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrHealthPrescriptionMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderItemMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OmsOrderItemMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.product.HealthMedicineSpecificationsMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.product.WesternMedicineSpecificationsMapper;
import com.drstrong.health.datasync.model.ehp.entity.DrHealthPrescription;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecom;
import com.drstrong.health.datasync.model.ehp.entity.OrderItemDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderItemDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderItemPrescriptionDO;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineSpecificationsEntity;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineSpecificationsEntity;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.ehp.DrHealthPrescriptionService;
import com.drstrong.health.datasync.service.ehp.DrMedicationRecomService;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.IOrderItemPrescriptionService;
import com.drstrong.health.datasync.service.mall.order.IOrderItemService;
import com.drstrong.health.datasync.service.mall.product.impl.LabelInfoServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.StoreSkuInfoServiceImpl;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.order.constants.enums.BuyWayEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.model.vo.OrderPrescriptionDetailVO;
import com.drstrong.health.product.enums.SystemFlagEnum;
import com.drstrong.health.product.model.entity.label.LabelInfoEntity;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static com.drstrong.health.datasync.service.mall.product.operation.ProductMedicineOperationImpl.HEALTH_ATTRIBUTE;
import static com.drstrong.health.datasync.service.mall.product.operation.ProductMedicineOperationImpl.MEDICINE_ATTRIBUTE;

@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class OrderItemServiceImpl extends ServiceImpl<OmsOrderItemMapper, OmsOrderItemDO> implements IOrderItemService {

    @Resource
    private DrMedicationRecomService drMedicationRecomService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private DrHealthPrescriptionService drHealthPrescriptionService;

    @Resource
    private IOmsOrderService omsOrderService;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private StoreSkuInfoServiceImpl storeSkuInfoService;

    @Resource
    private WesternMedicineSpecificationsMapper westernMedicineSpecificationsMapper;

    @Resource
    private HealthMedicineSpecificationsMapper healthMedicineSpecificationsMapper;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    @Resource
    LabelInfoServiceImpl labelInfoService;

    /**
     * [新架构] - 中成药分类四级id
     */
    @Value("${new.chinesePatent.id}")
    public Long newChinesePatentBackId;

    /**
     * 商品类型和顶级后台分类id的对应关系，药品数据迁移使用
     * <p/> key = 商品类型    value = 顶层后台分类id
     * ==>  productType.backTopId.init = {1:13,4:17,5:9}
     * ==> select * from mall_product.pms_product_backstage_category where category_level = 1
     *
     */
    @Value("#{${productType.backTopId.init}}")
    private Map<Integer, Long> productTypeBackIdTopIdMap;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_order_item");
    }

    /**
     * 新增/保存订单明细数据
     *
     * @param omsOrderItemDO
     * @param orderItemPrescriptionDO
     * @param orderSn
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_ORDER_LOCK_ORDER_ITEM_PRE, name = "#orderSn", waitTime = 3, leaseTime = 5)
    public void saveOrUpdateOrderItemAndPrescription(OmsOrderItemDO omsOrderItemDO, OrderItemPrescriptionDO orderItemPrescriptionDO, String orderSn) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            OmsOrderItemDO itemDO = getByOldOrderItemId(omsOrderItemDO.getEOrderItemId());
            if (Objects.isNull(itemDO)) {
                omsOrderItemDO.setId(getIncrementValue());
                baseMapper.insert(omsOrderItemDO);
            } else {
                omsOrderItemDO.setId(itemDO.getId());
                baseMapper.updateById(omsOrderItemDO);
            }
            if (Objects.nonNull(orderItemPrescriptionDO)) {
                orderItemPrescriptionService.saveOrUpdateOrderItemPrescription(orderItemPrescriptionDO);
            }
            //mongo记录
            orderInfoMongoDAO.saveOrUpdateOrderItemMongoDO(omsOrderItemDO, orderItemPrescriptionDO.getBusinessSn(), orderItemPrescriptionDO.getBusinessType());
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新oms_order_item数据失败,手动回滚事务,oms_order_item参数为:{},oms_order_item_prescription参数为:{},异常信息为", JSONUtil.toJsonStr(omsOrderItemDO), JSONUtil.toJsonStr(orderItemPrescriptionDO), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 同步订单数据
     *
     * @param id
     */
    @Override
    public void syncOmsOrderItemInfo(Long id) {
        //获取最新数据
        OrderItemDO orderItemDO = orderItemMapper.selectById(id);
        if (ObjectUtil.isNull(orderItemDO)) {
            log.error("保存oms_order_item数据失败,老数据库中未查到相关信息,id:{}", id);
            return;
        }
        //订单信息
        OmsOrderDO omsOrderDO = omsOrderService.getOmsOrderDoByEorderId(orderItemDO.getOrderId());
        if (ObjectUtil.isNull(omsOrderDO)) {
            // 如果这里为null，可能是依赖的数据还没有插入导致，触发同步，然后在查询
            omsOrderService.syncOmsOrderInfo(orderItemDO.getOrderId());
            omsOrderDO = omsOrderService.getOmsOrderDoByEorderId(orderItemDO.getOrderId());
            if (ObjectUtil.isNull(omsOrderDO)) {
                log.error("保存oms_order_item数据失败,老数据库中未查到相关订单主表信息,e_order_item表的id:{}", orderItemDO.getId());
                return ;
            }
        }
        // 获取oms_order_item信息
        OmsOrderItemDO omsOrderItemDO = getByOldOrderItemId(orderItemDO.getId());
        Pair<OmsOrderItemDO, OrderItemPrescriptionDO> prescriptionDoPair = buildDataInfo(omsOrderDO, omsOrderItemDO, orderItemDO);
        OmsOrderItemDO doPairKey = prescriptionDoPair.getKey();
        orderItemService.saveOrUpdateOrderItemAndPrescription(doPairKey, prescriptionDoPair.getValue(), doPairKey.getOrderSn());
    }

    /**
     * 构建订单数据
     *
     * @param omsOrderItemDO
     * @param orderItemDO
     * @return
     */
    private Pair<OmsOrderItemDO, OrderItemPrescriptionDO> buildDataInfo(OmsOrderDO omsOrderDO, OmsOrderItemDO omsOrderItemDO, OrderItemDO orderItemDO) {
        //sku信息
        StoreSkuInfoEntity storeSkuInfoEntity = Optional.ofNullable(storeSkuInfoService.getByOldSkuIdAndStoreId(orderItemDO.getSkuId(), omsOrderDO.getStoreId()))
                .orElseThrow(() -> new BusinessException(StrFormatter.format("根据老的skuId未获取到最新的sku,老的订单id为:{},skuId为:{}", orderItemDO.getOrderId(), orderItemDO.getSkuId())));
        // 组装 OrderItemPrescriptionDO
        OrderItemPrescriptionDO orderItemPrescriptionDO = OrderItemPrescriptionDO.builder()
                .orderSn(omsOrderDO.getOrderSn())
                .skuCode(storeSkuInfoEntity.getSkuCode())
                .productType(storeSkuInfoEntity.getSkuType())
                .quantity(orderItemDO.getQuantity())
                .businessId(orderItemDO.getRecomId())
                .createdAt(Optional.ofNullable(orderItemDO.getCreatedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()))
                .createdBy(omsOrderDO.getCreatedBy())
                .changedAt(Optional.ofNullable(orderItemDO.getChangedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()))
                .changedBy(omsOrderDO.getChangedBy())
                .delFlag(Boolean.FALSE)
                .build();
        //处方信息
        if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(omsOrderDO.getOrderType()) || OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(omsOrderDO.getOrderType())) {
            DrMedicationRecom drMedicationRecom = drMedicationRecomService.lambdaQuery()
                    .eq(DrMedicationRecom::getId, orderItemDO.getRecomId())
                    .select(DrMedicationRecom::getId, DrMedicationRecom::getSerialNumber, DrMedicationRecom::getInvalid, DrMedicationRecom::getRecomName)
                    .one();
            if (Objects.nonNull(drMedicationRecom)) {
                orderItemPrescriptionDO.setBusinessType(drMedicationRecom.getRecomType());
                orderItemPrescriptionDO.setBusinessSn(drMedicationRecom.getSerialNumber());
            }
        } else if ((OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(omsOrderDO.getOrderType()))) {
            DrHealthPrescription drHealthPrescription = drHealthPrescriptionService.lambdaQuery()
                    .eq(DrHealthPrescription::getId, orderItemDO.getRecomId())
                    .select(DrHealthPrescription::getId, DrHealthPrescription::getSerialNumber)
                    .one();
            if (Objects.nonNull(drHealthPrescription)) {
                orderItemPrescriptionDO.setBusinessType(3);
                orderItemPrescriptionDO.setBusinessSn(drHealthPrescription.getSerialNumber());
            }
        }
        if (Objects.isNull(omsOrderItemDO)) {
            omsOrderItemDO = new OmsOrderItemDO();
        }
        omsOrderItemDO.setOrderSn(omsOrderDO.getOrderSn());
        omsOrderItemDO.setEOrderItemId(orderItemDO.getId());
        omsOrderItemDO.setBuyWay(getBuyWay(omsOrderDO));
        omsOrderItemDO.setDoctorId(orderItemDO.getDoctorId());
        omsOrderItemDO.setStoreId(omsOrderDO.getStoreId());
        omsOrderItemDO.setSupplierId(omsOrderDO.getSupplierId());
        omsOrderItemDO.setSkuId(storeSkuInfoEntity.getId());
        omsOrderItemDO.setSkuCode(storeSkuInfoEntity.getSkuCode());
        omsOrderItemDO.setSkuName(orderItemDO.getSkuName());
        omsOrderItemDO.setProductType(storeSkuInfoEntity.getSkuType());
        omsOrderItemDO.setMasterImageUrl(orderItemDO.getIcon());
        omsOrderItemDO.setSpuCode(storeSkuInfoEntity.getMedicineCode());
        omsOrderItemDO.setProductName(storeSkuInfoEntity.getSkuName());
        omsOrderItemDO.setProductAmount(orderItemDO.getSalePrice().longValue());
        omsOrderItemDO.setPayAmount(orderItemDO.getSalePrice() * orderItemDO.getQuantity().longValue());
        omsOrderItemDO.setOneSkuPayAmount(orderItemDO.getSalePrice().longValue());
        if (ProductTypeEnum.MEDICINE.getCode().equals(storeSkuInfoEntity.getSkuType()) || ProductTypeEnum.CHINESE_PATENT.getCode().equals(storeSkuInfoEntity.getSkuType())) {
            LambdaQueryWrapper<WesternMedicineSpecificationsEntity> lambdaQueryWrapper = new LambdaQueryWrapper<WesternMedicineSpecificationsEntity>()
                    .eq(WesternMedicineSpecificationsEntity::getSpecCode, storeSkuInfoEntity.getMedicineCode());
            WesternMedicineSpecificationsEntity westernMedicineSpecificationsEntity = westernMedicineSpecificationsMapper.selectOne(lambdaQueryWrapper);
            if (Objects.nonNull(westernMedicineSpecificationsEntity)) {
                omsOrderItemDO.setPackValue(westernMedicineSpecificationsEntity.getPackingSpec());
            }
        } else if (ProductTypeEnum.HEALTH.getCode().equals(storeSkuInfoEntity.getSkuType())) {
            LambdaQueryWrapper<HealthMedicineSpecificationsEntity> lambdaQueryWrapper = new LambdaQueryWrapper<HealthMedicineSpecificationsEntity>()
                    .eq(HealthMedicineSpecificationsEntity::getSpecCode, storeSkuInfoEntity.getMedicineCode());
            HealthMedicineSpecificationsEntity healthMedicineSpecificationsEntity = healthMedicineSpecificationsMapper.selectOne(lambdaQueryWrapper);
            if (Objects.nonNull(healthMedicineSpecificationsEntity)) {
                omsOrderItemDO.setPackValue(healthMedicineSpecificationsEntity.getPackingSpec());
            }
        }
        omsOrderItemDO.setHasDiscount(Boolean.FALSE);
        omsOrderItemDO.setQuantity(orderItemDO.getQuantity());
        omsOrderItemDO.setPurchasePrice(orderItemDO.getPurchasePrice());
        omsOrderItemDO.setProductCategoryId(storeSkuInfoEntity.getBackCategoryInfo());
        omsOrderItemDO.setCommAttribute(0);
        omsOrderItemDO.setMedicineAttributeId(orderItemDO.getMedicineAttributeId());
        omsOrderItemDO.setBusinessId(orderItemDO.getRecomId());
        omsOrderItemDO.setRx(orderItemDO.getRx());
        omsOrderItemDO.setCreatedAt(Optional.ofNullable(orderItemDO.getCreatedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()));
        omsOrderItemDO.setCreatedBy(omsOrderDO.getCreatedBy());
        omsOrderItemDO.setChangedAt(Optional.ofNullable(orderItemDO.getChangedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()));
        omsOrderItemDO.setChangedBy(omsOrderDO.getChangedBy());
        omsOrderItemDO.setDelFlag(Boolean.FALSE);
        // 组装标签信息
        List<OrderPrescriptionDetailVO.SkuLabelInfo> skuLabelInfoList = buildLabelDetail(storeSkuInfoEntity.getBackCategoryInfo(), omsOrderDO, omsOrderItemDO, orderItemDO);
        //omsOrderItemDO.setLabelDetail(skuLabelInfoList);
        return Pair.of(omsOrderItemDO, orderItemPrescriptionDO);
    }

    /**
     * 组装历史订单详情的标签信息
     *
     * @author liuqiuyi
     * @date 2024/4/26 14:00
     */
    private List<OrderPrescriptionDetailVO.SkuLabelInfo> buildLabelDetail(Long backCategoryId, OmsOrderDO omsOrderDO, OmsOrderItemDO omsOrderItemDO, OrderItemDO orderItemDO) {
        Integer orderType = omsOrderDO.getOrderType();
        Integer medicineAttributeId = orderItemDO.getMedicineAttributeId();
        Long storeId = omsOrderItemDO.getStoreId();
        String skuCode = omsOrderItemDO.getSkuCode();

        Long topId;
        String labelName;
        // 1.西药订单
        if (OrderTypeEnum.isWesternMedicineType(orderType)) {
            if (ObjectUtil.equal(newChinesePatentBackId, backCategoryId)) {
                topId = productTypeBackIdTopIdMap.get(ProductTypeEnum.CHINESE_PATENT.getCode());
            } else {
                topId = productTypeBackIdTopIdMap.get(ProductTypeEnum.MEDICINE.getCode());
            }
            labelName = MEDICINE_ATTRIBUTE.get(medicineAttributeId);
        } else if (OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderType)) {
            topId = productTypeBackIdTopIdMap.get(ProductTypeEnum.HEALTH.getCode());
            labelName = HEALTH_ATTRIBUTE.get(medicineAttributeId);
        } else {
            log.info("当前订单不是健康辅助方订单或西药订单，不处理标签信息，订单编号为：{}", omsOrderDO.getOrderSn());
            return Lists.newArrayList();
        }
        LabelInfoEntity labelInfoEntity = labelInfoService.querySystemByStoreIdAndName(labelName, storeId, topId);
        if (ObjectUtil.isNull(labelInfoEntity)) {
            log.info("根据老的订单详情未获取到标签信息，订单sn为：{},e_order_item主键为：{}", omsOrderDO.getOrderSn(), orderItemDO.getId());
            return Lists.newArrayList();
        }
        OrderPrescriptionDetailVO.SkuLabelInfo skuLabelInfo = OrderPrescriptionDetailVO.SkuLabelInfo.builder()
                .id(labelInfoEntity.getId())
                .labelName(labelInfoEntity.getLabelName())
                .icon(labelInfoEntity.getIcon())
                .systemFlag(labelInfoEntity.getSystemFlag())
                .systemFlagValue(SystemFlagEnum.getValueByCode(labelInfoEntity.getSystemFlag()))
                .build();
        return Lists.newArrayList(skuLabelInfo);
    }

    private Integer getBuyWay(OmsOrderDO omsOrderDO) {
        if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(omsOrderDO.getOrderType())) {
            return BuyWayEnum.WESTERN_PRESCRIPTION_BUY_WAY.getCode();
        } else if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(omsOrderDO.getOrderType())) {
            return BuyWayEnum.CHINESE_PRESCRIPTION_BUY_WAY.getCode();
        } else if (OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(omsOrderDO.getOrderType())) {
            return BuyWayEnum.HEALTH_BUY_WAY.getCode();
        } else if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(omsOrderDO.getOrderType())) {
            return BuyWayEnum.AGREEMENT_PRESCRIPTION_BUY_WAY.getCode();
        } else if (OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(omsOrderDO.getOrderType())) {
            return BuyWayEnum.CONSULTATION_FEE_BUY_WAY.getCode();
        }
        return -1;
    }

    @Override
    public OmsOrderItemDO getByOldOrderItemId(Long oldOrderItemId) {
        LambdaQueryWrapper<OmsOrderItemDO> queryWrapper = new LambdaQueryWrapper<OmsOrderItemDO>()
                .eq(OmsOrderItemDO::getEOrderItemId, oldOrderItemId)
                .eq(OmsOrderItemDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<OmsOrderItemDO> getByOrderSn(String orderSn) {
        LambdaQueryWrapper<OmsOrderItemDO> queryWrapper = new LambdaQueryWrapper<OmsOrderItemDO>()
                .eq(OmsOrderItemDO::getOrderSn, orderSn)
                .eq(OmsOrderItemDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<OmsOrderItemDO> getByOrderSnList(Set<String> orderSns) {
        LambdaQueryWrapper<OmsOrderItemDO> queryWrapper = new LambdaQueryWrapper<OmsOrderItemDO>()
                .in(OmsOrderItemDO::getOrderSn, orderSns)
                .eq(OmsOrderItemDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public OmsOrderItemDO getByOrderSnAndSkuCode(String orderSn, String skuCode) {
        LambdaQueryWrapper<OmsOrderItemDO> queryWrapper = new LambdaQueryWrapper<OmsOrderItemDO>()
                .eq(OmsOrderItemDO::getOrderSn, orderSn)
                .eq(OmsOrderItemDO::getSkuCode, skuCode)
                .eq(OmsOrderItemDO::getDelFlag, Boolean.FALSE)
                .last("limit 1");
        return baseMapper.selectOne(queryWrapper);
    }

}
