package com.drstrong.health.user.service.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.medicationcycle.PatientGroupDTO;
import com.drstrong.health.user.dto.*;
import com.drstrong.health.user.dto.request.PatientFollowConditionRequest;
import com.drstrong.health.user.dto.request.PatientFollowupPhaseRequest;
import com.drstrong.health.user.dto.request.PatientPhaseQueryRequest;
import com.drstrong.health.user.entity.PatientFollowupPhase;
import com.drstrong.health.user.vo.PatientFollowupPhaseVO;
import com.drstrong.health.user.vo.activity.PatientFollowupSevenDayQueryVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 心身临观-患者随访阶段(PatientFollowupPhase)表服务接口
 *
 * @author wuheng
 * @since 2025-03-13 15:43:02
 */
public interface IPatientFollowupPhaseService extends IService<PatientFollowupPhase> {

    /**
     * 保存患者随访阶段
     * @param followupPhaseDTO
     * @return
     */
    Long savePatientFollowupPhase(PatientFollowupPhaseDTO followupPhaseDTO);


    /**
     * 查询患者随访阶段
     * @param patientFollowupQueryDTO
     * @return
     */
    List<PatientFollowupPhaseVO> queryPatientFollowupPhase(PatientFollowupQueryDTO patientFollowupQueryDTO);

    /**
     * 查询患者临观组随访阶段明细
     * @param observationGroupId
     * @param patientId
     * @param doctorId
     * @return
     */
    PatientFollowDetailDTO queryPatienPhaseDetail(Long observationGroupId, Long patientId, Long doctorId);

    /**
     * 根据条件查询医患
     * @return
     */
    List<PatientFollowDTO> queryPatienIdByCondition(PatientFollowConditionRequest patientFollowConditionRequest);

    /**
     * 根据患者id查询患者随访阶段
     * @return
     */
    Map<String,List<PatientFollowPhaseDetailDTO>> queryPatienPhaseByPatientId(PatientPhaseQueryRequest patientPhaseQueryRequest);

    /**
     * 编辑患者随访阶段
     * @param followupPhaseDTO
     * @return
     */
    void editPatientFollowupPhase(PatientFollowupPhaseDTO followupPhaseDTO);

    /**
     * 更新随访阶段状态
     * @param patientFollowupPhaseRequest
     */
    void updatePatientFollowupPhase (PatientFollowupPhaseRequest patientFollowupPhaseRequest);

    /**
     * 批量保存患者随访阶段
     * @param patientGroupDTOS
     */
    void batchSavePatientFollowupPhase(List<PatientGroupDTO> patientGroupDTOS);

    /**
     * 疗效跟踪、疗效反馈查询最近前后7天是否有量表
     * @param queryDTO
     */
    List<PatientFollowupSevenDayQueryVO> patientFollowPhaseForBeforeAfterSevenDay(PatientFollowupSevenDayQueryDTO queryDTO);

    /**
     * 查询患者最新随访阶段
     * @param patientFollowupQueryDTO
     */
    PatientFollowupPhaseVO queryPatientLastFollowupPhase(PatientFollowupQueryDTO patientFollowupQueryDTO);

    /**
     * 批量保存患者随访阶段
     * @param followupPhaseDTOS
     * @return
     */
    void savePatientFollowupPhaseBatch(List<PatientFollowupPhaseDTO> followupPhaseDTOS);

    /**
     * 个人信息量表以患者和量表模板为维度进行查询
     * @param queryDTO
     * @return
     */
    List<PatientFollowupPhaseVO> queryProtocolPatientFollowupPhase(PatientFollowupProtocolQueryDTO queryDTO);

    /**
     * 个人信息量表查询
     * @param
     * @return
     */
    List<String> queryProtocolSyndromeSpecialList();

    /**
     * 特殊量表新增锁
     * @param
     * @return
     */
    Boolean queryProtocolSyndromeRedisKey(Long scaleId, Long patientId);

    Boolean queryProtocolSyndromeRedisKeyIsLock(Long scaleId, Long patientId);

    /**
     * 特殊量表新增缓存
     * @param
     * @return
     */
    void setBuildInitRecordRedis(ActivityRecordInitRedisDTO activityRecordInitRedisDTO);
}
