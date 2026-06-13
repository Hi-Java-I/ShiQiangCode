package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.DrRecordRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 医生备案机构关系 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-02
 */
@Mapper
@DS(DsName.EHP)
public interface DrRecordRelationMapper extends BaseMapper<DrRecordRelation> {

}
