package com.drstrong.health.datasync.dao.mybatis.cms;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.cms.entity.CmsUserEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author mybatis plus generator
 * @since 2022-11-10
 */
@Mapper
@DS(DsName.CMS)
public interface CmsUserEntityMapper extends BaseMapper<CmsUserEntity> {

}
