package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.record.*;

import java.util.List;

/**
 * @author guoyongxiang
 * @date 2020/2/17 15:17
 * @since 1.0.0
 */
public interface IRecordInfoService {

    /**
     * 更新备案信息
     * @param recordInfoVO
     * @param operator
     */
    void updateUserInfo(RecordInfoVO recordInfoVO, String operator) throws BusinessException;

    /**
     * 更新备案信息(新)
     */
    void updateUserInfoNew(RecordRequest recordInfo, String operator) throws BusinessException;

    /**
     * 审核结果处理
     * @param resultVO
     * @throws BusinessException
     */
    void saveCallback(RecordResultVO resultVO) throws BusinessException;

    /**
     * 提交医生信息到监管平台
     * @param operator
     * @param docDatalist
     */
    void saveToRecord(String operator, List<RecordInfoVO> docDatalist) throws BusinessException;

    /**
     * 批量同意备案
     * @param operator
     * @param docDatalist
     */
    void uploadToAgreeRecord(String operator, List<Long> docDatalist) throws BusinessException;

    List<AuditRecordVOForCms> getAuditRecordLogs(Long doctorId, Integer auditType, List<Long> auditStatusList);

    String getStagingInformation(Long doctorId, String source, Integer stagingStatus);

    List<RecordExportCmsVO> getAllAuditRecordLogs();

}
