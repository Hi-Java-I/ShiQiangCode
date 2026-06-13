package com.drstrong.health.datasync.service.mall.order.operation;

import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.ehp.entity.CartItemEntity;
import com.drstrong.health.datasync.model.ehp.entity.DrHealthPrescription;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecom;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderShopCartItemDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderShopCartDO;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.ehp.CartItemService;
import com.drstrong.health.datasync.service.ehp.DrHealthPrescriptionService;
import com.drstrong.health.datasync.service.ehp.DrMedicationRecomService;
import com.drstrong.health.datasync.service.mall.order.facade.OrderBusinessFacade;
import com.drstrong.health.datasync.service.mall.product.impl.StoreSkuInfoServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author liuqiuyi
 * @date 2024/2/5 14:13
 */
@Slf4j
@Service
public class CartItemOperationImpl implements ICanalDataOperation<CartItemEntity> {

    @Resource
    CartItemService cartItemService;

    @Resource
    DrMedicationRecomService drMedicationRecomService;

    @Resource
    DrHealthPrescriptionService drHealthPrescriptionService;

    @Resource
    StoreSkuInfoServiceImpl storeSkuInfoService;

    @Resource
    OrderBusinessFacade orderBusinessFacade;

    /**
     * 互联网医院和店铺的对应关系
     * <p/>key=agencyId,value=storeId
     * 示例:  agencyId.storeId.init = {1:1,2:2}
     */
    @Value("#{${agencyId.storeId.init}}")
    private Map<Long, Long> agencyIdStoreIdMap;

    @Override
    public String operationTableName() {
        return "p_cart_item";
    }

    /**
     * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
     *
     * @return 表名
     */
    @Override
    public String businessUniqueType() {
        return BaseConstant.MALL_DATA_SYNC;
    }

    @Override
    public List<CartItemEntity> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<CartItemEntity>>() {
        });
    }

    @Override
    public void doInsert(List<CartItemEntity> data) {
        data.forEach(cartItemEntity -> {
            Pair<OrderShopCartDO, OmsOrderShopCartItemDO> shopCartItemPair = buildOrderShopCartDO(cartItemEntity);
            orderBusinessFacade.saveOrUpdateCartInfo(shopCartItemPair.getKey(), shopCartItemPair.getValue());
        });
    }

    @Override
    public void doUpdate(List<CartItemEntity> data) {
        data.forEach(cartItemEntity -> {
            cartItemEntity = cartItemService.queryById(cartItemEntity.getId());
            Pair<OrderShopCartDO, OmsOrderShopCartItemDO> shopCartItemPair = buildOrderShopCartDO(cartItemEntity);
            orderBusinessFacade.saveOrUpdateCartInfo(shopCartItemPair.getKey(), shopCartItemPair.getValue());
        });
    }

    private Pair<OrderShopCartDO, OmsOrderShopCartItemDO> buildOrderShopCartDO(CartItemEntity cartItemEntity) {
        OrderShopCartDO orderShopCartDO = OrderShopCartDO.builder()
                .userId(cartItemEntity.getUcPatientId())
                .businessId(cartItemEntity.getRecomId())
                .businessType(cartItemEntity.getRecomType())
                .byCount(cartItemEntity.getQuantity())
                .build();
        // 1.查询处方的过期时间和所属互联网医院
        if (ObjectUtil.equal(cartItemEntity.getRecomType(), CartItemEntity.WEST_TYPE) || ObjectUtil.equal(cartItemEntity.getRecomType(), CartItemEntity.CONSULT_FEE)) {
            DrMedicationRecom drMedicationRecom = drMedicationRecomService.getById(cartItemEntity.getRecomId());
            orderShopCartDO.setExpireAt(drMedicationRecom.getExpireAt());
            orderShopCartDO.setStoreId(agencyIdStoreIdMap.get(Long.valueOf(drMedicationRecom.getAgencyId())));
        } else if (ObjectUtil.equal(cartItemEntity.getRecomType(), CartItemEntity.HEALTH_TYPE)) {
            DrHealthPrescription healthPrescription = drHealthPrescriptionService.getById(cartItemEntity.getRecomId());
            orderShopCartDO.setStoreId(agencyIdStoreIdMap.get(Long.valueOf(healthPrescription.getAgencyId())));
        }
        // 2.非问诊费不需要生成 oms_order_shop_cart_item 记录
        if (ObjectUtil.notEqual(cartItemEntity.getRecomType(), CartItemEntity.CONSULT_FEE)) {
            return new Pair<>(orderShopCartDO, null);
        }
        // 获取新的 skuCode
        StoreSkuInfoEntity storeSkuInfoEntity = storeSkuInfoService.getByOldSkuIdAndStoreId(cartItemEntity.getSkuId(), orderShopCartDO.getStoreId());
        OmsOrderShopCartItemDO omsOrderShopCartItemDO = OmsOrderShopCartItemDO.builder()
                .userId(orderShopCartDO.getUserId())
                .skuCode(storeSkuInfoEntity.getSkuCode())
                .byCount(cartItemEntity.getQuantity())
                // 目前仅有 9-虚拟商品
                .productType(9)
                .build();
        return new Pair<>(orderShopCartDO, omsOrderShopCartItemDO);
    }

    @Override
    public void doDelete(List<CartItemEntity> data) {
        log.error("暂不执行 delete 操作,入参为:{}", JSONUtil.toJsonStr(data));
    }
}
