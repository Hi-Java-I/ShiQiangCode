package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import java.util.Collection;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Category;

@DS(DsName.EHP)
public interface CategoryMapper extends BaseMapper<Category> {

	int updateLeafCountByIds(@Param("categoryIds") Collection<Long> categoryIds, @Param("offset") Integer offset);

	int updateStatusById(@Param("categoryId") Long categoryId, @Param("status") Integer status);

	int updatePNumberById(@Param("categoryId") Long categoryId, @Param("offset") Integer offset);

	int updateChildrenNamePath(@Param("idPath") String idPath, 
			@Param("oldNamePath") String oldNamePath, @Param("newNamePath") String newNamePath);
	
}
