package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.DrDepartmentEntity;

/**
 * 部门信息
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:48
 */
@DS(DsName.EHP)
public interface DrDepartmentMapper extends BaseMapper<DrDepartmentEntity> {

}

