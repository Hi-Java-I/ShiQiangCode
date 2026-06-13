package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.bo.doctor.DoctorAuditParamBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorInfoParamBO;
import com.naiterui.ehp.bp.bo.doctor.RecordParamAuditBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.DoctorInfoRequest;


public interface IAuditService {

    /**
     * 医生认证审核
     * @param operator 操作人
     * @param audit 审核参数
     */
    void updateAuthAudit(String operator, DoctorAuditParamBO audit) throws BusinessException;

    void updateAuthAuditNew(String operator, DoctorInfoRequest audit) throws BusinessException;

    /**
     * 医生信息暂存
     */
    void updateAuthStore(String operator, DoctorInfoParamBO paramBO) throws BusinessException;

    /**
     * 保存备案审核信息
     * @param operator 操作人
     * @param audit BO
     */
    void saveRecordInfo(String operator, RecordParamAuditBO audit,boolean isAgreeRecord) throws BusinessException;

}
