package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.UcPatientAccountTypeInfoDO;

/**
 * @author Mars
 * @description 用户中心Dao
 * @date 2021-08-26 20:02:52
 */
@DS(DsName.EHP)
public interface UcPatientAccountTypeInfoDoMapper extends BaseMapper<UcPatientAccountTypeInfoDO> {

}

