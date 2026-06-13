package com.naiterui.ehp.bs.emr.service;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.emr.MedicalRecordListRequest;
import com.drstrong.health.common.response.emr.MedicalRecordResponse;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.emr.DrRecordIdBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordDoctorBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordIdBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordScreenBO;
import com.naiterui.ehp.bp.bo.emr.RecordRecomIdBO;
import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bp.bo.emr.params.RevisitNoticeParamBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.vo.*;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author guoyongxiang
 */
public interface IDrCaseService {

    /**
     * 填写病历页初始化信息
     * IDrCaseService.initCase()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年5月29日
     * @since 1.0.0
     */
    CaseInitVO initCase(Long doctorId, Long patientId) throws BusinessException;

    /**
     * 多图上传
     * IDrCaseService.updateFiles()
     *
     * @param files
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年5月30日
     * @since 1.0.0
     */
    List<String> uploadFiles(Long doctorId, MultipartFile[] files) throws BusinessException;

    /**
     * 保存医生填写病历
     * IDrCaseService.saveDrMedicalRecord()
     *
     * @param params
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年5月30日
     * @since 1.0.0
     */
    SaveCaseVO saveDrMedicalRecord(DrCaseParams params, Boolean send, Integer chineseMedicine) throws BusinessException;

    /**
     * 分页查询病历列表
     * IDrCaseService.getMedicalRecordList()
     *
     * @param doctorId
     * @param patientId
     * @param page
     * @param relation
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     */
    PageVO<DrRecordVO> getMedicalRecordList(Long doctorId, Long patientId, Integer page, Integer num, Integer relation,String _v,Integer type) throws BusinessException;

    PageResult<List<DrRecordVO>> getMedicalRecordListByCaseType(Long doctorId, Long patientId, Integer page, Integer num,
                                                          String _v, Integer type) throws BusinessException;


    PageResult<List<DrRecordVO>> getMedicalRecordListPatientMerage(Long doctorId, Long patientId, Integer page, Integer num,
                                                                   String _v , Integer type) throws BusinessException;

    /**
     * 根据病例记录id返回数据(只返回患者发送病历和医生填写病历，如果还有其它类型，在方法中扩展)
     * IDrCaseService.getPtOrDrMedicalRecord()
     *
     * @param id
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     */
    PatientOrDoctorCaseVO getPtOrDrMedicalRecord(String id) throws BusinessException;

    /**
     * 根据病例记录id返回数据(医生填写病历)
     * IDrCaseService.getPtOrDrMedicalRecord()
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     */
    DrRecordVO getDrMedicalRecord(String recoreId) throws BusinessException;

    /**
     * 查询最近本人病历id(医生填写病历和患者发送病历)
     * IDrCaseService.getMedicalRecordId()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     */
    MedicalRecordIdBO getMedicalRecordId(Long doctorId, Long patientId);

    /**
     * 获取患者最新的病例
     * @param doctorId 医生ID
     * @param patientId 患者ID
     * @param chineseMedicine 是否为中医病例: 0-否，1-是
     */
    MedicalRecordBO getMedicalRecord(Long doctorId, Long patientId, Integer chineseMedicine);

    /**
     * bo转换病历记录并保存
     * IDrCaseService.addMedicalRecordByBO()
     *
     * @param bo
     *
     * @since 1.0.0
     */
    void addMedicalRecordByBO(MedicalRecordBO bo);

    /**
     * 查询筛选条件列表
     * IDrCaseService.getMrScreeenBOList()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年6月1日
     * @since 1.0.0
     */
    List<MedicalRecordScreenBO> getScreenList(Long doctorId, Long patientId);

    /**
     * 通知患者和医生复诊
     * IDrCaseService.notifyRevisit()
     *
     * @Author lichaopi
     * @Date 2018年6月1日
     * @since 1.0.0
     */
    void notifyRevisit(Long dId);

    /**
     * 保存病历为暂存
     * IDrCaseService.saveDrRecordTemporary()
     *
     * @param params
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月27日
     * @since 1.0.0
     */
    DrRecordIdBO saveDrRecordTemporary(DrCaseParams params) throws BusinessException;

    /**
     * 查询医生填写病历Bo,判断推荐是否包含病历
     * IDrCaseService.getDrRecordBOMessage()
     *
     * @param recommendId
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月28日
     * @since 1.0.0
     */
    MedicalRecordDoctorBO getDrRecordBOMessage(Long recommendId);

    /**
     * 更新病历状态(处方调用)
     * IDrCaseService.updateDrCase()
     * *
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月28日
     * @since 1.0.0
     */
    void updateDrCase(String recordId) throws BusinessException;

    /**
     * 获取患者医嘱提醒信息
     * IDrCaseService.getRevisitInfo()
     *
     * @param revisitNoticeParamBO
     *
     * @Date 2018年6月28日
     * @since 2.19
     */
    boolean getRevisitInfo(RevisitNoticeParamBO revisitNoticeParamBO);

    /**
     * 查询最近病历（患者发送病历或医生填写病历）
     * IDrCaseService.getLateRecord()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月30日
     * @since 1.0.0
     */
    PatientOrDoctorCaseVO getLateRecord(Long doctorId, Long patientId,Integer num) throws BusinessException;

    /**
     * 根据推荐id列表查询病历id列表
     * IDrCaseService.getRecordRecomIdBO()
     *
     * @param recomIdList
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月30日
     * @since 1.0.0
     */
    List<RecordRecomIdBO> getRecordRecomIdBO(List<Long> recomIdList);

    /**
     * 通过医生ID推荐ID更新处方失效状态
     *
     * @param doctorId      医生ID
     * @param recommendId   推荐ID
     * @param invalidStatus 失效状态 0：正常  1：失效
     */
    void updatePrescriptionStatus(Long doctorId, Long recommendId, Integer invalidStatus);

    /**
     * 通过医生ID，病历id更新病历状态
     *
     * @param doctorId      医生ID
     * @param recordId      病历ID
     * @param invalidStatus 失效状态 0：正常  1：失效
     */
    DrCaseInvalidVO updateDrCaseStatus(Long doctorId, String recordId, Integer invalidStatus) throws BusinessException;

    /**
     * 查询病历模板
     */
    List<RecordTemplateVO> getTemplateList();

    /**
     * 获取患者首聊：病情描述、病历描述文案
     *
     * @param doctorId
     * @param patientId
     * @param type
     * @param recordId
     *
     * @return
     */
    String getDiseaseContent(Long doctorId, Long patientId, Integer type, String recordId);

    Boolean getCaseExist(Long patientId, Long doctorId,Boolean isAddRecommed) throws BusinessException;

    Boolean getChineseCaseExist(Long patientId, Long doctorId);

    /**
     * 获取最新的一条病情
     * @param doctorId
     * @param patientId
     */
    PatientDisease getLastCondition(Long doctorId, Long patientId);

    /**
     * 从最新病历中获取临床诊断
     */
    List<DiagnosisVO> diagnosisList(Long patientId, Long doctorId, Integer ifChinese);

    List<DiagnosisVO> diagnosisListPatientMerge(Long ucPatientId, Long doctorId, Integer ifChinese);

    List<DiagnosisVO> recomDiagnosisList(Long patientId, Long doctorId, Integer ifChinese);

    List<DiagnosisVO> recomDiagnosisListPatientMerge(Long patientId, Long doctorId, Integer ifChinese) throws BusinessException;


    /**
     * v2.18 改造Im 保存病历
     * @param params
     * @param send
     * @param chineseMedicine
     * @param groupId
     * @return
     */
    SaveCaseVO newSaveDrMedicalRecord(DrCaseParams params, Boolean send, Integer chineseMedicine, Long groupId) throws BusinessException;


    /**
     * 【用户中心 保存病历】
     * @param params
     * @param send
     * @param chineseMedicine
     * @return
     * @throws BusinessException
     */
    SaveCaseVO saveDrMedicalRecordByUserCenter(DrCaseParams params, Boolean send, Integer chineseMedicine) throws BusinessException;

    /**
     * 获取病历详情
     * @param id
     * @throws BusinessException
     */
    DrRecordVO getEmrRecordCaseDetail(String id) throws BusinessException;

    /**
     * 患者是否存在病历
     * @param ucPatientId
     * @return
     * @throws BusinessException
     */
    boolean getPatientIfExistRecord(Long ucPatientId, Long doctorId, Integer chineseMedicine) throws BusinessException;

    /**
     * 更新作废状态
     * @param recomId
     * @return
     * @throws BusinessException
     */
    boolean invalidMedicalRecord(Long recomId) throws BusinessException;

    /**
     * 极速开方病历保存
     * @param params
     * @param send
     * @param chineseMedicine
     * @return
     * @throws BusinessException
     */
    SaveCaseVO saveFastDrMedicalRecordByUserCenter(DrCaseParams params, Boolean send, Integer chineseMedicine) throws BusinessException;

    /**
     * 获取问诊ID
     * @param doctorId
     * @param patientId
     * @return
     */
    String getConsultIdByDoctorIdAndPatientId(Long doctorId, Long patientId) throws BusinessException;

    /**
     *修改病例中文件的路径规则
     *
     * @param id
     * @author lx
     * @date 2022/3/21 14:23
     */
    void repairMedicalRecord(String id);

    void repairMedicalRecord2(String id,int threadPoolSize,int limit,int queryFlag);

    /**
     * 病历增加互联网医院属性，初始化旧数据
     *
     * @param id
     * @param limit
     * @return
     * @author lx
     * @date 2022/5/27 9:54
     */
    void repairMedicalRecordAgency(String id, int limit);

    List<MedicalRecordResponse> getMedicalRecordListByCondition(MedicalRecordListRequest listRequest);

}