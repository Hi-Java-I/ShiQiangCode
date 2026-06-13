package com.naiterui.ehp.bs.cms.modules.wms.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Category;
import org.springframework.web.multipart.MultipartFile;

public interface ICategoryService extends IService<Category> {

	/**
	 * 查找分类
	 * @param parentId 父分类ID
	 */
    List<Category> getTopCategoryList(Long parentId);

    /**
     * 获取分类树
     * @param level 分类级别：如果为空，返回所有分类树
     * @param status 分类状态： 0-禁用，1-启用
     */
    List<Category> getTree(Integer level, Integer status);
    
    /**
     * 保存或更新分类
     * @param entity 分类数据: id为空时新增，不为空时更新
     */
	Category saveEntity(Category entity) throws BusinessException;

	/**
	 * 文件上传
	 * @param file
	 * @return url
	 */
	String upload(MultipartFile file);

	/**
	 * 删除分类
	 * @param categoryId 分类ID
	 */
	Category deleteEntity(Long categoryId) throws BusinessException;

	/**
	 * 更新分类状态
	 *
	 * @param categoryId 分类ID
	 * @param status     状态值：0-禁用，1-启用
	 */
	void updateStatus(Long categoryId, Integer status) throws BusinessException;

	/**
	 * 搜索品类
	 * @param param 搜索参数
	 * @param pageParams 分类参数
	 */
	PageVO<Category> search(Category param, PageParamsVO pageParams);

}
