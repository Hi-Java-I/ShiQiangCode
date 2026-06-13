package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.PayInfoDO;

/**
 *
 * @author liuqiuyi
 * @date 2022/11/24 15:40
 */
@DS(DsName.EHP)
public interface PayInfoMapper extends BaseMapper<PayInfoDO> {
}
