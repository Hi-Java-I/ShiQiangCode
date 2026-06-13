package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.DrDepartmentEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 医生部门数据字典，暂时没有管理后台，后续会增加管理。-周培培 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-07
 */
public interface DrDepartmentDao extends BaseMapper<DrDepartmentEntity> {
    DrDepartmentEntity selectById(Integer id);
}
