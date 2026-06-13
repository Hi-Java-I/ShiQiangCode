package com.naiterui.ehp.bs.cms.modules.drugblacklist.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklistItem;
import org.springframework.stereotype.Repository;

/**
 * @author zws
 */
@Repository
@DS(DsName.EHP)
public interface PatientDrugBlacklistItemMapper extends BaseMapper<PatientDrugBlacklistItem> {
}
