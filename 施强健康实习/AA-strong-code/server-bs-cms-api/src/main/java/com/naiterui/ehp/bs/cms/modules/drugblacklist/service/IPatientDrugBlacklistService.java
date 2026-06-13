package com.naiterui.ehp.bs.cms.modules.drugblacklist.service;

import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.dto.PatientDrugBlacklistDTO;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.dto.PatientDrugBlacklistSearchDTO;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.vo.PatientDrugBlacklistVO;

import java.util.List;

/**
 * @author zws
 * 患者药品黑名单服务类
 */
public interface IPatientDrugBlacklistService {
    /**
     * 新增患者药品黑名单
     */
    void savePatientDrugBlacklist(PatientDrugBlacklistDTO patientDrugBlacklistDTO);

    /**
     * 更新患者药品黑名单
     */
    void updatePatientDrugBlacklist(PatientDrugBlacklistDTO patientDrugBlacklistDTO);

    /**
     * 删除患者药品黑名单
     */
    void patientDrugBlacklistDelete(Long id);

    /**
     * 患者药品黑名单查询
     * */
    PageResult<PatientDrugBlacklistVO> patientDrugBlacklistPageList(PatientDrugBlacklistSearchDTO patientDrugBlacklistSearchDTO);

    /**
     * 患者药品黑名单详情
     * */
    PatientDrugBlacklistVO patientDrugBlacklistDetail(Long id);

    /**
     * 获取在患者药品黑名单中的药品
     */
    List<Long> getInDrugBlacklistByPatientIdAndSkuIds(Long patientId, List<Long> skuIds);
}
