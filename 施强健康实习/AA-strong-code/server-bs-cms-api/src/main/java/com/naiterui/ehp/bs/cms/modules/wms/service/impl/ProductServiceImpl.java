package com.naiterui.ehp.bs.cms.modules.wms.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.b2c.cms.CmsSkuBO;
import com.naiterui.ehp.bp.bo.b2c.cms.ProductBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bs.cms.common.constants.DictContants;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.constants.WarehousePharmacyConstants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ChineseToPinyinUtils;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.PageResult;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.WarehouseGoods;
import com.naiterui.ehp.bs.cms.modules.pharmacy.mapper.WarehouseGoodsMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IRecomFeignClient;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Product;
import com.naiterui.ehp.bs.cms.modules.wms.entity.ProductCategory;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Sku;
import com.naiterui.ehp.bs.cms.modules.wms.entity.SkuInvoice;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.*;
import com.naiterui.ehp.bs.cms.modules.wms.service.IProductService;
import com.naiterui.ehp.bs.cms.modules.wms.service.ISkuService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.MedicineCategoryVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.MedicineSkuVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductExcelVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductSkuVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@DS(DsName.EHP)
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

    private static final String SERIAL_NUMBER_REDIS_KEY = CommonConstant.REDIS_PRE_CMS + "health_product_serial_number";
    private static final String[] NMPT_TYPE_STR = new String[]{"", "处方药", "otc", "其他"};
    private static final String[] TYPE_STR = new String[]{"", "药品", "保健品"};
    private static final String[] MIDICINE_STR = new String[]{"", "常用药", "新特药I类", "新特药II类"};
    @Autowired
    private IDictService iDictService;
    @Autowired
    private ProductCategoryMapper productCategoryMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private SkuMapper skuMapper;
    @Autowired
    private WarehouseGoodsMapper warehouseGoodsMapper;
    @Autowired
    private SkuInvoiceMapper skuInvoiceMapper;
    @Autowired
    private ISkuService skuService;
    @Autowired
    private IRecomFeignClient recomFeignClient;

    @Override
    public PageVO<ProductVO> queryPage(PageParamsVO pageParamsVO, ProductVO productVO) {

        QueryWrapper<ProductVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, productVO);
        Long categoryId = productVO.getCategoryId();
        Long pharmacyId = productVO.getWpId();
        Integer pharmacyType = productVO.getWpType();
        IPage<ProductVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper, categoryId, pharmacyId, pharmacyType);
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_MEDICINE_ATTRIBUTES);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        //增加药品属性
        page.getRecords().forEach(r -> {
            if (null != r.getMedicineAttributeId()) {
                r.setMedicineAttributeStr(MIDICINE_STR[r.getMedicineAttributeId()]);
                List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(r.getMedicineAttributeId()));
                if (!CollectionUtils.isEmpty(dictVOs)) {
                    r.setMedicineAttributeStr(dictVOs.get(0).getValue());
                }
            }
        });
        Set<Long> productIdSet = page.getRecords().stream().map(ProductVO::getId).collect(Collectors.toSet());
        if (!CollectionUtils.isEmpty(productIdSet)) {
            //增加展示分类名称
            List<MedicineCategoryVO> medicineCategoryVOList = baseMapper.getMedicineCategoryNameList(productIdSet);
            Map<Long, List<String>> medicineCategoryMap = medicineCategoryVOList.stream().collect(Collectors.groupingBy(
                    MedicineCategoryVO::getProductId, Collectors.mapping(MedicineCategoryVO::getName, Collectors.toList())));
            page.getRecords().forEach(r -> r.setCategoryNameList(medicineCategoryMap.get(r.getId())));
            //增加药房、药店展示
            List<MedicineCategoryVO> medicineWarehouseVOList = baseMapper.getMedicineWarehouseNameList(productIdSet);
            Map<Long, List<String>> medicineWarehouseMap = medicineWarehouseVOList.stream().collect(Collectors.groupingBy(
                    MedicineCategoryVO::getProductId, Collectors.mapping(MedicineCategoryVO::getName, Collectors.toList())));
            page.getRecords().forEach(r -> r.setWpNameList(medicineWarehouseMap.get(r.getId())));

            List<MedicineCategoryVO> medicinePharmacyVOList = baseMapper.getMedicinePharmacyNameList(productIdSet);
            Map<Long, List<String>> medicinePharmacyMap = medicinePharmacyVOList.stream().collect(Collectors.groupingBy(
                    MedicineCategoryVO::getProductId, Collectors.mapping(MedicineCategoryVO::getName, Collectors.toList())));
            for (ProductVO record : page.getRecords()) {
                if (CollectionUtils.isEmpty(record.getWpNameList())) {
                    record.setWpNameList(medicinePharmacyMap.get(record.getId()));
                } else {
                    if (!CollectionUtils.isEmpty(medicinePharmacyMap.get(record.getId()))) {
                        record.getWpNameList().addAll(medicinePharmacyMap.get(record.getId()));
                    }
                }
            }
        }
        return PageVO.toPageVo(page);
    }

    @Override
    public void export(PageParamsVO pageParamsVO, ProductVO productVO, HttpServletRequest request, HttpServletResponse response) throws IOException {
        QueryWrapper<ProductVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, productVO);
        Long categoryId = productVO.getCategoryId();
        Long pharmacyId = productVO.getWpId();
        Integer pharmacyType = productVO.getWpType();

        List<ProductExcelVO> allProductList = this.baseMapper.getAllProduct(entityWrapper, categoryId, pharmacyId, pharmacyType);
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_MEDICINE_ATTRIBUTES);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        //增加药品属性
        allProductList.forEach(r -> {
            r.setMedicineAttributeStr(MIDICINE_STR[r.getMedicineAttributeId()]);
            List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(r.getMedicineAttributeId()));
            if (!CollectionUtils.isEmpty(dictVOs)) {
                r.setMedicineAttributeStr(dictVOs.get(0).getValue());
            }
        });
        Set<Long> productIdSet = allProductList.stream().map(ProductExcelVO::getId).collect(Collectors.toSet());
        if (!CollectionUtils.isEmpty(productIdSet)) {
            //增加展示分类名称
            List<MedicineCategoryVO> medicineCategoryVOList = baseMapper.getMedicineCategoryNameList(productIdSet);
            Map<Long, List<String>> medicineCategoryMap = medicineCategoryVOList.stream().collect(Collectors.groupingBy(
                    MedicineCategoryVO::getProductId, Collectors.mapping(MedicineCategoryVO::getName, Collectors.toList())));
            allProductList.forEach(r -> r.setCategoryNameList(medicineCategoryMap.get(r.getId())));
            //增加药房、药店展示
            List<MedicineCategoryVO> medicineWarehouseVOList = baseMapper.getMedicineWarehouseNameList(productIdSet);
            Map<Long, List<String>> medicineWarehouseMap = medicineWarehouseVOList.stream().collect(Collectors.groupingBy(
                    MedicineCategoryVO::getProductId, Collectors.mapping(MedicineCategoryVO::getName, Collectors.toList())));
            allProductList.forEach(r -> r.setWpNameList(medicineWarehouseMap.get(r.getId())));
            List<MedicineCategoryVO> medicinePharmacyVOList = baseMapper.getMedicinePharmacyNameList(productIdSet);
            Map<Long, List<String>> medicinePharmacyMap = medicinePharmacyVOList.stream().collect(Collectors.groupingBy(
                    MedicineCategoryVO::getProductId, Collectors.mapping(MedicineCategoryVO::getName, Collectors.toList())));
            for (ProductExcelVO record : allProductList) {
                if (CollectionUtils.isEmpty(record.getWpNameList())) {
                    record.setWpNameList(medicinePharmacyMap.get(record.getId()));
                } else {
                    if (!CollectionUtils.isEmpty(medicinePharmacyMap.get(record.getId()))) {
                        record.getWpNameList().addAll(medicinePharmacyMap.get(record.getId()));
                    }
                    String wpNameStr = CollectionUtil.join(Sets.newHashSet(record.getWpNameList()), ",");
                    record.setWpNameStr(wpNameStr);
                }
                if (!CollectionUtils.isEmpty(record.getCategoryNameList())) {
                    record.setCategoryNameStr(record.getCategoryNameList().get(0));
                }
                record.setProductTypeStr(TYPE_STR[record.getType().intValue()]);
                record.setNmpaTypeStr(NMPT_TYPE_STR[record.getNmpaType().intValue()]);

            }
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("商品列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ProductExcelVO.class).sheet("商品列表").doWrite(allProductList);
    }

    private QueryWrapper<ProductVO> buildEntityWrapper(PageParamsVO pageParamsVO, ProductVO productVO) {
        QueryWrapper<ProductVO> entityWrapper = new QueryWrapper<>();
        //分页查询
        if (pageParamsVO != null) {
            entityWrapper = pageParamsVO.getEntityWrapper("t");
            ;
        }
        //商品编号
        String number = productVO.getNumber();
        entityWrapper.eq(StringUtils.isNotBlank(number), "t.number", number);

        //商品名称
        String name = productVO.getName();
        entityWrapper.like(StringUtils.isNotBlank(name), "t.name", name);

        //品牌名称
        String brandName = productVO.getBrandName();
        entityWrapper.like(StringUtils.isNotBlank(brandName), "t.brand_name", brandName);

        //品类
        Long type = productVO.getType();
        entityWrapper.eq(type != null, "t.type", type);

        //药理分类
        Long classificationId = productVO.getClassificationId();
        entityWrapper.eq(classificationId != null, "pc.id", classificationId);

        //是否关联sku
        Integer relationSku = productVO.getRelationSku();
        if (relationSku != null) {
            if (relationSku.equals(0)) {
                entityWrapper.eq("t.relation_sku", 0);
            } else {
                entityWrapper.gt("t.relation_sku", 0);
            }
        }

        //资料是否完整
        Integer dataIntegrity = productVO.getDataIntegrity();
        entityWrapper.eq(dataIntegrity != null, "t.data_integrity", dataIntegrity);

        List<Long> productIds = productVO.getProductIds();
        entityWrapper.in(!CollectionUtils.isEmpty(productIds), "t.id", productIds);

        entityWrapper.eq("t.valid", 1);
        entityWrapper.eq("t.type", 1);
        Long categoryId = productVO.getCategoryId();
        entityWrapper.eq(categoryId != null, "pmc.category_id", categoryId);
        entityWrapper.eq(categoryId != null, "pmc.invalid", 0);
        Long pharmacyId = productVO.getWpId();
        Integer pharmacyType = productVO.getWpType();
        entityWrapper.eq(pharmacyId != null && pharmacyType == WarehousePharmacyConstants.WAREHOUSE_TYPE, "pwg.warehouse_id", pharmacyId);
        entityWrapper.eq(pharmacyId != null && pharmacyType == WarehousePharmacyConstants.PHARMACY_TYPE, "ppg.pharmacy_id", pharmacyId);
        entityWrapper.eq(pharmacyId != null && pharmacyType == WarehousePharmacyConstants.PHARMACY_TYPE, "ppg.status", 0);
        return entityWrapper;
    }

    private static String generateProductNumber() {
        // 生成规则：健康用品编码以H开头 + 建码日期六位：年后两位+月份+日期（190520）+ 5位顺序码，例如：H19052000001
        StringBuilder number = new StringBuilder();
        number.append("H");
        number.append(DateUtils.parseDateToString(new Date(), "yyMMdd"));
        long serialNumber = RedisUtil.keyOps().incr(SERIAL_NUMBER_REDIS_KEY);
        number.append(String.format("%05d", serialNumber));
        log.debug("生成商品编码:{}", number);
        return number.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Product save(ProductVO productVO) throws BusinessException {
        String name = productVO.getName();
        if (StringUtils.isBlank(name)) {
            throw new BusinessException("商品名称不能为空");
        }
        //商品名称拼音首字母
        String chineseName = name.replaceAll("[^\\u4e00-\\u9fa5]", "");
        String pinyin = ChineseToPinyinUtils.convertFirstLetter(chineseName);

        Long productId = productVO.getId();
        boolean isNew = productId == null;
        Product entity = null;
        if (isNew) {
            //新增
            entity = new Product();
            BeanUtils.copyProperties(productVO, entity);
            entity.setPinyin(pinyin);
            entity.setClassificationId(0);
            entity.setDataIntegrity(0);
            entity.setNmpaType(0);
            entity.setValid(1);
            entity.setType(Product.TYPE_HEALTH);
            entity.setNumber(generateProductNumber());
            entity.setCreatedAt(new Date());
            baseMapper.insert(entity);
            //新增商品分类关联记录
            Long categoryId = productVO.getCategoryId();
            if (categoryId != null) {
                ProductCategory pc = new ProductCategory();
                pc.setProductId(entity.getId());
                pc.setCategoryId(productVO.getCategoryId());
                pc.setStatus(ProductCategory.STATUS_ENABLE);
                productCategoryMapper.insert(pc);
                //增加分类关联商品数量
                categoryMapper.updatePNumberById(categoryId, 1);
            }
        } else {
            //更新
            entity = baseMapper.selectById(productId);
            if (entity == null) {
                throw new BusinessException("商品不存在,id=" + productId);
            }
            entity.setName(productVO.getName());
            entity.setPinyin(pinyin);
            entity.setCommonName(productVO.getCommonName());
            entity.setBrandName(productVO.getBrandName());

            entity.setApprovalNumber(productVO.getApprovalNumber());
            entity.setProductionEnterprise(productVO.getProductionEnterprise());
            entity.setChangedAt(new Date());
            baseMapper.updateById(entity);
        }
        return entity;
    }


    @Override
    public PageVO<ProductSkuVO> getSkuPage(PageParamsVO pageParamsVO, ProductSkuVO skuVO) {
        QueryWrapper<ProductSkuVO> query = buildSkuQuery(pageParamsVO, skuVO);
        IPage<ProductSkuVO> page = skuMapper.getPage(pageParamsVO.getPage(), query, skuVO.getWpId(), skuVO.getWpType());

        List<ProductSkuVO> records = page.getRecords();
        if (!CollectionUtils.isEmpty(records)) {
            //设置发票编码
            List<Long> skuIds = records.stream().map(ProductSkuVO::getId).collect(Collectors.toList());
            QueryWrapper<SkuInvoice> invoiceQuery = Wrappers.<SkuInvoice>query().in("sku_id", skuIds);
            List<SkuInvoice> invoices = skuInvoiceMapper.selectList(invoiceQuery);
            if (!CollectionUtils.isEmpty(invoices)) {
                Map<Long, SkuInvoice> invoiceMap = invoices.stream().collect(Collectors.toMap(SkuInvoice::getSkuId, Function.identity()));
                records.forEach(record -> {
                    SkuInvoice invoice = invoiceMap.get(record.getId());
                    if (invoice != null) {
                        record.setInvoiceCode(invoice.getInvoiceCode());
                    }
                });
            }

            Set<Long> skuIdSet = records.stream().map(ProductSkuVO::getId).collect(Collectors.toSet());
            //增加药房、药店展示
            List<MedicineSkuVO> medicineWarehouseVOList = skuMapper.getMedicineWarehouseNameList(skuIdSet);
            Map<Long, List<String>> medicineWarehouseMap = medicineWarehouseVOList.stream().collect(Collectors.groupingBy(
                    MedicineSkuVO::getSkuId, Collectors.mapping(MedicineSkuVO::getName, Collectors.toList())));
            page.getRecords().forEach(r -> r.setWpNameList(medicineWarehouseMap.get(r.getId())));

            List<MedicineSkuVO> medicinePharmacyVOList = skuMapper.getMedicinePharmacyNameList(skuIdSet);
            Map<Long, List<String>> medicinePharmacyMap = medicinePharmacyVOList.stream().collect(Collectors.groupingBy(
                    MedicineSkuVO::getSkuId, Collectors.mapping(MedicineSkuVO::getName, Collectors.toList())));
            for (ProductSkuVO record : page.getRecords()) {
                if (CollectionUtils.isEmpty(record.getWpNameList())) {
                    record.setWpNameList(medicinePharmacyMap.get(record.getId()));
                } else {
                    if (!CollectionUtils.isEmpty(medicinePharmacyMap.get(record.getId()))) {
                        record.getWpNameList().addAll(medicinePharmacyMap.get(record.getId()));
                    }
                }
            }

        }
        return PageVO.toPageVo(page);
    }

    private static QueryWrapper<ProductSkuVO> buildSkuQuery(PageParamsVO pageParamsVO, ProductSkuVO skuVO) {
        QueryWrapper<ProductSkuVO> query = new QueryWrapper<>();
        //分页查询
        if (pageParamsVO != null) {
            query = pageParamsVO.getEntityWrapper("t");
            ;
        }
        //sku编号
        if (skuVO != null) {
            String number = skuVO.getNumber();
            query.eq(StringUtils.isNotBlank(number), "t.number", number);
            //商品名称
            String name = skuVO.getName();
            query.like(StringUtils.isNotBlank(name), "t.name", name);
        }
        //品牌名称
        String brandName = skuVO.getBrandName();
        query.like(StringUtils.isNotBlank(brandName), "p.brand_name", brandName);
        //商品分类
        Long categoryId = skuVO.getCategoryId();
        query.eq(categoryId != null, "pc.category_id", categoryId);
        //商品属性
        Integer commAttribute = skuVO.getCommAttribute();
        query.eq(commAttribute != null, "t.comm_attribute", commAttribute);
        //sku状态
        Integer status = skuVO.getStatus();
        if (status != null) {
            query.eq("t.status", status);
        }
        Long pharmacyId = skuVO.getWpId();
        Integer pharmacyType = skuVO.getWpType();
        query.eq(pharmacyId != null && pharmacyType.equals(WarehousePharmacyConstants.WAREHOUSE_TYPE), "pwg.warehouse_id", pharmacyId);
        query.eq(pharmacyId != null && pharmacyType.equals(WarehousePharmacyConstants.PHARMACY_TYPE), "ppg.pharmacy_id", pharmacyId);
        query.eq(pharmacyId != null && pharmacyType.equals(WarehousePharmacyConstants.PHARMACY_TYPE), "ppg.status", 0);
        return query;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void skuOnline(Long skuId) throws BusinessException {
        Sku sku = skuMapper.selectById(skuId);
        if (sku == null) {
            throw new BusinessException("sku不存在，id=" + skuId);
        }
        if (Sku.STATUS_ONLINE.equals(sku.getStatus())) {
            throw new BusinessException("sku已上架，请不要重复操作");
        }
        skuMapper.updateStatus(skuId, Sku.STATUS_ONLINE);
        warehouseGoodsMapper.updateStatus(skuId, WarehouseGoods.STATUS_NORMAL);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void skuOffline(Long skuId) throws BusinessException {
        Sku sku = skuMapper.selectById(skuId);
        if (sku == null) {
            throw new BusinessException("sku不存在，id=" + skuId);
        }
        if (Sku.STATUS_OFFLINE.equals(sku.getStatus())) {
            throw new BusinessException("sku已下架，请不要重复操作");
        }
        skuMapper.updateStatus(skuId, Sku.STATUS_OFFLINE);
        warehouseGoodsMapper.updateStatus(skuId, WarehouseGoods.STATUS_DISABLE);
    }

    @Override
    public void updateSkuPrice(Long skuId, Integer salePrice) throws BusinessException {
        if (salePrice == null) {
            throw new BusinessException("销售价不能为空");
        }
        if (salePrice < 0) {
            throw new BusinessException("销售价不能小于0");
        }
        skuMapper.updateSalePrice(skuId, salePrice);
        CmsSkuBO skuBO = new CmsSkuBO();
        skuBO.setId(skuId);
        skuBO.setSalePrice(salePrice);
        skuMapper.insertHistory(skuBO);
        skuService.addErpInfo(skuBO);
        //更新未购买健康辅助方sku 价格
        recomFeignClient.updateHealthPrescriptionPrice(skuId, salePrice);
    }

    @Override
    public SkuInvoice getSkuInvoiceInfo(Long skuId) throws BusinessException {
        QueryWrapper<SkuInvoice> query = Wrappers.<SkuInvoice>query().eq("sku_id", skuId);
        List<SkuInvoice> invoices = skuInvoiceMapper.selectList(query);
        if (CollectionUtils.isEmpty(invoices)) {
            return SkuInvoice.empty();
        }
        if (invoices.size() > 1) {
            throw new BusinessException("发票信息重复,skuId=" + skuId);
        }
        return invoices.get(0);
    }

    @Override
    public SkuInvoice updateSkuInvoice(Long skuId, String invoiceCode, Integer taxRate) throws BusinessException {
        if (skuId == null) {
            throw new BusinessException("skuID不能为空");
        }
        if (StringUtils.isBlank(invoiceCode)) {
            throw new BusinessException("发票编码不能为空");
        }
        if (taxRate == null || taxRate < 0 || taxRate > 100) {
            throw new BusinessException("发票税率必须为0-100的百分数");
        }
        SkuInvoice invoice = getSkuInvoiceInfo(skuId);
        invoice.setInvoiceCode(invoiceCode);
        invoice.setTaxRate(taxRate);
        if (invoice.getId() == null) {
            invoice.setSkuId(skuId);
            skuInvoiceMapper.insert(invoice);
        } else {
            skuInvoiceMapper.updateById(invoice);
        }
        return invoice;
    }

    @Override
    public List<ProductVO> getSpuList(String name, Integer type) {
        List<Product> products = this.baseMapper.selectList(Wrappers.<Product>lambdaQuery().eq(Product::getType, type).like(Product::getName, name));
        List<ProductVO> vo = new ArrayList<>();
        products.forEach(s -> {
            ProductVO productVO = new ProductVO();
            BeanUtils.copyProperties(s, productVO);
            vo.add(productVO);
        });
        return vo;
    }

    @Override
    public List<ProductBO> getProductListByIds(Set<Long> ids) {
        List<Product> products = this.baseMapper.selectList(Wrappers.<Product>lambdaQuery().in(Product::getId, ids));
        List<ProductBO> vo = new ArrayList<>();
        products.forEach(s -> {
            ProductBO productBO = new ProductBO();
            BeanUtils.copyProperties(s, productBO);
            vo.add(productBO);
        });
        return vo;
    }

    @Override
    public PageResult<ProductVO> getSimpleProduct(String name, PageParamsVO pageParamsVO) {
        if (CharSequenceUtil.isNotBlank(name)) {
            IPage<Product> page = this.baseMapper.selectPage(pageParamsVO.getPage(), Wrappers.<Product>lambdaQuery()
                    .eq(Product::getType, YesNoEnum.YES.getValue())
                    .and(query -> query.eq(Product::getNumber, name)
                            .or(x -> x.like(Product::getName, name)))
            );
            List<Product> productList = page.getRecords();
            List<ProductVO> productVOList = CollUtil.isNotEmpty(productList) ?
                    BeanUtil.copyToList(productList, ProductVO.class) : new ArrayList<>();
            return new PageResult<>(productVOList, (int) page.getTotal(), pageParamsVO.getPageSize(), pageParamsVO.getPageNo());
        }
        return new PageResult<>(new ArrayList<>(), 0, pageParamsVO.getPageSize(), pageParamsVO.getPageNo());
    }
}
