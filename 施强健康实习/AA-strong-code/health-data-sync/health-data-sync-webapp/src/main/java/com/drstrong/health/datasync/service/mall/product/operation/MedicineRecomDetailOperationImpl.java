package com.drstrong.health.datasync.service.mall.product.operation;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.dao.mybatis.ehp.MedicineRecomDetailMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.MedicineRecomMapper;
import com.drstrong.health.datasync.model.ehp.entity.MedicineRecomDetailEntity;
import com.drstrong.health.datasync.model.ehp.entity.MedicineRecomEntity;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.mall.product.impl.StoreSkuInfoServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.StoreSkuRecommendServiceImpl;
import com.drstrong.health.product.model.entity.sku.StoreSkuRecommendEntity;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2024/1/29 09:52
 */
@Slf4j
@Service
public class MedicineRecomDetailOperationImpl implements ICanalDataOperation<MedicineRecomDetailEntity> {

    @Resource
    MedicineRecomDetailMapper medicineRecomDetailMapper;

    @Resource
    MedicineRecomMapper medicineRecomMapper;

    @Resource
    StoreSkuInfoServiceImpl storeSkuInfoService;

    @Resource
    StoreSkuRecommendServiceImpl storeSkuRecommendService;

    /**
     * 要关注的表名,这里指要接收哪张表的 binlog
     *
     * @return 表名
     * @author liuqiuyi
     * @date 2022/11/11 14:43
     */
    @Override
    public String operationTableName() {
        return "medicine_recom_detail";
    }

    /**
     * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
     *
     * @return 表名
     * @author liuqiuyi
     * @date 2022/11/11 14:43
     */
    @Override
    public String businessUniqueType() {
        return BaseConstant.MALL_DATA_SYNC;
    }

    /**
     * 数据转换
     *
     * @param data 原始数据
     * @return 转换后的数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public List<MedicineRecomDetailEntity> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<MedicineRecomDetailEntity>>() {
        });
    }

    /**
     * 执行插入操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doInsert(List<MedicineRecomDetailEntity> data) {
        // 这张表的字段不规范，需要重新查询一次并赋值，否则线上环境medicineRecomId获取不到
        doUpdate(data);
    }

    /**
     * 执行更新操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doUpdate(List<MedicineRecomDetailEntity> data) {
        data.forEach(medicineRecomDetailEntity -> {
            // 更新场景,反查一遍,获取最新的数据
            medicineRecomDetailEntity = medicineRecomDetailMapper.selectById(medicineRecomDetailEntity.getId());
            saveOrUpdateSkuRecommend(medicineRecomDetailEntity);
        });
    }

    private void saveOrUpdateSkuRecommend(MedicineRecomDetailEntity data) {
        if (ObjectUtil.equal(data.getInvalid(), 1)) {
            log.info("当前药品推荐数据已删除，不处理，主键id为：{}", data.getId());
            return;
        }
        // 1.查询关联的skuId
        log.info("data.getMedicineRecomId()的值为：{}", data.getMedicineRecomId());
        MedicineRecomEntity medicineRecomEntity = medicineRecomMapper.selectById(data.getMedicineRecomId());
        if (ObjectUtil.isNull(medicineRecomEntity)) {
            log.info("当前药品推荐数据未查询到推荐的skuId，不处理，主键id为：{}", data.getId());
            return;
        }
        // 2.获取agencyId
        Set<Integer> storeIds = ObjectUtil.equal(0, data.getAgencyId()) ? Sets.newHashSet(1, 2) : Sets.newHashSet(data.getAgencyId());
        storeIds.forEach(storeId -> {
            StoreSkuInfoEntity storeSkuInfoEntity = storeSkuInfoService.getByOldSkuIdAndStoreId(medicineRecomEntity.getInnerMedicineId(), Long.valueOf(storeId));
            if (ObjectUtil.isNull(storeSkuInfoEntity)) {
                log.warn("老的药品推荐库skuId未查询到最新的sku信息，oldSkuId为：{}，storeId为：{}", medicineRecomEntity.getInnerMedicineId(), storeId);
                return;
            }

            StoreSkuRecommendEntity storeSkuRecommendEntity = StoreSkuRecommendEntity.builder()
                    .storeId(Long.valueOf(storeId))
                    .skuCode(storeSkuInfoEntity.getSkuCode())
                    .recommendDetailInfoList(Lists.newArrayList(StoreSkuRecommendEntity.RecommendDetailInfoEntity.builder()
                            .pinyin(data.getRelatedMedicinePinyin())
                            .keyword(data.getRelatedMedicineName())
                            .build()))
                    .build();
            storeSkuRecommendService.saveOrUpdateSkuRecommend(storeSkuRecommendEntity, storeSkuInfoEntity.getSkuCode());
        });
    }

    /**
     * 执行删除操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doDelete(List<MedicineRecomDetailEntity> data) {
        log.error("暂不执行 delete 操作,入参为:{}", JSONUtil.toJsonStr(data));
    }
}
