package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.model.ehp.entity.PrescriptionInstanceRelation;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 处方实例关联表 Mapper 接口
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-21
 */
@Mapper
public interface PrescriptionInstanceRelationMapper extends BaseMapper<PrescriptionInstanceRelation> {

}
