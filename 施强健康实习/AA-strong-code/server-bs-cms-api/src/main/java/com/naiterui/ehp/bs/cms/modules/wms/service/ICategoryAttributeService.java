package com.naiterui.ehp.bs.cms.modules.wms.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.wms.entity.CategoryAttribute;
import com.naiterui.ehp.bs.cms.modules.wms.entity.CategoryAttributeItem;
import com.naiterui.ehp.bs.cms.modules.wms.vo.CategoryAttributeItemVO;

/**
 * 分类属性服务
 */
public interface ICategoryAttributeService extends IService<CategoryAttribute> {

	/**
	 * 根据类型查找分类属性
	 * @param attributeType 属性类型：1-规格属性，2-特有属性，为空时返回所有属性字典
	 */
	List<CategoryAttribute> getKeys(Integer attributeType);

	/**
	 * 查找指定分类的属性项
	 * @param categoryId 分类ID
	 */
	List<CategoryAttributeItemVO> getItems(Long categoryId);

	/**
	 * 根据ID查找分类属性项
	 * @param attributeItemId 分类属性项ID
	 */
	CategoryAttributeItem getItemDetail(Long attributeItemId);

	/**
	 * 保存分类属性项
	 * @param vo 分类属性项数据
	 */
	CategoryAttributeItem saveItem(CategoryAttributeItem vo) throws BusinessException;

	/**
	 * 删除分类属性项
	 * @param attributeItemId 分类属性项ID
	 */
	CategoryAttributeItem deleteItem(Long attributeItemId) throws BusinessException;

}
