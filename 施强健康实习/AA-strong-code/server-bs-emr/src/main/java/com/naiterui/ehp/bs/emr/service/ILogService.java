package com.naiterui.ehp.bs.emr.service;

import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.log.vo.HealthLogPageQueryVO;
import com.drstrong.health.log.vo.HealthLogVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecord;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.entity.mysql.Checklist;
import com.naiterui.ehp.bs.emr.entity.mysql.DaDoctorAssistant;
import com.naiterui.ehp.bs.emr.entity.mysql.PhrHealthInfo;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OperationLogDateVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OperationLogVO;

/**
 * @author zws
 * 操作日志
 */
public interface ILogService {

    /**
     * 查询患者档案操作日志
     * @param param
     * @return
     * @throws BusinessException
     */
    CommonResponse<PageResult<OperationLogVO>> getOperationLog(HealthArchivesParam param) throws BusinessException;

    /**
     * 分页获取日志
     * @param healthLogPageQueryVO 查询条件
     * @return
     */
    PageResult<HealthLogVO> queryLogListByObjectIdAndPage(HealthLogPageQueryVO healthLogPageQueryVO);


    /**
     * 分页获取日志-时间维度
     */
    PageResult<OperationLogDateVO> getOperationLogTimeQuery(HealthArchivesParam param);


    /**
     * 医助、患者编辑患者健康信息
     * @param phrHealthInfo
     * @param operation
     * */
    void pushPatientHealthInfoLog(PhrHealthInfo phrHealthInfo, String operation, Integer operationType);

    /**
     * 线下病历日志
     * @param patientDisease
     * @param operation 操作
     * */
    void pushOfflineCaseLog(PatientDisease patientDisease, String operation, Integer operationType);

    /**
     * 线下病历日志(无权限)
     *
     * @param patientDisease
     * @param operation
     * @param operationType
     * @param role
     */
    void pushOfflineCaseLogNotAuth(PatientDisease patientDisease, String operation, Integer operationType, Integer role, Long ucUserId, Integer aiFlag);

    /**
     * 线上病历日志
     * @param medicalRecord
     * @param operation 操作
     * */
    void pushOnlineCaseLog(MedicalRecord medicalRecord, String operation, Integer operationType);

    /**
     * 医助录入检查单日志
     * @param checklist
     * @param doctorAssistant
     * @param operation
     */
    void pushChecklistLog(Checklist checklist, DaDoctorAssistant doctorAssistant, String operation, Integer operationType);

    /**
     * 上传检查单日志
     * @param checklistDto
     * */
    void pushChecklistLog(ChecklistClinicalDTO checklistDto, Checklist checklist);
}
