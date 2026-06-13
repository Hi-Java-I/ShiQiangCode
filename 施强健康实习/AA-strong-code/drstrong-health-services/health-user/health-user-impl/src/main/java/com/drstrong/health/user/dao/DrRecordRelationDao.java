package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.DrRecordRelationEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 医生备案机构关系 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-10
 */
public interface DrRecordRelationDao extends BaseMapper<DrRecordRelationEntity> {
    Integer selectAgencyIdByDoctorId(Long doctorId);

}
