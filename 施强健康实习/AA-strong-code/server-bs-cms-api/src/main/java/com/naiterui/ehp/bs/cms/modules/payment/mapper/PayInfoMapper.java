package com.naiterui.ehp.bs.cms.modules.payment.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.payment.entity.PayInfo;

@DS(DsName.EHP)
public interface PayInfoMapper extends BaseMapper<PayInfo> {
}
