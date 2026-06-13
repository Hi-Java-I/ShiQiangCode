package com.drstrong.health.datasync.service.mall.product.operation;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.dao.mongodb.ehp.HealthLogMongoRepository;
import com.drstrong.health.datasync.dao.mybatis.ehp.CategoryAttributeItemMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.ProductApplyAttributeEntityMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.ProductApplyMapper;
import com.drstrong.health.datasync.model.ehp.entity.Category;
import com.drstrong.health.datasync.model.ehp.entity.CategoryAttributeItemEntity;
import com.drstrong.health.datasync.model.ehp.entity.CmsAgencyPharmacyGoodsEntity;
import com.drstrong.health.datasync.model.ehp.entity.MedicineCategory;
import com.drstrong.health.datasync.model.ehp.entity.MedicineDefaultUsageEntity;
import com.drstrong.health.datasync.model.ehp.entity.PMedicine;
import com.drstrong.health.datasync.model.ehp.entity.PProduct;
import com.drstrong.health.datasync.model.ehp.entity.PSku;
import com.drstrong.health.datasync.model.ehp.entity.PharmacyGoodsEntity;
import com.drstrong.health.datasync.model.ehp.entity.ProductApply;
import com.drstrong.health.datasync.model.ehp.entity.ProductApplyAttributeEntity;
import com.drstrong.health.datasync.model.ehp.entity.ProductCategory;
import com.drstrong.health.datasync.model.ehp.entity.SkuInvoiceEntity;
import com.drstrong.health.datasync.model.ehp.entity.WarehouseGoodsEntity;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineEntity;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineSpecificationsEntity;
import com.drstrong.health.datasync.model.mall.product.MedicineClassificationInfoEntity;
import com.drstrong.health.datasync.model.mall.product.MedicineUsageEntity;
import com.drstrong.health.datasync.model.mall.product.ProductInvoiceConfigEntity;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineInstructionsEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineSpecificationsEntity;
import com.drstrong.health.datasync.model.mall.ware.SkuStockManageEntity;
import com.drstrong.health.datasync.service.cms.impl.CmsUserServiceImpl;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.ehp.CategoryService;
import com.drstrong.health.datasync.service.ehp.CmsAgencyPharmacyGoodsService;
import com.drstrong.health.datasync.service.ehp.MedicineCategoryService;
import com.drstrong.health.datasync.service.ehp.PMedicineService;
import com.drstrong.health.datasync.service.ehp.PProductService;
import com.drstrong.health.datasync.service.ehp.PSkuImageService;
import com.drstrong.health.datasync.service.ehp.PSkuService;
import com.drstrong.health.datasync.service.ehp.PharmacyGoodsService;
import com.drstrong.health.datasync.service.ehp.ProductCategoryService;
import com.drstrong.health.datasync.service.ehp.SkuInvoiceService;
import com.drstrong.health.datasync.service.ehp.WarehouseGoodsService;
import com.drstrong.health.datasync.service.ehp.impl.ProductApplyServiceImpl;
import com.drstrong.health.datasync.service.his.MedicineDefaultUsageService;
import com.drstrong.health.datasync.service.mall.product.facade.ProductMedicineFacade;
import com.drstrong.health.datasync.service.mall.product.impl.LabelInfoServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.MedicineClassificationServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.ProductForegroundCategoryServiceImpl;
import com.drstrong.health.datasync.service.mall.ware.impl.SkuStockManageServiceImpl;
import com.drstrong.health.datasync.utils.DateUtil;
import com.drstrong.health.datasync.utils.OrderSnHelper;
import com.drstrong.health.product.model.entity.medication.MedicineDynamicsAttributeEntity;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.enums.UpOffEnum;
import com.drstrong.health.product.model.request.medicine.MedicineImageRequest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2024/1/29 09:52
 */
@Slf4j
@Service
public class ProductMedicineOperationImpl implements ICanalDataOperation<PSku> {

    @Resource
    PProductService productService;

    @Resource
    PMedicineService medicineService;

    @Resource
    PSkuImageService skuImageService;

    @Resource
    MedicineDefaultUsageService medicineDefaultUsageService;

    @Resource
    PSkuService pSkuService;

    @Resource
    ProductMedicineFacade productMedicineFacade;

    @Resource
    ProductCategoryService productCategoryService;

    @Resource
    OrderSnHelper orderSnHelper;

    @Resource
    MedicineCategoryService medicineCategoryService;

    @Resource
    CategoryService categoryService;

    @Resource
    ProductForegroundCategoryServiceImpl productForegroundCategoryService;

    @Resource
    LabelInfoServiceImpl labelInfoService;

    @Resource
    WarehouseGoodsService warehouseGoodsService;

    @Resource
    CmsAgencyPharmacyGoodsService cmsAgencyPharmacyGoodsService;

    @Resource
    SkuStockManageServiceImpl skuStockManageService;

    @Resource
    SkuInvoiceService skuInvoiceService;

    @Resource
    CmsUserServiceImpl cmsUserService;

    @Resource
    PharmacyGoodsService pharmacyGoodsService;

    @Resource
    ProductApplyServiceImpl productApplyService;

    @Resource
    HealthLogMongoRepository healthLogMongoRepository;

    @Resource
    ProductApplyMapper productApplyMapper;

    @Resource
    ProductApplyAttributeEntityMapper productApplyAttributeEntityMapper;

    @Resource
    CategoryAttributeItemMapper categoryAttributeItemMapper;

    /**
     * 老西药固定的发票编码
     */
    public static final String TAX_CODE = "3070202";

    @Value("${file.path.prefix}")
    private String filePath;

    /**
     * [老架构] - 中成药分类 id，p_category 表
     * -》select * from ehp.p_category where name = '中成药';
     *
     */
    @Value("${old.chinesePatent.id:1}")
    private Long oldChinesePatentId;

    /**
     * [新架构] - 中成药分类四级id
     */
    @Value("${new.chinesePatent.id}")
    public Long newChinesePatentBackId;

    /**
     * 初始化后台分类名称和id值(新架构表中的值) pms_product_backstage_category 表
     *  -》 select * from pms_product_backstage_category where category_name in ('中成药','西药') and category_level = 4;
     *
     * 示例:  categoryName.id.init = {'中成药':12,'西药':16}
     */
    @Value("#{${categoryName.id.init}}")
    private Map<String, Long> categoryNameAndIdMap;

    /**
     * 初始化老架构中,自营药店和互联网医院的对应关系
     * <p/>key=warehouseId,value=agencyId,从 p_warehouse 中获取
     * 示例:  warehouseId.agencyId.init = {89:1,90:2}
     */
    @Value("#{${warehouseId.agencyId.init}}")
    public Map<Long, Long> warehouseIdAgencyIdMap;

    /**
     * 互联网医院和店铺的对应关系
     * <p/>key=agencyId,value=storeId
     * 示例:  agencyId.storeId.init = {1:1,2:2}
     */
    @Value("#{${agencyId.storeId.init}}")
    public Map<Long, Long> agencyIdStoreIdMap;

    /**
     * 新老供应商的对照关系(包含三方药店和自营药房)
     * <p/>key=pharmacyId 原有的药房药店id,value=supplierId 供应商id
     * 示例:  pharmacyId.supplierId.init = {1:8,2:7,3:6,89:9,90:1}
     * -》 select * from ehp.p_warehouse;
     * -》 select * from ehp.p_pharmacy;
     */
    @Value("#{${pharmacyId.supplierId.init}}")
    public Map<Long, Long> pharmacyIdSupplierIdMap;

    /**
     * 老架构中的 原料分类和新架构中的id对应关系
     * 示例:  material.classification.init = {1:466,2:467,3:468,4:469,999:470}
     * -》select * from pms_medicine_classification where classification_type = 5;
     */
    @Value("#{${material.classification.init}}")
    private Map<Long, Long> materialClassificationMap;

    /**
     * 老架构中的 安全类别和新架构中的id对应关系
     * 示例:  security.classification.init = {1:463,2:464,999:465}
     * -》 select * from pms_medicine_classification where classification_type = 4;
     */
    @Value("#{${security.classification.init}}")
    private Map<Long, Long> securityClassificationIdMap;

    /**
     * 新架构中的四级后台分类id，和后台分类顶层id的对照关系，这里获取到的顶层id会去查询标签信息
     * 示例:  backId.topId.init = {12:9,16:13,999:17}
     * -》 select * from pms_product_backstage_category where category_level = 4 and category_name in ('中成药','西药');
     */
    @Value("#{${backId.topId.init}}")
    private Map<Long, Long> backIdTopIdMap;

    /**
     * 药品\健康用品属性,测试和线上环境一致,这里直接写死
     */
    public static final Map<Integer, String> MEDICINE_ATTRIBUTE = Maps.newHashMapWithExpectedSize(4);
    public static final Map<Integer, String> HEALTH_ATTRIBUTE = Maps.newHashMapWithExpectedSize(4);

    static {
        MEDICINE_ATTRIBUTE.put(1, "常用药");
        MEDICINE_ATTRIBUTE.put(2, "新特药I类");
        MEDICINE_ATTRIBUTE.put(3, "新特药II类");
        HEALTH_ATTRIBUTE.put(0, "主推");
        HEALTH_ATTRIBUTE.put(1, "常规");
    }

    /**
     * 要关注的表名,这里指要接收哪张表的 binlog
     *
     * @return 表名
     * @author liuqiuyi
     * @date 2022/11/11 14:43
     */
    @Override
    public String operationTableName() {
        return "p_sku";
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
    public List<PSku> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<PSku>>() {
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
    public void doInsert(List<PSku> data) {
        // 新增场景，直接处理
        data.forEach(this::doSaveOrUpdateProductMedicine);
    }

    /**
     * 执行更新操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doUpdate(List<PSku> data) {
        data.forEach(pSku -> {
            // 更新场景,反查一遍,获取最新的数据
            pSku = pSkuService.getById(pSku.getId());
            doSaveOrUpdateProductMedicine(pSku);
        });
    }

    public void doSaveOrUpdateProductMedicine(PSku pSku) {
        // 1.查询 p_product,区分是西药还是健康用品
        Long productId = pSku.getProductId();
        PProduct pProduct = productService.getById(productId);
        if (ObjectUtil.isNull(pProduct)) {
            log.error("商品不存在,参数为:{}", productId);
        }
        if (ObjectUtil.equal(PProduct.MEDICINE, pProduct.getType())) {
            // 保存或者更新西药
            Pair<WesternMedicineEntity, WesternMedicineSpecificationsEntity> medicinePair = executeMedicine(pProduct, pSku);
            // 保存店铺 sku
            executeSku(medicinePair, null, productId, pProduct.getType(), pSku);
        } else if (ObjectUtil.equal(PProduct.HEALTH, pProduct.getType())) {
            // 保存或者更新健康用品
            Pair<HealthMedicineEntity, HealthMedicineSpecificationsEntity> productPair = executeHealth(pProduct, pSku);
            // 保存店铺 sku
            executeSku(null, productPair, productId, pProduct.getType(), pSku);
        } else {
            log.info("虚拟商品已有,不需要同步，类型为：{},productId:{}", pProduct.getType(), productId);
        }
    }

    private void executeSku(Pair<WesternMedicineEntity, WesternMedicineSpecificationsEntity> medicinePair,
                            Pair<HealthMedicineEntity, HealthMedicineSpecificationsEntity> productPair,
                            Long productId,
                            Integer productType,
                            PSku pSku) {
        // 获取老sku的上下架时间
        HealthLogMongoRepository.UpOrDownTime upOrDownTime = healthLogMongoRepository.queryUpOrDownTimeByOldSkuId(pSku.getId());
        // 1.组装类型,编码等信息
        Integer skuType;
        String specCode;
        Long backCategoryId;
        WesternMedicineSpecificationsEntity medicineSpecificationsEntity = null;
        HealthMedicineEntity healthMedicineEntity = null;
        if (ObjectUtil.equal(PProduct.MEDICINE, productType)) {
            medicineSpecificationsEntity = medicinePair.getValue();
            specCode = medicineSpecificationsEntity.getSpecCode();
            backCategoryId = medicinePair.getKey().getBackstageCategoryId();

            if (ObjectUtil.equal(newChinesePatentBackId, backCategoryId)) {
                skuType = ProductTypeEnum.CHINESE_PATENT.getCode();
            } else {
                skuType = ProductTypeEnum.MEDICINE.getCode();
            }
        } else {
            healthMedicineEntity = productPair.getKey();
            backCategoryId = healthMedicineEntity.getBackstageCategoryId();
            specCode = productPair.getValue().getSpecCode();
            skuType = ProductTypeEnum.HEALTH.getCode();
        }
        // 获取sku在供应商中的进货价
        Map<Long, Long> supplierIdPriceMap = Maps.newHashMapWithExpectedSize(4);
        // 2.转换互联网医院id和供应商id
        Map<Long, Set<Long>> storeIdAndSupplierIdsMap = convertStoreAndSupplierId(pSku, supplierIdPriceMap);
        storeIdAndSupplierIdsMap = checkStoreIdAndSupplierIdsMap(pSku.getId(), storeIdAndSupplierIdsMap);
        // 3.保存店铺sku
        for (Map.Entry<Long, Set<Long>> setEntry : storeIdAndSupplierIdsMap.entrySet()) {
            Long storeId = setEntry.getKey();
            Set<Long> supplierIds = setEntry.getValue();
            StoreSkuInfoEntity storeSkuInfoEntity = StoreSkuInfoEntity.builder()
                    .skuType(skuType)
                    .skuName(pSku.getName())
                    .medicineCode(specCode)
                    .storeId(storeId)
                    .price(Long.valueOf(pSku.getSalePrice()))
                    .skuStatus(pSku.getStatus())
                    .supplierInfo(Lists.newArrayList(supplierIds))
                    .labelInfo(queryLabelInfo(productType, pSku, storeId, backCategoryId))
                    .backCategoryInfo(backCategoryId)
                    .oldSkuId(pSku.getId())
                    .oldSkuCode(pSku.getNumber())
                    .build();

            if (CollectionUtil.isEmpty(storeSkuInfoEntity.getSupplierInfo())) {
                storeSkuInfoEntity.setSkuStatus(UpOffEnum.DOWN.getCode());
            }

            String skuCode;
            if (ObjectUtil.equal(PProduct.MEDICINE, productType)) {
                skuCode = orderSnHelper.getNextSkuCode(ProductTypeEnum.MEDICINE, productId);
                storeSkuInfoEntity.setCreatedAt(medicineSpecificationsEntity.getCreatedAt());
                storeSkuInfoEntity.setCreatedBy(medicineSpecificationsEntity.getCreatedBy());
                storeSkuInfoEntity.setChangedAt(medicineSpecificationsEntity.getChangedAt());
                storeSkuInfoEntity.setChangedBy(medicineSpecificationsEntity.getChangedBy());
                storeSkuInfoEntity.setFrontCategoryInfo(buildNewForegroundCategoryId(productId));
            } else {
                skuCode = orderSnHelper.getNextSkuCode(ProductTypeEnum.HEALTH, productId);
                storeSkuInfoEntity.setCreatedAt(healthMedicineEntity.getCreatedAt());
                storeSkuInfoEntity.setCreatedBy(healthMedicineEntity.getCreatedBy());
                storeSkuInfoEntity.setChangedAt(healthMedicineEntity.getChangedAt());
                storeSkuInfoEntity.setChangedBy(healthMedicineEntity.getChangedBy());
                storeSkuInfoEntity.setFrontCategoryInfo(buildHealthNewForegroundCategoryId(productId));
            }
            storeSkuInfoEntity.setSkuCode(skuCode);
            storeSkuInfoEntity.setDownTime(upOrDownTime.getDownTime());
            storeSkuInfoEntity.setUpTime(upOrDownTime.getUpTime());

            // 3.更新或者保存
            productMedicineFacade.saveOrUpdateSku(storeSkuInfoEntity, storeId + "_" + pSku.getNumber());
            // 4.保存或者更新 ware 服务的 wms_sku_stock 表
            if (CollectionUtil.isNotEmpty(supplierIds)) {
                supplierIds.forEach(supplierId -> {
                    SkuStockManageEntity skuStockManageEntity = SkuStockManageEntity.builder()
                            .supplierId(supplierId)
                            .storeId(storeId)
                            .skuCode(storeSkuInfoEntity.getSkuCode())
                            .productDicCode(storeSkuInfoEntity.getMedicineCode())
                            .stockType(0)
                            .costPrice(supplierIdPriceMap.getOrDefault(supplierId, 0L))
                            .createdAt(storeSkuInfoEntity.getCreatedAt())
                            .createdBy(storeSkuInfoEntity.getCreatedBy())
                            .changedAt(storeSkuInfoEntity.getChangedAt())
                            .changedBy(storeSkuInfoEntity.getChangedBy())
                            .build();
                    skuStockManageService.saveOrUpdateSkuStock(skuStockManageEntity, skuStockManageEntity.getSkuCode() + "_" + skuStockManageEntity.getSupplierId());
                });
            }
        }
    }

    /**
     * 如果sku没有供应商，给一个默认的返回值
     * <p/> 这种算兜底策略，防止问题数据
     *
     * @author liuqiuyi
     * @date 2024/4/10 16:59
     */
    private Map<Long, Set<Long>> checkStoreIdAndSupplierIdsMap(Long oldSkuId, Map<Long, Set<Long>> storeIdAndSupplierIdsMap) {
        if (CollectionUtil.isEmpty(storeIdAndSupplierIdsMap)) {
            log.error("该sku未找到关联的互联网医院或者供应商信息，可能是问题数据，请检查！老的skuId为：{}", oldSkuId);
            storeIdAndSupplierIdsMap = Maps.newHashMapWithExpectedSize(4);
            storeIdAndSupplierIdsMap.put(1L, Sets.newHashSet());
            storeIdAndSupplierIdsMap.put(2L, Sets.newHashSet());
            return storeIdAndSupplierIdsMap;
        }
        if (!storeIdAndSupplierIdsMap.containsKey(1L)) {
            storeIdAndSupplierIdsMap.put(1L, Sets.newHashSet());
        }
        if (!storeIdAndSupplierIdsMap.containsKey(2L)) {
            storeIdAndSupplierIdsMap.put(2L, Sets.newHashSet());
        }
        return storeIdAndSupplierIdsMap;
    }

    private Pair<HealthMedicineEntity, HealthMedicineSpecificationsEntity> executeHealth(PProduct pProduct, PSku pSku) {
        // 1.组装 pms_health_medicine 新架构参数
        HealthMedicineEntity healthMedicineEntity = new HealthMedicineEntity();
        healthMedicineEntity.setMedicineCode(pProduct.getNumber());
        healthMedicineEntity.setFullName(pProduct.getName());
        healthMedicineEntity.setPinyinAcronyms(pProduct.getPinyin());
        healthMedicineEntity.setCommonName(pProduct.getCommonName());
        healthMedicineEntity.setBrandName(pProduct.getBrandName());
        healthMedicineEntity.setApprovalNumber(pProduct.getApprovalNumber());
        healthMedicineEntity.setProductionEnterprise(pProduct.getProductionEnterprise());
        healthMedicineEntity.setCreatedAt(DateUtil.dateToLocalDateTime(pProduct.getCreatedAt()));
        healthMedicineEntity.setCreatedBy(cmsUserService.getUserIdByCmsName(pProduct.getCreatedBy()));
        healthMedicineEntity.setChangedAt(DateUtil.dateToLocalDateTime(pProduct.getChangedAt()));
        healthMedicineEntity.setChangedBy(cmsUserService.getUserIdByCmsName(pProduct.getChangedBy()));

        // 2.组装 pms_health_medicine_specifications 新架构参数
        HealthMedicineSpecificationsEntity healthMedicineSpecificationsEntity = new HealthMedicineSpecificationsEntity();
        healthMedicineSpecificationsEntity.setSpecCode(pSku.getNumber());
        healthMedicineSpecificationsEntity.setPackingSpec(pSku.getPackingSpec());
        healthMedicineSpecificationsEntity.setSuggestedRetailPrice(Long.valueOf(pSku.getSalePrice()));
        // 查询 sku_image
        List<MedicineImageRequest> imageList = getMedicineImageRequests(pSku.getId(), PProduct.HEALTH);
        healthMedicineSpecificationsEntity.setSpecImageInfo(JSONUtil.toJsonStr(imageList));
        healthMedicineSpecificationsEntity.setCreatedAt(healthMedicineEntity.getCreatedAt());
        healthMedicineSpecificationsEntity.setCreatedBy(healthMedicineEntity.getCreatedBy());
        healthMedicineSpecificationsEntity.setChangedAt(healthMedicineEntity.getChangedAt());
        healthMedicineSpecificationsEntity.setChangedBy(healthMedicineEntity.getChangedBy());

        // 查询分类
        ProductCategory productCategory = productCategoryService.queryByProductIdAndStatus(pProduct.getId());
        healthMedicineEntity.setBackstageCategoryId(productCategory.getCategoryId());
        // 3.健康用品的发票税率维护
        SkuInvoiceEntity skuInvoiceEntity = skuInvoiceService.queryBySkuId(pSku.getId());
        ProductInvoiceConfigEntity invoiceConfigEntity = null;
        if (ObjectUtil.isNotNull(skuInvoiceEntity)) {
            Long topId = backIdTopIdMap.getOrDefault(999L, 0L);
            invoiceConfigEntity = ProductInvoiceConfigEntity.builder()
                    .backCategoryId(topId)
                    .invoiceType(1)
                    .specCode(healthMedicineSpecificationsEntity.getSpecCode())
                    .invoiceCode(skuInvoiceEntity.getInvoiceCode())
                    .taxRate(skuInvoiceEntity.getTaxRate())
                    .build();
        }
        // 4.保存健康用品的动态属性值
        List<MedicineDynamicsAttributeEntity> medicineDynamicsAttributeEntityList = buildMedicineDynamicsAttributeEntityList(pProduct.getId(), healthMedicineEntity.getMedicineCode());
        // 5.更新或者保存
        productMedicineFacade.saveOrUpdateProduct(healthMedicineEntity, healthMedicineSpecificationsEntity, invoiceConfigEntity, medicineDynamicsAttributeEntityList, pSku.getNumber());
        return new Pair<>(healthMedicineEntity, healthMedicineSpecificationsEntity);
    }

    private List<MedicineDynamicsAttributeEntity> buildMedicineDynamicsAttributeEntityList(Long productId, String medicineCode) {
        // 1.根据productId查询p_product_apply表，得到apply_id
        LambdaQueryWrapper<ProductApply> queryWrapper = new LambdaQueryWrapper<ProductApply>().eq(ProductApply::getProductId, productId).orderByDesc(ProductApply::getId).last("limit 1");
        ProductApply productApply = productApplyMapper.selectOne(queryWrapper);
        if (ObjectUtil.isEmpty(productApply)) {
            log.warn("根据productId获取p_product_apply失败，未找到数据，不迁移健康用品动态属性，productId为：{}", productId);
            return Lists.newArrayList();
        }
        // 2.查询老的p_product_apply_attribute表,获取动态属性项的值和attribute_item_id
        LambdaQueryWrapper<ProductApplyAttributeEntity> lambdaQueryWrapper = new LambdaQueryWrapper<ProductApplyAttributeEntity>().eq(ProductApplyAttributeEntity::getApplyId, productApply.getId());
        Map<Long, String> attributeItemIdValueMap = productApplyAttributeEntityMapper.selectList(lambdaQueryWrapper).stream().collect(Collectors.toMap(ProductApplyAttributeEntity::getAttributeItemId, ProductApplyAttributeEntity::getAttributeValue, (v1, v2) -> v1));
        if (CollectionUtil.isEmpty(attributeItemIdValueMap)) {
            log.warn("根据productId获取p_product_apply_attribute失败，未找到数据，不迁移健康用品动态属性，productId为：{}", productId);
            return Lists.newArrayList();
        }
        // 3.获取动态属性项的值
        Map<Long, CategoryAttributeItemEntity> attributeItemIdAttributeIdMap = categoryAttributeItemMapper.selectBatchIds(attributeItemIdValueMap.keySet()).stream().collect(Collectors.toMap(CategoryAttributeItemEntity::getId, dto -> dto, (v1, v2) -> v1));
        // 4.组装新数据
        List<MedicineDynamicsAttributeEntity> resultList = Lists.newArrayListWithCapacity(attributeItemIdAttributeIdMap.size());
        attributeItemIdValueMap.forEach((attributeItemId, value) -> {
            MedicineDynamicsAttributeEntity medicineDynamicsAttributeEntity = new MedicineDynamicsAttributeEntity();
            CategoryAttributeItemEntity categoryAttributeItemEntity = attributeItemIdAttributeIdMap.get(attributeItemId);
            if (ObjectUtil.isNull(categoryAttributeItemEntity)) {
                log.warn("根据attributeItemId未获取到动态属性值，可能是问题数据，productId：{}，attributeItemId：{}", productId, attributeItemId);
                return;
            }
            medicineDynamicsAttributeEntity.setMedicineCode(medicineCode);
            medicineDynamicsAttributeEntity.setCategoryId(categoryAttributeItemEntity.getCategoryId());
            medicineDynamicsAttributeEntity.setAttributeId(categoryAttributeItemEntity.getAttributeId());
            medicineDynamicsAttributeEntity.setAttributeValue(value);
            resultList.add(medicineDynamicsAttributeEntity);
        });
        return resultList;
    }

    private Pair<WesternMedicineEntity, WesternMedicineSpecificationsEntity> executeMedicine(PProduct pProduct, PSku pSku) {
        // 1.查询药材信息
        Long productId = pProduct.getId();
        PMedicine pMedicine = medicineService.queryByProductId(productId);
        // 2.组装 pms_western_medicine 新架构参数
        WesternMedicineEntity westernMedicineEntity = BeanUtil.copyProperties(pMedicine, WesternMedicineEntity.class, "createdBy", "changedBy");
        westernMedicineEntity.setPinyinAcronyms(pProduct.getPinyin());
        westernMedicineEntity.setMedicineCode(pMedicine.getNumber());
        westernMedicineEntity.setFullName(pMedicine.getName());
        westernMedicineEntity.setMedicineName(pMedicine.getDrugName());
        westernMedicineEntity.setCreatedAt(DateUtil.dateToLocalDateTime(pMedicine.getCreatedAt()));
        westernMedicineEntity.setCreatedBy(cmsUserService.getUserIdByCmsName(pMedicine.getCreatedBy()));
        westernMedicineEntity.setChangedAt(DateUtil.dateToLocalDateTime(pMedicine.getChangedAt()));
        westernMedicineEntity.setChangedBy(cmsUserService.getUserIdByCmsName(pMedicine.getChangedBy()));

        // 分类信息 json
        Long materialClassificationId = materialClassificationMap.get(Long.valueOf(pMedicine.getMaterialType()));
        if (ObjectUtil.isNull(materialClassificationId)) {
            materialClassificationId = materialClassificationMap.get(999L);
        }
        Long securityClassificationId = securityClassificationIdMap.get(Long.valueOf(pMedicine.getNmpaType()));
        if (ObjectUtil.isNull(securityClassificationId)) {
            securityClassificationId = securityClassificationIdMap.get(999L);
        }

        MedicineClassificationInfoEntity medicineClassificationInfoEntity = MedicineClassificationInfoEntity.builder()
                .securityClassificationId(securityClassificationId)
                .pharmacologyClassificationId(pMedicine.getPharmacologyClassificationId())
                .agentClassificationId(pMedicine.getAgentClassificationId())
                .drugClassificationId(pMedicine.getDrugClassificationId())
                .materialsClassificationId(materialClassificationId)
                .build();
        westernMedicineEntity.setMedicineClassificationInfo(JSONUtil.toJsonStr(medicineClassificationInfoEntity));
        // 后台分类,西药分类会有多个,这里需要注意中成药的分类,如果不是中成药就是西药
        Optional<MedicineCategory> chinesePatentOpt = medicineCategoryService.queryByProductIdAndStatus(productId).stream()
                .filter(medicineCategory -> ObjectUtil.equals(oldChinesePatentId, medicineCategory.getCategoryId()))
                .findFirst();
        Long backstageCategoryId = chinesePatentOpt.isPresent() ? categoryNameAndIdMap.get(ProductTypeEnum.CHINESE_PATENT.getValue()) : categoryNameAndIdMap.get(ProductTypeEnum.MEDICINE.getValue());
        westernMedicineEntity.setBackstageCategoryId(backstageCategoryId);
        // 3. 组装 pms_western_medicine_instructions 新架构参数
        WesternMedicineInstructionsEntity westernMedicineInstructionsEntity = BeanUtil.copyProperties(pMedicine, WesternMedicineInstructionsEntity.class, "createdBy", "changedBy");
        westernMedicineInstructionsEntity.setMedicineStorage(pMedicine.getStorage());
        westernMedicineInstructionsEntity.setListingLicensee(pMedicine.getListingPermitHolder());
        westernMedicineInstructionsEntity.setCreatedAt(westernMedicineEntity.getCreatedAt());
        westernMedicineInstructionsEntity.setCreatedBy(westernMedicineEntity.getCreatedBy());
        westernMedicineInstructionsEntity.setChangedAt(westernMedicineEntity.getChangedAt());
        westernMedicineInstructionsEntity.setChangedBy(westernMedicineEntity.getChangedBy());

        // 4.组装 pms_western_medicine_specifications 新架构参数
        WesternMedicineSpecificationsEntity westernMedicineSpecificationsEntity = BeanUtil.copyProperties(pSku, WesternMedicineSpecificationsEntity.class, "createdBy", "changedBy");
        westernMedicineSpecificationsEntity.setCreatedAt(DateUtil.dateToLocalDateTime(pSku.getCreatedAt()));
        westernMedicineSpecificationsEntity.setCreatedBy(cmsUserService.getUserIdByCmsName(pSku.getCreatedBy()));
        westernMedicineSpecificationsEntity.setChangedAt(DateUtil.dateToLocalDateTime(pSku.getChangedAt()));
        westernMedicineSpecificationsEntity.setChangedBy(cmsUserService.getUserIdByCmsName(pSku.getCreatedBy()));
        westernMedicineSpecificationsEntity.setSpecCode(pSku.getNumber());
        westernMedicineSpecificationsEntity.setSpecName(pSku.getPackingSpec());
        westernMedicineSpecificationsEntity.setStandardSpecCode(pSku.getNationalDrugCode());
        westernMedicineSpecificationsEntity.setPackingSpec(pSku.getSpecification());
        westernMedicineSpecificationsEntity.setSuggestedRetailPrice(Long.valueOf(pSku.getSalePrice()));
        // 查询 sku_image
        List<MedicineImageRequest> imageList = getMedicineImageRequests(pSku.getId(), PProduct.MEDICINE);
        westernMedicineSpecificationsEntity.setSpecImageInfo(JSONUtil.toJsonStr(imageList));
        // 5.用药频次
        MedicineUsageEntity medicineUsageEntity = null;
        MedicineDefaultUsageEntity medicineDefaultUsageEntity = medicineDefaultUsageService.queryBySkuId(pSku.getId());
        if (ObjectUtil.isNotNull(medicineDefaultUsageEntity)) {
            medicineUsageEntity = BeanUtil.copyProperties(medicineDefaultUsageEntity, MedicineUsageEntity.class, "createdBy", "changedBy");
            medicineUsageEntity.setCreatedAt(DateUtil.dateToLocalDateTime(medicineDefaultUsageEntity.getCreatedAt()));
            medicineUsageEntity.setCreatedBy(cmsUserService.getUserIdByCmsName(medicineDefaultUsageEntity.getCreatedBy()));
            medicineUsageEntity.setChangedAt(DateUtil.dateToLocalDateTime(medicineDefaultUsageEntity.getChangedAt()));
            medicineUsageEntity.setChangedBy(cmsUserService.getUserIdByCmsName(medicineDefaultUsageEntity.getCreatedBy()));
        }
        // 6.西药的发票税率维护
        SkuInvoiceEntity skuInvoiceEntity = skuInvoiceService.queryBySkuId(pSku.getId());
        Long topId = backIdTopIdMap.getOrDefault(westernMedicineEntity.getBackstageCategoryId(), 0L);
        ProductInvoiceConfigEntity invoiceConfigEntity = ProductInvoiceConfigEntity.builder()
                .backCategoryId(topId)
                .invoiceType(1)
                .specCode(westernMedicineSpecificationsEntity.getSpecCode())
                .invoiceCode(ObjectUtil.isNull(skuInvoiceEntity) ? TAX_CODE : skuInvoiceEntity.getInvoiceCode())
                .taxRate(ObjectUtil.isNull(skuInvoiceEntity) ? 0 : skuInvoiceEntity.getTaxRate())
                .build();
        // 7.更新或者保存
        productMedicineFacade.saveOrUpdateMedicine(westernMedicineEntity, westernMedicineInstructionsEntity, westernMedicineSpecificationsEntity, medicineUsageEntity, invoiceConfigEntity, pSku.getNumber());
        return new Pair<>(westernMedicineEntity, westernMedicineSpecificationsEntity);
    }

    /**
     * 根据老的 productId 查询最新的前台分类 id 集合
     *
     * @author liuqiuyi
     * @date 2024/2/1 16:25
     */
    private List<Long> buildNewForegroundCategoryId(Long productId) {
        Set<Long> categoryIds = medicineCategoryService.queryByProductIdAndStatus(productId).stream().map(MedicineCategory::getCategoryId).collect(Collectors.toSet());
        Set<String> categoryNameList = categoryService.queryByIds(categoryIds).stream().map(Category::getName).collect(Collectors.toSet());
        return productForegroundCategoryService.getNewForegroundCategoryId(categoryNameList);
    }

    /**
     * 健康用品，根据老的 productId 查询最新的前台分类 id 集合
     *
     * @author liuqiuyi
     * @date 2024/2/1 16:25
     */
    private List<Long> buildHealthNewForegroundCategoryId(Long productId) {
        // 1.健康用品从 p_product_apply 中获取分类
        ProductApply productApply = productApplyService.getByProductId(productId);
        if (ObjectUtil.isNull(productApply)) {
            log.warn("根据老的productId未获取到健康用品的申请信息，前台分类id默认为空，productId：{}", productId);
            return Lists.newArrayList();
        }
        // 2.获取所属分类的顶级分类
        Long categoryId = productApply.getCategoryId();
        Category category = categoryService.getById(categoryId);
        Long topId = Optional.ofNullable(category).map(dto -> Long.valueOf(dto.getIdPath().split(",")[0])).orElse(-1L);
        // 3.根据 topId 在查询一次，获取top分类名称
        String topCategoryName = Optional.ofNullable(categoryService.getById(topId)).map(Category::getName).orElse("");
        return productForegroundCategoryService.getNewForegroundCategoryId(topCategoryName);
    }

    /**
     * 获取图片，转成新架构中的json格式
     *
     * @author liuqiuyi
     * @date 2024/1/31 11:10
     */
    private List<MedicineImageRequest> getMedicineImageRequests(Long skuId, Integer productType) {
        return skuImageService.listBySkuId(skuId).stream().map(skuImageEntity -> {
            MedicineImageRequest medicineImageRequest = new MedicineImageRequest();
            medicineImageRequest.setType(skuImageEntity.getType());
            String imagePath = "";
            try {
                if (ObjectUtil.equal(PProduct.MEDICINE, productType)) {
                    imagePath = filePath + "/s" + skuImageEntity.getPath();
                } else {
                    String split = skuImageEntity.getPath().split("/")[2];
                    imagePath = filePath + "/s/temp/" + split;
                }
            } catch (Exception e) {
                log.error("转换图片信息失败，请检查元数据，oldSkuId为：{}", skuId, e);
            }
            medicineImageRequest.setImagePath(imagePath);
            return medicineImageRequest;
        }).collect(Collectors.toList());
    }

    /**
     * 老的 oldSkuId,在数据上是会同时存在药房或者药店的
     *
     * @author liuqiuyi
     * @date 2024/2/4 16:53
     */
    private Map<Long, Set<Long>> convertStoreAndSupplierId(PSku pSku, Map<Long, Long> supplierIdPriceMap) {
        Long oldSkuId = pSku.getId();
        Map<Long, Set<Long>> storeIdSupplierIdsMap = Maps.newHashMapWithExpectedSize(4);
        // 1.判断sku是否在自营药房上架
        List<WarehouseGoodsEntity> warehouseGoodsEntityList = warehouseGoodsService.queryBySkuId(oldSkuId);
        if (CollectionUtil.isNotEmpty(warehouseGoodsEntityList)) {
            Set<Long> warehouseIds = warehouseGoodsEntityList.stream().map(WarehouseGoodsEntity::getWarehouseId).collect(Collectors.toSet());
            // 自营药房和互联网医院是一对一的
            warehouseIds.forEach(warehouseId -> {
                // 店铺对照
                Long agencyId = warehouseIdAgencyIdMap.get(warehouseId);
                Long storeId = agencyIdStoreIdMap.get(agencyId);
                // 供应商对照
                Long supplierId = pharmacyIdSupplierIdMap.get(warehouseId);
                if (ObjectUtil.isNotNull(storeId) && ObjectUtil.notEqual(storeId, 0L)
                        && ObjectUtil.isNotNull(supplierId) && ObjectUtil.notEqual(supplierId, 0L)) {
                    storeIdSupplierIdsMap.putIfAbsent(storeId, Sets.newHashSet());
                    storeIdSupplierIdsMap.get(storeId).add(supplierId);
                    // 自营的药，成本价统一为 0
                    supplierIdPriceMap.put(supplierId, 0L);
                }
            });
        }
        // 2.sku在三方药店上架,需要查询三方药店的屏蔽商品逻辑
        List<CmsAgencyPharmacyGoodsEntity> cmsAgencyPharmacyGoodsEntityList = cmsAgencyPharmacyGoodsService.queryBySkuId(oldSkuId);
        if (CollectionUtil.isEmpty(cmsAgencyPharmacyGoodsEntityList)) {
            return storeIdSupplierIdsMap;
        }
        // 查询进货价
        Map<Long, Long> pharmacyIdPriceMap = pharmacyGoodsService.queryBySkuId(oldSkuId).stream().collect(Collectors.toMap(PharmacyGoodsEntity::getPharmacyId, PharmacyGoodsEntity::getPurchasePrice, (v1, v2) -> v1));
        // 组装
        cmsAgencyPharmacyGoodsEntityList.forEach(cmsAgencyPharmacyGoodsEntity -> {
            Long agencyId = cmsAgencyPharmacyGoodsEntity.getAgencyId();
            Long pharmacyId = cmsAgencyPharmacyGoodsEntity.getPharmacyId();
            // 店铺对照
            Long storeId = agencyIdStoreIdMap.get(agencyId);
            // 供应商对照
            Long supplierId = pharmacyIdSupplierIdMap.get(pharmacyId);
            if (ObjectUtil.isNotNull(storeId) && ObjectUtil.notEqual(storeId, 0L)
                    && ObjectUtil.isNotNull(supplierId) && ObjectUtil.notEqual(supplierId, 0L)) {
                storeIdSupplierIdsMap.putIfAbsent(storeId, Sets.newHashSet());
                storeIdSupplierIdsMap.get(storeId).add(supplierId);
            }
            supplierIdPriceMap.put(supplierId, pharmacyIdPriceMap.getOrDefault(pharmacyId, 0L));
        });
        return storeIdSupplierIdsMap;
    }

    /**
     * 将老的药品属性转换为新的标签信息
     *
     * @author liuqiuyi
     * @date 2024/2/4 14:28
     */
    private List<Long> queryLabelInfo(Integer productType, PSku pSku, Long storeId, Long backCategoryId) {
        // 注意要找到后台分类的一级分类，这里传入的是四级
        if (ObjectUtil.equal(PProduct.MEDICINE, productType)) {
            Long topId = backIdTopIdMap.getOrDefault(backCategoryId, 0L);
            // 西药查询 p_medicine 表
            PMedicine pMedicine = medicineService.queryByProductId(pSku.getProductId());
            return Optional.ofNullable(labelInfoService.queryByStoreIdAndName(MEDICINE_ATTRIBUTE.get(pMedicine.getMedicineAttributeId()), storeId, topId))
                    .map(labelInfoEntity -> Lists.newArrayList(labelInfoEntity.getId()))
                    .orElse(Lists.newArrayList());
        } else {
            // 健康用品配置项中固定写死
            Long topId = backIdTopIdMap.getOrDefault(999L, 0L);
            // 健康用品查询 p_sku 表
            return Optional.ofNullable(labelInfoService.queryByStoreIdAndName(HEALTH_ATTRIBUTE.get(pSku.getCommAttribute()), storeId, topId))
                    .map(labelInfoEntity -> Lists.newArrayList(labelInfoEntity.getId()))
                    .orElse(Lists.newArrayList());
        }
    }

    /**
     * 执行删除操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doDelete(List<PSku> data) {
        log.error("暂不执行 delete 操作,入参为:{}", JSONUtil.toJsonStr(data));
    }
}
