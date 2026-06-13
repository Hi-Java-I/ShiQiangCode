package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Classification;
import org.springframework.transaction.annotation.Transactional;

/**
 * 药理分类
 */
@DS(DsName.EHP)
public interface ClassificationMapper extends BaseMapper<Classification> {

    @Transactional(readOnly = true)
    List<Classification> getByType(@Param("type") int type);
}
