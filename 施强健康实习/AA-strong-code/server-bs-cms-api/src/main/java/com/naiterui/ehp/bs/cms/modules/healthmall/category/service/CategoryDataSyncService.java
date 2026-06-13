package com.naiterui.ehp.bs.cms.modules.healthmall.category.service;

import com.drstrong.health.product.model.entity.category.BackCategoryEntity;
import com.drstrong.health.product.model.entity.product.CategoryAttributeItemEntity;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.category.DataSyncFacade;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Category;
import com.naiterui.ehp.bs.cms.modules.wms.entity.CategoryAttributeItem;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.CategoryAttributeItemMapper;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.CategoryAttributeMapper;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.CategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * 分类数据同步
 *
 * @author liuqiuyi
 * @date 2021/12/27 15:03
 */
@Slf4j
@Service
public class CategoryDataSyncService {
	@Resource
	CategoryMapper categoryMapper;

	@Resource
	CategoryAttributeMapper categoryAttributeMapper;

	@Resource
	CategoryAttributeItemMapper categoryAttributeItemMapper;

	@Resource
	DataSyncFacade dataSyncFacade;

	/**
	 * p_category 保存或更新分类
	 *
	 * @author liuqiuyi
	 * @date 2021/12/28 10:15
	 */
	public void categorySaveEntity(Category category) throws BusinessException {
		BackCategoryEntity backCategoryEntity = new BackCategoryEntity();
		BeanUtils.copyProperties(category, backCategoryEntity);
		String username = getUsername();
		Date date = new Date();
		backCategoryEntity.setCreatedAt(date);
		backCategoryEntity.setChangedAt(date);
		backCategoryEntity.setCreatedBy(username);
		backCategoryEntity.setChangedBy(username);
		try {
			ResultVO<BackCategoryEntity> resultVO = dataSyncFacade.categorySaveEntity(backCategoryEntity);
			if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
				log.error("CategoryDataSyncService.categorySaveEntity sync error,result:{},param:{}", resultVO, category);
				throw new BusinessException("sync error");
			}
		} catch (Exception e) {
			log.error("CategoryDataSyncService.categorySaveEntity sync error,param:{},error:", category, e);
			throw e;
		}
		log.info("CategoryDataSyncService.categorySaveEntity sync success,param:{}", category);
	}

	/**
	 * p_category 删除分类
	 *
	 * @author liuqiuyi
	 * @date 2021/12/28 10:15
	 */
	public void categoryDeleteEntity(Long categoryId) throws BusinessException {
		try {
			ResultVO<BackCategoryEntity> resultVO = dataSyncFacade.categoryDeleteEntity(categoryId);
			if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
				log.error("CategoryDataSyncService.categoryDeleteEntity sync error,result:{},param:{}", resultVO, categoryId);
				throw new BusinessException("sync error");
			}
		} catch (Exception e) {
			log.error("CategoryDataSyncService.categoryDeleteEntity sync error,param:{},error:", categoryId, e);
			throw e;
		}
		log.info("CategoryDataSyncService.categoryDeleteEntity sync success,param:{}", categoryId);
	}

	/**
	 * p_category 更新分类状态
	 *
	 * @author liuqiuyi
	 * @date 2021/12/28 10:15
	 */
	public void categoryUpdateStatus(Long categoryId, Integer status) throws BusinessException {
		try {
			ResultVO<Object> resultVO = dataSyncFacade.categoryUpdateStatus(categoryId, status);
			if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
				log.error("CategoryDataSyncService.categoryUpdateStatus sync error,result:{},param:{}", resultVO, categoryId);
				throw new BusinessException("sync error");
			}
		} catch (Exception e) {
			log.error("CategoryDataSyncService.categoryUpdateStatus sync error,param:{},error:", categoryId, e);
			throw e;
		}
		log.info("CategoryDataSyncService.categoryUpdateStatus sync success,param:{}", categoryId);
	}

	/**
	 * p_category_attribute_item 保存分类属性项
	 *
	 * @author liuqiuyi
	 * @date 2021/12/28 10:15
	 */
	public void categoryAttributeItemSaveItem(CategoryAttributeItem categoryAttributeItem) throws BusinessException {
		CategoryAttributeItemEntity itemEntity = new CategoryAttributeItemEntity();
		BeanUtils.copyProperties(categoryAttributeItem, itemEntity);
		String username = getUsername();
		Date date = new Date();
		itemEntity.setCreatedAt(date);
		itemEntity.setChangedAt(date);
		itemEntity.setCreatedBy(username);
		itemEntity.setChangedBy(username);
		try {
			ResultVO<CategoryAttributeItemEntity> resultVO = dataSyncFacade.categoryAttributeItemSaveItem(itemEntity);
			if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
				log.error("CategoryDataSyncService.categoryAttributeItemSaveItem sync error,result:{},param:{}", resultVO, categoryAttributeItem);
				throw new BusinessException("sync error");
			}
		} catch (Exception e) {
			log.error("CategoryDataSyncService.categoryAttributeItemSaveItem sync error,param:{},error:", categoryAttributeItem, e);
			throw e;
		}
		log.info("CategoryDataSyncService.categoryAttributeItemSaveItem sync success,param:{}", categoryAttributeItem);
	}

	/**
	 * p_category_attribute_item 删除分类属性项
	 *
	 * @author liuqiuyi
	 * @date 2021/12/28 10:15
	 */
	public void categoryAttributeItemDeleteItem(Long attributeItemId) throws BusinessException {
		try {
			ResultVO<CategoryAttributeItemEntity> resultVO = dataSyncFacade.categoryAttributeItemDeleteItem(attributeItemId);
			if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
				log.error("CategoryDataSyncService.categoryAttributeItemDeleteItem sync error,result:{},param:{}", resultVO, attributeItemId);
				throw new BusinessException("sync error");
			}
		} catch (Exception e) {
			log.error("CategoryDataSyncService.categoryAttributeItemDeleteItem sync error,param:{},error:", attributeItemId, e);
			throw e;
		}
		log.info("CategoryDataSyncService.categoryAttributeItemDeleteItem sync success,param:{}", attributeItemId);
	}

	public ResultVO<Object> doApply(List<?> entityList, Function<List<?>, ResultVO<Object>> function) throws BusinessException {
		try {
			ResultVO<Object> objectResultVO = function.apply(entityList);
			if (Objects.isNull(objectResultVO) || !objectResultVO.isSuccess()) {
				log.error("sync error,result:{}", objectResultVO);
				throw new BusinessException("sync error");
			}
			return objectResultVO;
		} catch (Exception e) {
			log.error("sync error,error:", e);
			throw e;
		}
	}

	/**
	 * 获取登录人信息,和之前的方法保持一致
	 *
	 * @author liuqiuyi
	 * @date 2021/12/28 15:18
	 */
	private String getUsername() {
		JwtUser user = UserUtils.getUser();
		return user.getUsername();
	}
}
