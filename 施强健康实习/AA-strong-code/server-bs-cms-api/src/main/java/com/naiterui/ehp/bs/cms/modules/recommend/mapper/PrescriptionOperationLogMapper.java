package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionOperationLog;

/**
 * @author guoyongxiang
 * @date 2019-06-20 11:12
 * @since 1.0.0
 */
@DS(DsName.EHP)
public interface PrescriptionOperationLogMapper extends BaseMapper<PrescriptionOperationLog> {
}
