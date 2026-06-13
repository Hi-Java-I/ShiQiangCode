package com.drstrong.health.datasync.service.mall.ware.operation;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.ehp.entity.Order;
import com.drstrong.health.datasync.model.ehp.entity.WarehouseGoodsEntity;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.ehp.WarehouseGoodsService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.ware.SupplierSkuService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class WarehouseGoodsOperationImpl implements ICanalDataOperation<WarehouseGoodsEntity> {

    @Resource
    private SupplierSkuService supplierSkuService;

    @Resource
    WarehouseGoodsService warehouseGoodsService;

    @Override
    public String operationTableName() {
        return "p_warehouse_goods";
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
    public List<WarehouseGoodsEntity> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<WarehouseGoodsEntity>>() {
        });
    }

    @Override
    public void doInsert(List<WarehouseGoodsEntity> data) {
        data.forEach(warehouseGoodsEntity -> supplierSkuService.syncSupplierSkuInfo(warehouseGoodsEntity, null));
    }

    @Override
    public void doUpdate(List<WarehouseGoodsEntity> data) {
        data.forEach(warehouseGoodsEntity -> {
            // 更新场景,反查一遍,获取最新的数据
            warehouseGoodsEntity = warehouseGoodsService.queryById(warehouseGoodsEntity.getId());
            supplierSkuService.syncSupplierSkuInfo(warehouseGoodsEntity, null);
        });
    }

    @Override
    public void doDelete(List<WarehouseGoodsEntity> data) {
        log.error("暂不执行 delete 操作,入参为:{}", JSONUtil.toJsonStr(data));
    }
}
