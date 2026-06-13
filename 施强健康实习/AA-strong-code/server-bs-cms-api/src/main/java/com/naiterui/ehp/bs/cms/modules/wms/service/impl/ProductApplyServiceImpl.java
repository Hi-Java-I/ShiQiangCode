package com.naiterui.ehp.bs.cms.modules.wms.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bs.cms.common.constants.DictContants;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.Warehouse;
import com.naiterui.ehp.bs.cms.modules.pharmacy.mapper.WarehouseMapper;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.*;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.*;
import com.naiterui.ehp.bs.cms.modules.wms.service.ICategoryAttributeService;
import com.naiterui.ehp.bs.cms.modules.wms.service.IProductApplyService;
import com.naiterui.ehp.bs.cms.modules.wms.service.IProductService;
import com.naiterui.ehp.bs.cms.modules.wms.service.ISkuService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.text.DecimalFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@DS(DsName.EHP)
public class ProductApplyServiceImpl extends ServiceImpl<ProductApplyMapper, ProductApply> implements IProductApplyService {
	
	@Autowired
	private CategoryMapper categoryMapper;
	@Autowired
	private ProductApplyAttributeMapper productApplyAttributeMapper;
	@Autowired
	private ProductApplySkuMapper productApplySkuMapper;
	@Autowired
	private IProductService productService;
	@Autowired
    private ISkuService skuService;
	@Autowired
	private ICategoryAttributeService categoryAttributeService;
	@Autowired
	private ProductAttributeMapper productAttributeMapper;
	@Autowired
	private ProductApplyLogMapper productApplyLogMapper;
	@Autowired
	private WarehouseMapper warehouseMapper;
	@Autowired
	private IDictService iDictService;

    private static QueryWrapper<ProductApplyVO> buildQueryWrapper(PageParamsVO pageParamsVO, ProductApplyVO vo) {
        QueryWrapper<ProductApplyVO> entityWrapper = new QueryWrapper<>();
        if (pageParamsVO != null) {
            entityWrapper = pageParamsVO.getEntityWrapper("t");;
        }
        //商品编号
        String number = vo.getNumber();
        entityWrapper.eq(StringUtils.hasText(number), "t.number", number);
        
        //商品名称
        String name = vo.getName();
        entityWrapper.like(StringUtils.hasText(name), "t.name", name);
        
        //品牌名称
        String brandName = vo.getBrandName();
        entityWrapper.like(StringUtils.hasText(brandName), "t.brand_name", brandName);

        //商品分类
        Long categoryId = vo.getCategoryId();
        entityWrapper.eq(categoryId != null, "t.category_id", categoryId);

        //状态
        Integer status = vo.getStatus();
        entityWrapper.eq(status != null, "t.status", status);
        return entityWrapper;
    }
    
    @Override
    public PageVO<ProductApplyVO> getPage(PageParamsVO pageParamsVO, ProductApplyVO productApplyVO) {
        QueryWrapper<ProductApplyVO> entityWrapper = buildQueryWrapper(pageParamsVO, productApplyVO);
        IPage<ProductApplyVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        List<ProductApplyVO> applyVOs = page.getRecords();
        if (!CollectionUtils.isEmpty(applyVOs)) {
        	//设置分类名称
        	Set<Long> categoryIds = applyVOs.stream().map(vo -> vo.getCategoryId()).collect(Collectors.toSet());
        	if (categoryIds.size() > 0) {
        		Map<Long, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds).stream()
        				.collect(Collectors.toMap(Category::getId, Function.identity()));
        		applyVOs.forEach(vo -> {
        			Category category = categoryMap.get(vo.getCategoryId());
        			if (category != null) {
        				vo.setCategoryName(category.getName());
        			}
        		});
        	}
        }
        return PageVO.toPageVo(page);
    }
    
    private ProductApply getEntity(Long applyId) throws BusinessException {
    	ProductApply entity = baseMapper.selectById(applyId);
		if (entity == null) {
			throw new BusinessException("商品申请不存在,id=" + applyId);
		}
		return entity;
    }

	@Override
	public ProductApplyVO getDetail(Long applyId) throws BusinessException {
		ProductApply apply = getEntity(applyId);
		ProductApplyVO vo = new ProductApplyVO();
		BeanUtils.copyProperties(apply, vo);
		
		//获取分类名称
		Category category = categoryMapper.selectById(apply.getCategoryId());
		vo.setCategoryName(category != null ? category.getNamePath() : "");
		
		//获取商品申请属性列表
		vo.setAttributes(getApplyAttributes(applyId, apply.getCategoryId()));
		
		//获取sku列表
		QueryWrapper<ProductApplySku> query = Wrappers.query();
		List<ProductApplySku> applySkus = productApplySkuMapper.selectList(query.eq("apply_id", applyId));
		
		Set<Long> warehouseIds = applySkus.stream().map(applySku -> applySku.getWarehouseId()).collect(Collectors.toSet());
		//获取药房名称
		List<Warehouse> warehouses = warehouseMapper.selectList(Wrappers.<Warehouse>query().in("id", warehouseIds));
		Map<Long, Warehouse> warehouseMap = warehouses.stream().collect(Collectors.toMap(Warehouse::getId, Function.identity()));
		
		List<ProductApplySkuVO> skuList = new ArrayList<>();
		applySkus.forEach(applySku -> {
			ProductApplySkuVO skuVO = new ProductApplySkuVO();
			BeanUtils.copyProperties(applySku, skuVO);
			List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_COMM_ATTRIBUTE);
			Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
			//增加药品属性
			List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(skuVO.getCommAttribute()));
			if (!CollectionUtils.isEmpty(dictVOs)) {
				skuVO.setCommAttributeStr(dictVOs.get(0).getValue());
			}
			//设置药房名称
			Warehouse warehouse = warehouseMap.get(applySku.getWarehouseId());
			if (warehouse != null) {
				skuVO.setWarehouseName(warehouse.getName());
			}
			//设置图片列表
			skuVO.setImages(StringUtils.commaDelimitedListToSet(applySku.getImageUrls()));
			skuList.add(skuVO);
        });
		vo.setSkuList(skuList);
		return vo;
	}
	
	@Override
	public PageVO<ProductApplyLog> getLogPage(PageParamsVO pageParamsVO, Long applyId) {
		QueryWrapper<ProductApplyLog> query = pageParamsVO != null ? query = pageParamsVO.getEntityWrapper("t") : Wrappers.query();
		query.eq("t.apply_id", applyId);
		query.orderByDesc("t.id");
		 IPage<ProductApplyLog> page = productApplyLogMapper.getPage(pageParamsVO.getPage(), query);
		return PageVO.toPageVo(page);
	}
	
	/**
	 * 获取商品申请的属性map: key为 attributeItemId
	 */
	private Map<Long, ProductApplyAttribute> getApplyAttributeMap(Long applyId) {
		QueryWrapper<ProductApplyAttribute> query = Wrappers.<ProductApplyAttribute>query().eq("apply_id", applyId);
		List<ProductApplyAttribute> attributes = productApplyAttributeMapper.selectList(query);
		return attributes.stream().collect(Collectors.toMap(ProductApplyAttribute::getAttributeItemId, Function.identity()));
	}
	
	private List<ProductAttributeVO> getApplyAttributes(Long applyId, Long categoryId) {
		//获取属性项
		List<CategoryAttributeItemVO> attributeItemVOs = categoryAttributeService.getItems(categoryId);
		//获取属性值
		Map<Long, ProductApplyAttribute> attributeMap = getApplyAttributeMap(applyId);
		
		List<ProductAttributeVO> attributeVOs = new ArrayList<>();
		for (CategoryAttributeItemVO attributeItemVO : attributeItemVOs) {
			ProductAttributeVO vo = new ProductAttributeVO();
			BeanUtils.copyProperties(attributeItemVO, vo);
			vo.setAttributeItemId(attributeItemVO.getId());
			//设置属性值
			ProductApplyAttribute attribute = attributeMap.get(attributeItemVO.getId());
			if (attribute != null) {
				vo.setAttributeValue(attribute.getAttributeValue());
			}
			attributeVOs.add(vo);
		}
		return attributeVOs;
	}
	
	private static void checkAttributes(List<ProductAttributeVO> attributeVOs) throws BusinessException {
		if (!CollectionUtils.isEmpty(attributeVOs)) {
			Set<Long> attributeItemIds = new HashSet<>();
			for (ProductAttributeVO vo : attributeVOs) {
				Long attributeItemId = vo.getAttributeItemId();
				if (attributeItemId == null) {
					throw new BusinessException("商品属性项ID不能为空");
				}
				if (attributeItemIds.contains(attributeItemId)) {
					throw new BusinessException("商品属性项ID重复");
				}
				attributeItemIds.add(vo.getAttributeItemId());
			}
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ProductApply save(ProductApplyVO vo, boolean saveLog) throws BusinessException {
		checkAttributes(vo.getAttributes());
		
		Long applyId = vo.getId();
		List<ProductApplySkuVO> applySkuList = vo.getSkuList();
		//设置关联sku数量
		Integer relationSku = CollectionUtils.isEmpty(applySkuList) ? 0 : applySkuList.size();
		vo.setRelationSku(relationSku);
		
		boolean isNew = applyId == null;
		ProductApply entity = null;
		if (isNew) {
			//新增
			entity = new ProductApply();
			BeanUtils.copyProperties(vo, entity);
			entity.setStatus(ProductApply.STATUS_SAVED);
			entity.setCreatedAt(new Date());
			baseMapper.insert(entity);
			vo.setId(entity.getId());
			
			if (saveLog) {
				saveLog(entity.getId(), "保存草稿", "新建商品");
			}
		} else {
			//更新
			entity = getEntity(applyId);
			if (ProductApply.STATUS_SUBMITED.equals(entity.getStatus())) {
				throw new BusinessException("商品申请正在审核中，不能编辑");
			}
			BeanUtils.copyProperties(vo, entity, "status");
			entity.setStatus(ProductApply.STATUS_SAVED);
			entity.setChangedAt(new Date());
			baseMapper.updateById(entity);
			
			if (saveLog) {
				saveLog(entity.getId(), "保存草稿", "编辑商品");
			}
		}
		//保存或更新属性
		saveApplyAttributes(entity.getId(), vo.getAttributes(), isNew);
		String productName = vo.getName();
		applySkuList.stream().forEach(e->{
			e.setName(productName+" "+e.getPackingSpec());
		});
		//保存或更新sku
		String msg = saveApplySkuList(productName, entity.getId(), applySkuList);
		saveLog(entity.getId(), "提交审核", msg);
		return entity;
	}
	
	private void saveLog(Long applyId, String operation, String detail) {
		try {
			ProductApplyLog log = new ProductApplyLog();
			log.setApplyId(applyId);
			log.setOperation(operation);
			log.setDetail(detail);
			productApplyLogMapper.insert(log);
		} catch (Throwable e) {
			log.error("商品申请操作日志保存失败", e);
		}
	}
	
	private void createApplyAttribute(Long applyId, ProductAttributeVO vo) {
		ProductApplyAttribute attribute = ProductApplyAttribute.builder()
				.applyId(applyId).attributeItemId(vo.getAttributeItemId())
				.attributeValue(vo.getAttributeValue()).build();
		productApplyAttributeMapper.insert(attribute);
	}
	
	private void saveApplyAttributes(Long applyId, List<ProductAttributeVO> attributeVOs, boolean isNew) {
		if (!CollectionUtils.isEmpty(attributeVOs)) {
			if (isNew) {
				for (ProductAttributeVO vo : attributeVOs) {
					createApplyAttribute(applyId, vo);
				}
			} else {
				Map<Long, ProductApplyAttribute> attributeMap = getApplyAttributeMap(applyId);
				for (ProductAttributeVO vo : attributeVOs) {
					ProductApplyAttribute attribute = attributeMap.get(vo.getAttributeItemId());
					if (attribute == null) {
						createApplyAttribute(applyId, vo);
					} else {
						if (!attribute.getAttributeValue().equals(vo.getAttributeValue())) {
							attribute.setAttributeValue(vo.getAttributeValue());
							productApplyAttributeMapper.updateById(attribute);
						}
					}
				}
			}
		}
	}

	private String saveApplySkuList(String productName, Long applyId, List<ProductApplySkuVO> applySkuList) throws BusinessException {
		String msg = "";
		QueryWrapper<ProductApplySku> applySkuQuery = Wrappers.<ProductApplySku>query().eq("apply_id", applyId);
		List<ProductApplySku> oldApplySkus = productApplySkuMapper.selectList(applySkuQuery);
		
		Map<Long, ProductApplySkuVO> applySkuVOMap = Optional.ofNullable(applySkuList)
			.map(applySkuVOs -> applySkuVOs.stream().filter(applySkuVO -> applySkuVO.getId() != null)
					.collect(Collectors.toMap(ProductApplySkuVO::getId, Function.identity())))
			.orElseGet(HashMap::new);
		
		for (ProductApplySku applySku : oldApplySkus) {
			ProductApplySkuVO applySkuVO = applySkuVOMap.remove(applySku.getId());
			if (applySkuVO != null) {
				//更新
				Long skuId = applySku.getSkuId();
				if (skuId == null) {
					//未关联SKU的允许修改信息
					BeanUtils.copyProperties(applySkuVO, applySku, "applyId", "productId", "skuId", "number", "packingSpec");
					//设置外包装规格
					applySku.setPackingSpec(getPackingSpec(applySku));
					applySku.setName(productName + " " + applySku.getPackingSpec());
					//设置图片列表
					applySku.setImageUrls(StringUtils.collectionToCommaDelimitedString(applySkuVO.getImages()));
					productApplySkuMapper.updateById(applySku);
					if (applySkuVO.getWarehouseId() == null) {
						productApplySkuMapper.removeWarehouseId(applySku.getId());
					}
				} else {
					if (applySkuVO.getCommAttribute() != applySku.getCommAttribute()){
						List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_COMM_ATTRIBUTE);
						Map<String, List<DictVO>> attributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
						List<DictVO> wpDict = attributesMap.get(String.valueOf(applySku.getCommAttribute()));
						if (!CollectionUtils.isEmpty(wpDict)) {
							msg="修改商品属性"+wpDict.get(0).getValue();
						}
						applySku.setCommAttribute(applySkuVO.getCommAttribute());
						List<DictVO> newDict = attributesMap.get(String.valueOf(applySkuVO.getCommAttribute()));
						if (!CollectionUtils.isEmpty(wpDict)) {
							msg +="为"+newDict.get(0).getValue();
						}
					}
					if (!applySku.getName().equals(applySkuVO.getName())){
						applySku.setName(applySkuVO.getName());
					}
					//已关联sku的：可修改图片列表
					applySku.setImageUrls(StringUtils.collectionToCommaDelimitedString(applySkuVO.getImages()));
					productApplySkuMapper.updateById(applySku);
					if (applySkuVO.getWarehouseId() == null) {
						productApplySkuMapper.removeWarehouseId(applySku.getId());
					}
				}
			} else {
				//删除:未关联sku的才允许删除
				if (applySku.getSkuId() == null) {
					productApplySkuMapper.deleteById(applySku.getId());
				}
			}
		}
		
		Optional.ofNullable(applySkuList).map(applySkuVOs -> applySkuVOs.stream().filter(applySkuVO -> applySkuVO.getId() == null)
				.collect(Collectors.toList()))
			.ifPresent(newApplySkuVOs -> {
				//新增
				newApplySkuVOs.forEach(applySkuVO -> {
					applySkuVO.setApplyId(applyId);
					ProductApplySku applySku = new ProductApplySku();
					BeanUtils.copyProperties(applySkuVO, applySku);
					//设置外包装规格
					applySku.setPackingSpec(getPackingSpec(applySku));
					applySku.setName(productName + " " + applySku.getPackingSpec());
					//设置图片列表
					applySku.setImageUrls(StringUtils.collectionToCommaDelimitedString(applySkuVO.getImages()));
					productApplySkuMapper.insert(applySku);
				});
			});
		return msg;
	}
	
	/**
	 * packingSpec 计算公式：
	 * <pre>
	 *  if (spec_value == null) {
	 *    packing_spec = packing_unit_number + packing_unit_limit + '/' + packing_unit
	 *	} else {
	 *    packing_spec = (packing_unit_number/spec_value) + packing_unit_limit + '*' + spec_value + spec_unit + '/' + packing_unit
	 *  }
	 * </pre>
	 */
	private static String getPackingSpec(ProductApplySku applySku) {
		Integer packingUnitNumber = applySku.getPackingUnitNumber();
		String packingUnit = applySku.getPackingUnit();
		String packingUnitLimit = applySku.getPackingUnitLimit();
		String specUnit = applySku.getSpecUnit();
		
		StringBuilder packingSpec = new StringBuilder();
		Integer specValue = applySku.getSpecValue();
		if (specValue == null || specValue == 0) {
			if (packingUnitNumber != null) {
				packingSpec.append(packingUnitNumber).append(packingUnitLimit).append("/").append(packingUnit);
			}
		} else {
			if (packingUnitNumber != null) {
				//最多保留两位小数，不补零
				String packingSpecUnit = new DecimalFormat("0.##").format(packingUnitNumber * 1.0 / specValue);
				packingSpec.append(packingSpecUnit).append(packingUnitLimit)
					.append("*").append(specValue).append(specUnit).append("/").append(packingUnit);
			}
		}
		return packingSpec.toString();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ProductApplyVO submit(ProductApplyVO vo) throws BusinessException {
		ProductApply apply = save(vo, true);
		if (!ProductApply.STATUS_SAVED.equals(apply.getStatus())) {
			throw new BusinessException("商品申请必须保存后才能提交");
		}
		//更新状态为已提交
		baseMapper.updateStatusById(apply.getId(), ProductApply.STATUS_SUBMITED);
		vo.setStatus(ProductApply.STATUS_SUBMITED);
		BeanUtils.copyProperties(apply, vo);
		return vo;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void check(Long applyId, Integer pass, String checkRemark) throws BusinessException {
		ProductApply apply = getEntity(applyId);
		if (!ProductApply.STATUS_SUBMITED.equals(apply.getStatus())) {
			throw new BusinessException("商品申请必须提交后才能审核");
		}
		if (ProductApplyVO.STATUS_PASS.equals(pass)) {
			//审核通过
			baseMapper.updateStatusAndRemarkById(apply.getId(), ProductApply.STATUS_CHECKED, null);
			saveLog(apply.getId(), "审核商品", "通过");
		} else {
			//审核不通过
			baseMapper.updateStatusAndRemarkById(apply.getId(), ProductApply.STATUS_SAVED, checkRemark);
			saveLog(apply.getId(), "审核商品", "不通过：" + (StringUtils.hasText(checkRemark) ? checkRemark : ""));
		}
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ProductApply sync(Long applyId) throws BusinessException {
		ProductApply apply = getEntity(applyId);
//		if (ProductApply.STATUS_SYNCED.equals(apply.getStatus())) {
//			throw new BusinessException("已同步数据，请不要重复操作");
//		}
//		if (!ProductApply.STATUS_CHECKED.equals(apply.getStatus())) {
//			throw new BusinessException("商品申请必须审核通过后才能同步数据");
//		}
		
		//同步数据至商品
		Product product = syncProduct(apply);
		//同步数据到商品属性
		syncAttributes(apply.getId(), product.getId());
		//同步数据至商品sku
		syncSkus(apply.getId(), product);
		
		baseMapper.updateStatusById(apply.getId(), ProductApply.STATUS_SYNCED);
		saveLog(apply.getId(), "同步信息", "");
		return apply;
	}
	
	private Product syncProduct(ProductApply apply) throws BusinessException {
		Long productId = apply.getProductId();
		boolean isNewProduct = productId == null;
		
		ProductVO productVO = new ProductVO();
		BeanUtils.copyProperties(apply, productVO, "id");
		productVO.setId(productId);
		Product product = productService.save(productVO);
		if (isNewProduct) {
			//关联productId至商品申请表
			apply.setProductId(product.getId());
			apply.setNumber(product.getNumber());
			baseMapper.updateById(apply);
		}
		return product;
	}
	
	private void syncAttributes(Long applyId, Long productId) {
		Map<Long, ProductApplyAttribute> attributeMap = getApplyAttributeMap(applyId);
		
		QueryWrapper<ProductAttribute> query = Wrappers.query();
		List<ProductAttribute> oldAttributes = productAttributeMapper.selectList(query.eq("product_id", productId));
		for (ProductAttribute oldAttribute : oldAttributes) {
			ProductApplyAttribute applyAttribute = attributeMap.remove(oldAttribute.getAttributeItemId());
			if (applyAttribute != null) {
				//更新
				oldAttribute.setAttributeValue(applyAttribute.getAttributeValue());
				productAttributeMapper.updateById(oldAttribute);
			} else {
				//删除
				productAttributeMapper.deleteById(oldAttribute.getId());
			}
		}
		//新增
		attributeMap.forEach((key, value) -> {
			ProductAttribute attribute = new ProductAttribute();
			attribute.setProductId(productId);
			attribute.setAttributeItemId(value.getAttributeItemId());
			attribute.setAttributeValue(value.getAttributeValue());
			productAttributeMapper.insert(attribute);
		});
	}
	
	private void syncSkus(Long applyId, Product product) throws BusinessException {
		QueryWrapper<ProductApplySku> query = Wrappers.query();
		List<ProductApplySku> applySkuList = productApplySkuMapper.selectList(query.eq("apply_id", applyId));
		if (!CollectionUtils.isEmpty(applySkuList)) {
			for (ProductApplySku applySku : applySkuList) {
				Long skuId = applySku.getSkuId();
				boolean isNewSku = skuId == null;
				
				SkuVO skuVO = new SkuVO();
				applySku.setPackingSpec(getPackingSpec(applySku));
				BeanUtils.copyProperties(applySku, skuVO, "id");
				skuVO.setId(skuId);
				skuVO.setCommAttribute(applySku.getCommAttribute());
				//设置图片列表
				skuVO.setImages(new ArrayList<>(StringUtils.commaDelimitedListToSet(applySku.getImageUrls())));
				Sku sku = skuService.save(product.getId(), product.getName(), product.getNumber(), skuVO);

				if (isNewSku) {
					//关联sku信息至商品申请sku
					applySku.setSkuId(sku.getId());
					applySku.setName(sku.getName());
					applySku.setProductId(product.getId());
					applySku.setNumber(sku.getNumber());
					productApplySkuMapper.updateById(applySku);
				}
			}
		}
	}

	@Override
	public List<Map<String, Object>> getWarehouseOptions() {
		QueryWrapper<Warehouse> query = Wrappers.query();
		//NOTE: 健康用品目前只对接了桐庐内部药房
		query.eq("agency_id", AgencyContant.TONGLU_AGENCY);
		List<Warehouse> warehouses = warehouseMapper.selectList(query);
		List<Map<String, Object>> options = new ArrayList<>();
		warehouses.forEach(warehouse -> {
			Map<String, Object> option = new HashMap<>(4);
			option.put("label", warehouse.getName());
			option.put("value", warehouse.getId());
			options.add(option);
		});
		return options;
	}

}
