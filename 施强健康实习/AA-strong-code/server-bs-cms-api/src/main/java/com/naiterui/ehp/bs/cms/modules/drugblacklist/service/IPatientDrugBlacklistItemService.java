package com.naiterui.ehp.bs.cms.modules.drugblacklist.service;

import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklistItem;

import java.util.List;

/**
 * @author zws
 * 患者药品黑名单中的药品服务
 */
public interface IPatientDrugBlacklistItemService {

    /**
     * 根据黑名单id获取黑名单药品
     */
    List<PatientDrugBlacklistItem> getPatientDrugBlacklistItemByBlackId(Long id);
}
