package com.drstrong.health.datasync.dao.mybatis.hainanehp;

import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrRecordRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.datasync.config.DsName;
/**
 * <p>
 * 医生备案机构关系 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-16
 */
@DS(DsName.HAI_NAN_EHP)
public interface HaiNanDrRecordRelationMapper extends BaseMapper<HaiNanDrRecordRelation> {

}
