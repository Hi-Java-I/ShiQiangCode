package com.naiterui.ehp.bs.cms.modules.dataCenter.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS(DsName.EHP)
public interface AccountDataAuthorityCfgMapper {

    /**
     * 获取特殊账号的管辖信息
     * @param erpId
     * @return
     */
    List<Long> getSpecialDealAccount(@Param("erpId") String erpId);

}
