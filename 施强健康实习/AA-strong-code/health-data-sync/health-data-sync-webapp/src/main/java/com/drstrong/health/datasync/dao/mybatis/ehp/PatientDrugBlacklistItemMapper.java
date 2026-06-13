package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.PatientDrugBlacklistItemDO;
import org.springframework.stereotype.Repository;

/**
 * @author zws
 */
@Repository
@DS(DsName.EHP)
public interface PatientDrugBlacklistItemMapper extends BaseMapper<PatientDrugBlacklistItemDO> {

}