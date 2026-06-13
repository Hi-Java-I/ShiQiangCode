package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.LogisticsOrder;

/**
 * @author huangpeng
 * @description LogisticsOrderMapper
 * @since 2024/2/4
 */
@DS(DsName.EHP)
public interface LogisticsOrderMapper extends BaseMapper<LogisticsOrder> {
}
