package com.naiterui.ehp.bs.emr.service.offlinecase;

import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.request.patient.PatientDiseaseCountRequest;
import com.drstrong.health.common.vo.PatientDiseaseCountInfoVo;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.emr.dto.request.HisMedicalRecordDetailRequest;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;
import com.naiterui.ehp.bs.emr.vo.offlinecase.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author zws
 * 线下病历
 */
public interface IPatientDiseaseService {

    /**
     * 获取线下病历初始化信息
     */
    OfflineMedicalRecordVO getOfflineCaseInitInfo(HealthArchivesParam param);

    /**
     * 补充诊疗记录
     * @param supplementMedicalRecordDTO
     * @return
     */
    SupplementMedicalRecordVO supplementMedicalRecord(SupplementMedicalRecordDTO supplementMedicalRecordDTO);

    /**
     * 补充诊疗记录(不授权)
     *
     * @param supplementMedicalRecordDTO
     * @return
     */
    SupplementMedicalRecordVO supplementMedicalRecordNotAuth(SupplementMedicalRecordDTO supplementMedicalRecordDTO);

    /**
     * 补充诊疗记录更新
     * @param supplementMedicalRecordDTO
     * @return
     */
    SupplementMedicalRecordVO supplementMedicalRecordUpdate(SupplementMedicalRecordDTO supplementMedicalRecordDTO);

    /**
     * 补充诊疗记录更新V2
     *
     * @param supplementMedicalRecordDTO
     * @return
     */
    Result<SupplementMedicalRecordVO> supplementMedicalRecordV2Update(SupplementMedicalRecordDTO supplementMedicalRecordDTO);

    /**
     * 删除补充诊疗记录
     *
     * @param request
     * @return
     */
    Result<Void> supplementMedicalRecordV2Remove(SupplementMedicalRecordCommonDTO request);

    /**
     * 线下病历补充诊疗记录操作权限查询接口
     * @param request
     * @return
     */
    SupplementMedicalRecordOperationVO supplementMedicalRecordOperation(SupplementMedicalRecordCommonDTO request);

    /**
     * 添加线下病历
     */
    OfflineMedicalRecordGroupVO addOfflineCase(OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO);

    /**
     * 更新线下病历
     */
    OfflineMedicalRecordGroupVO updateOfflineCase(OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO);

    /**
     * 检查是否有权更新线下病历
     */
    Boolean checkUpdateOfflineCase(String caseId);

    /**
     * 线下病历列表
     */
    PageResult<OfflineMedicalRecordVO> getOfflineCaseList(HealthArchivesParam param);

    /**
     * 病历详情
     */
    MedicalRecordDetailVO getDetail(HisMedicalRecordDetailRequest request);
    /**
     * 线下病历详情
     */
    OfflineMedicalRecordDetailVO getOfflineCaseDetail(String id, Integer verificationIdentity);

    /**
     * 线下病历详情
     */
    OfflineMedicalRecordDetailVO getOfflineCaseDetail(String id);


    List<PatientDiseaseDTO> selectByPatientDiseaseRequest(PatientDiseaseRequest patientDiseaseRequest);

    Integer getCureReserveStateByPatientDiseaseId(String patientDiseaseId);

    PatientDiseaseDTO getPatientDiseaseById(String patientDiseaseId);

    SupplementMedicalRecordPermissionVO recentSupplementMedicalRecordPermission(Long ucDoctorId, Long ucPatientId);

    Map<Long, LocalDateTime> queryReserveIdDateMap(List<String> businessIds);

    List<DiagnosisVO> recentDiagnosisInfo(Long doctorId, Long patientId);
    List<DiagnosisVO> recentDiagnosisInfoUc(Long ucDoctorId, Long ucPatientId);
    /**
     * 补充诊疗记录后置操作
     *
     * @author liuqiuyi
     * @date 2024/11/15 09:38
     */
    void supplementMedicalRecordPostProcessor(SupplementMedicalRecordVO supplementMedicalRecordVO);

    List<PatientDiseaseDTO> selectSupplementSetCancelCure(LocalDateTime createTime);

    PatientDiseaseDTO selectSupplementRecently(Long ucPatientId, Long ucDoctorId);

    /**
     * 获取his病历与施强健康病历合并分页
     * @param param
     * @param pageRequest
     * @param patientDiseaseList
     * @return
     */
    Page<PatientDisease> getPatientDiseasePage(HealthArchivesParam param, PageRequest pageRequest, List<PatientDisease> patientDiseaseList);

    /**
     * 获取患者的诊断次数信息
     *
     * @return
     */
    PatientDiseaseCountInfoVo patientDiseaseCount(PatientDiseaseCountRequest patientDiseaseCountRequest);
}
