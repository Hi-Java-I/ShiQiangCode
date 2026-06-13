package com.naiterui.ehp.bs.cms.modules.wms.service.impl;

import java.io.File;
import java.io.IOException;
import java.util.*;

import cn.strong.storage.client.StorageClient;
import com.naiterui.ehp.bs.cms.common.constants.FileUrlRoleConstants;
import com.naiterui.ehp.bs.cms.common.utils.FileNameUtils;
import com.naiterui.ehp.bs.cms.modules.healthmall.category.service.CategoryDataSyncService;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Category;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.CategoryMapper;
import com.naiterui.ehp.bs.cms.modules.wms.service.ICategoryService;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@Service
@Slf4j
@DS(DsName.EHP)
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements ICategoryService {
	@Resource
	CategoryDataSyncService categoryDataSyncService;

	@Value("${file.base.prefix}")
	private String fileBasePrefix;

	@Resource
	private StorageClient storageClient;

	@Value("${strong.storage.upload.oldServer}")
	private boolean upload2OldServer;

	@Value("${strong.storage.config.domain}")
	private String qiniuDomain;


	@Override
    public List<Category> getTopCategoryList(Long parentId) {
		QueryWrapper<Category> query = Wrappers.<Category>query().eq("parent_id", parentId);
        List<Category> list = this.list(query);
        return BaseTree.listToTree(list);
    }

	@Override
	public List<Category> getTree(Integer level, Integer status) {
		QueryWrapper<Category> query = Wrappers.query();
		query.gt("level", 0);
		if (level != null) {
			query.le("level", level);
		}
		if (status != null) {
			query.eq("status", status);
		}
		query.orderByAsc("order_number").orderByAsc("id");
        List<Category> list = this.list(query);
        return BaseTree.listToTree(list);
	}

	private static String toPath(String parentPath, String item) {
		StringBuilder path = new StringBuilder();
		if (parentPath != null) {
			path.append(parentPath).append(",");
		}
		path.append(item);
		return path.toString();
	}

	private Category getCategory(Long categoryId) throws BusinessException {
		Category category = baseMapper.selectById(categoryId);
		if (category == null) {
			throw new BusinessException("分类不存在,id=" + categoryId);
		}
		return category;
	}

	private void checkName(String name) throws BusinessException {
		QueryWrapper<Category> query = Wrappers.<Category>query().eq("name", name);
		if (baseMapper.selectCount(query) > 0) {
			throw new BusinessException("分类名称已存在");
		}
	}

	private static boolean isParentIdChanged(Long parentIdParam, Long parentId) {
		if (parentIdParam == null && !Category.HEALTH_PRODUCT_TOP_PARENT_ID.equals(parentId)) {
			return true;
		}
		return parentIdParam != null && !parentIdParam.equals(parentId);
	}

	private static boolean isLeafCategory(String[] idPathItems) {
		return idPathItems.length == Category.MAX_LEVEL;
	}

	private Category doAdd(Category entity) {
		Category parent = baseMapper.selectById(entity.getParentId());
		boolean isTopCategory = parent == null;
		entity.setParentId(isTopCategory ? Category.HEALTH_PRODUCT_TOP_PARENT_ID : parent.getId());
		//默认启用
		entity.setStatus(Category.STATUS_ENABLE);

		//先保存分类，以获取分类ID
		baseMapper.insert(entity);

		String parentNamePath = isTopCategory ? null : parent.getNamePath();
		String parentIdPath = isTopCategory ? null : parent.getIdPath();
		//设置分类的namePath, idPath
		entity.setNamePath(toPath(parentNamePath, entity.getName()));
		entity.setIdPath(toPath(parentIdPath, String.valueOf(entity.getId())));
		String[] idPathItems = StringUtils.commaDelimitedListToStringArray(entity.getIdPath());
		//设置分类级别
		entity.setLevel(idPathItems.length);
		baseMapper.updateById(entity);

		//更新父分类叶子节点数量
		updateLeafCount(idPathItems, 1);
		return entity;
	}

	/**
	 * 更新父分类的叶子节点数
	 * @param idPathItems 分类全路径
	 * @param offset 叶子节点数偏移量
	 */
	private void updateLeafCount(String[] idPathItems, int offset) {
		if (isLeafCategory(idPathItems)) {
			Set<Long> parentIds = new HashSet<>();
			for (int i = 0; i < idPathItems.length - 1; i++) {
				Long parentCategoryId = Long.parseLong(idPathItems[i]);
				parentIds.add(parentCategoryId);
			}
			baseMapper.updateLeafCountByIds(parentIds, offset);
		}
	}

	private void doRemove(Category entity) throws BusinessException {
		String[] idPathItems = StringUtils.commaDelimitedListToStringArray(entity.getIdPath());
		if (isLeafCategory(idPathItems)) {
			Integer pNumber = entity.getPNumber();
			if (pNumber != null && pNumber > 0) {
				throw new BusinessException("删除失败：" + entity.getName() + "分类下存在关联商品");
			}
			baseMapper.deleteById(entity.getId());
			updateLeafCount(idPathItems, -1);
		} else {
			//判断是否存在品类
			Integer leafCount = entity.getLeafCount();
			if (leafCount != null && leafCount > 0) {
				throw new BusinessException("删除失败：" + entity.getName() + "分类存在品类");
			}
			//判断是否存在子分类
			QueryWrapper<Category> query = Wrappers.<Category>query().eq("parent_id", entity.getId());
			if (baseMapper.selectCount(query) > 0) {
				throw new BusinessException("删除失败：" + entity.getName() + "分类存在子分类");
			}
			baseMapper.deleteById(entity.getId());
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Category saveEntity(Category entity) throws BusinessException {
		Category syncCategory = new Category();
		BeanUtils.copyProperties(entity, syncCategory);

		Assert.notNull(entity, "Category must not be null.");
		String name = entity.getName();
		Assert.hasText(name, "分类名称不能为空");

		Long categoryId = entity.getId();
		if (categoryId == null) {
			checkName(name);
			doAdd(entity);
			// 数据同步到新商城的数据库表
//			categoryDataSyncService.categorySaveEntity(syncCategory);
			return entity;
		} else {
			Category category = getCategory(categoryId);
			if (!name.equals(category.getName())) {
				checkName(name);
				category.setName(name);

				//更新路径中的名称
				String oldNamePath = category.getNamePath();
				String newNamePath = generateNewNamePath(name, oldNamePath);
				category.setNamePath(newNamePath);
				//更新该分类及其子分类中的路径名称
				baseMapper.updateChildrenNamePath(category.getIdPath(), oldNamePath, newNamePath);
			}
			category.setIcon(entity.getIcon());
			category.setDescription(entity.getDescription());
			category.setOrderNumber(entity.getOrderNumber());
			baseMapper.updateById(category);

			Long parentIdParam = entity.getParentId();
			Long parentId = category.getParentId();
			if (isParentIdChanged(parentIdParam, parentId)) {
				doRemove(category);
				category.setParentId(parentIdParam);
				doAdd(category);
			}
		}
		// 数据同步到新商城的数据库表
//		categoryDataSyncService.categorySaveEntity(syncCategory);
		return entity;
	}

	@Override
	public String upload(MultipartFile file) {
		String url = "";
		String saveLog ="";
		try {
			String fileName = FileNameUtils.generateName(file);
			if (upload2OldServer){
				// 旧文件绝对路径
				String filePath = String.format("/%s/images/static/categoryNew/%s", fileBasePrefix, fileName);
				FileUtils.copyInputStreamToFile(file.getInputStream(), new File(filePath));
				// dict获取host
				String imgHost = DictUtil.getNameByTypeAndCode("img_host_type", "1");
				url = String.format("%s/images/static/categoryNew/%s", imgHost, fileName);
				saveLog = String.format("category old url: %s ; old filePath:%s ",url,filePath);
			}
			url = String.format(FileUrlRoleConstants.CATEGORY_IMG, fileName);
			log.info("category: start upload to qiniu, uri:{}", url);
			storageClient.upload(url, file.getInputStream());
			log.info("category : upload to qiniu success, uri:{}", url);
			saveLog = saveLog + String.format("; category qiniu url: %s" , fileBasePrefix+url);
			log.info(saveLog);
			System.out.println(saveLog);
		} catch (IOException e) {
			e.printStackTrace();
		}

		return qiniuDomain+"/"+url;
	}

	private static String generateNewNamePath(String newName, String oldNamePath) {
		List<String> newNameItems = new ArrayList<>();
		String[] oldNameItems = StringUtils.commaDelimitedListToStringArray(oldNamePath);
		if (oldNameItems.length > 0) {
			//保留所有上级分类名称
			for (int i = 0; i < oldNameItems.length - 1; i++) {
				newNameItems.add(oldNameItems[i]);
			}
		}
		//添加新名称
		newNameItems.add(newName);
		return StringUtils.collectionToCommaDelimitedString(newNameItems);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Category deleteEntity(Long categoryId) throws BusinessException {
		Category category = getCategory(categoryId);
		doRemove(category);
		// 数据同步到新商城的数据库表
//		categoryDataSyncService.categoryDeleteEntity(categoryId);
		return category;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateStatus(Long categoryId, Integer status) throws BusinessException {
		baseMapper.updateStatusById(categoryId, status);
		// 数据同步到新商城的数据库表
//		categoryDataSyncService.categoryUpdateStatus(categoryId, status);
	}

	@Override
	public PageVO<Category> search(Category param, PageParamsVO pageParams) {
		QueryWrapper<Category> query = Wrappers.query();
		if (param != null) {
			String name = param.getName();
			Integer status = param.getStatus();
			Long parentId = param.getParentId();

			if (StringUtils.hasText(name)) {
				query.like("name", name.trim());
			}
			query.eq(status != null, "status", status);
			if (parentId != null) {
				Category parent = baseMapper.selectById(parentId);
				query.likeRight(parent != null, "id_path", parent.getIdPath());
			}
		}
		query.eq("level", Category.MAX_LEVEL);
		query.orderByAsc("order_number").orderByDesc("id");
		IPage<Category> page = baseMapper.selectPage(pageParams.getPage(), query);
		return PageVO.toPageVo(page);
	}

}
