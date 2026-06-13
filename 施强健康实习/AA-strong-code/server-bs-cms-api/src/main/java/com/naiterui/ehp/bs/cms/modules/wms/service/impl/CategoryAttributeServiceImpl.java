package com.naiterui.ehp.bs.cms.modules.wms.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.naiterui.ehp.bs.cms.modules.healthmall.category.service.CategoryDataSyncService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Category;
import com.naiterui.ehp.bs.cms.modules.wms.entity.CategoryAttribute;
import com.naiterui.ehp.bs.cms.modules.wms.entity.CategoryAttributeItem;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.CategoryAttributeItemMapper;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.CategoryAttributeMapper;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.CategoryMapper;
import com.naiterui.ehp.bs.cms.modules.wms.service.ICategoryAttributeService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.CategoryAttributeItemVO;

import javax.annotation.Resource;

@Service
@DS(DsName.EHP)
public class CategoryAttributeServiceImpl extends ServiceImpl<CategoryAttributeMapper, CategoryAttribute> implements ICategoryAttributeService {
	@Resource
	CategoryDataSyncService categoryDataSyncService;

	@Autowired
	private CategoryAttributeItemMapper categoryAttributeItemMapper;
	@Autowired
	private CategoryMapper categoryMapper;

	@Override
	public List<CategoryAttribute> getKeys(Integer attributeType) {
		QueryWrapper<CategoryAttribute> query = Wrappers.query();
		query.eq(attributeType != null, "attribute_type", attributeType);
		return baseMapper.selectList(query);
	}

	@Override
	public List<CategoryAttributeItemVO> getItems(Long categoryId) {
		Assert.notNull(categoryId, "分类ID不能为空");
		
		Category category = categoryMapper.selectById(categoryId);
		if (category == null) {
			return Collections.emptyList();
		}
		
		//获取该分类和所有上级分类的属性项
		Set<String> categoryIdItems = StringUtils.commaDelimitedListToSet(category.getIdPath());
		Set<Long> categoryIds = categoryIdItems.stream().map(item -> Long.parseLong(item))
				.collect(Collectors.toSet());
		
		QueryWrapper<CategoryAttributeItem> query = Wrappers.query();
		query.in("category_id", categoryIds);
		query.orderByAsc("order_number", "id");
		List<CategoryAttributeItem> items = categoryAttributeItemMapper.selectList(query);
		List<CategoryAttributeItemVO> itemVOs = new ArrayList<>();
		items.forEach(item -> {
			CategoryAttributeItemVO itemVO = new CategoryAttributeItemVO();
			BeanUtils.copyProperties(item, itemVO);
			itemVO.setOptions(convertAsOptions(item.getAttributeOptions()));
			itemVOs.add(itemVO);
		});
		return itemVOs;
	}

	private static List<Map<String, Object>> convertAsOptions(String attributeOptions) {
		if (StringUtils.hasText(attributeOptions)) {
			String[] items = StringUtils.commaDelimitedListToStringArray(attributeOptions);
			List<Map<String, Object>> options = new ArrayList<>();
			for (String item : items) {
				Map<String, Object> option = new HashMap<>(4);
				option.put("label", item);
				option.put("value", item);
				options.add(option);
			}
			return options;
		}
		return Collections.emptyList();
	}
	
	@Override
	public CategoryAttributeItem getItemDetail(Long attributeItemId) {
		Assert.notNull(attributeItemId, "分类属性项ID不能为空");
		return categoryAttributeItemMapper.selectById(attributeItemId);
	}
	
	private CategoryAttribute getAttribute(Long attributeId) throws BusinessException {
		if (attributeId == null) {
			throw new BusinessException("分类属性ID不能为空");
		}
		CategoryAttribute attribute = baseMapper.selectById(attributeId);
		if (attribute == null) {
			throw new BusinessException("分类属性不存在，id=" + attributeId);
		}
		return attribute;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public CategoryAttributeItem saveItem(CategoryAttributeItem vo) throws BusinessException {
		CategoryAttributeItem syncParam = new CategoryAttributeItem();
		BeanUtils.copyProperties(vo, syncParam);

		Assert.notNull(vo, "分类属性项数据不能为空");
		Long attributeItemId = vo.getId();
		boolean isNew = attributeItemId == null;
		CategoryAttributeItem entity = null;
		if (isNew) {
			//保存
			Long categoryId = vo.getCategoryId();
			Long attributeId = vo.getAttributeId();
			if (categoryId == null) {
				throw new BusinessException("categoryId不能为空");
			}
			if (attributeId == null) {
				throw new BusinessException("attributeId不能为空");
			}
			QueryWrapper<CategoryAttributeItem> query = Wrappers.query();
			query.eq("category_id", categoryId).eq("attribute_id", attributeId);
			if (categoryAttributeItemMapper.selectCount(query) > 0) {
				throw new BusinessException("请不要重复添加分类属性");
			}
			CategoryAttribute attribute = getAttribute(attributeId);
			entity = new CategoryAttributeItem();
			BeanUtils.copyProperties(vo, entity);
			entity.setAttributeId(attribute.getId());
			entity.setAttributeKey(attribute.getAttributeKey());
			entity.setAttributeName(attribute.getAttributeName());
			entity.setAttributeType(attribute.getAttributeType());
			entity.setFormType(attribute.getFormType());
			entity.setAttributeOptions(attribute.getAttributeOptions());
			categoryAttributeItemMapper.insert(entity);
		} else {
			//更新
			entity = getAttributeItem(attributeItemId);
			entity.setRequired(vo.getRequired());
			entity.setOrderNumber(vo.getOrderNumber());
			categoryAttributeItemMapper.updateById(entity);
		}

		// 数据同步到新商城的数据库表
//		categoryDataSyncService.categoryAttributeItemSaveItem(syncParam);
		return entity;
	}
	
	private CategoryAttributeItem getAttributeItem(Long attributeItemId) throws BusinessException {
		if (attributeItemId == null) {
			throw new BusinessException("分类属性ID不能为空");
		}
		CategoryAttributeItem attributeItem = categoryAttributeItemMapper.selectById(attributeItemId);
		if (attributeItem == null) {
			throw new BusinessException("分类属性项不存在，id=" + attributeItemId);
		}
		return attributeItem;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public CategoryAttributeItem deleteItem(Long attributeItemId) throws BusinessException {
		CategoryAttributeItem entity = getAttributeItem(attributeItemId);
		categoryAttributeItemMapper.deleteById(attributeItemId);
		// 数据同步到新商城的数据库表
//		categoryDataSyncService.categoryAttributeItemDeleteItem(attributeItemId);
		return entity;
	}
	
}
