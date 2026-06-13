package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.cure.PatientClaimPrescriptionDTO;
import com.drstrong.health.common.dto.cure.RevisitRemindInfoAndPatientInfoDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.vo.cure.PatientClaimPrescriptionVO;
import com.drstrong.health.cure.dto.ReConsultRemindCreateDTO;
import com.drstrong.health.cure.entity.CureReConsultRemind;
import com.drstrong.health.cure.vo.SimpleRecomDiagnosisVO;
import com.drstrong.health.cure.vo.consult.ReConsultRemindVO;
import com.drstrong.health.cure.vo.consult.UpdateRevisitInfoAndPatientInfoVO;

import java.util.List;

/**
 * <p>
 * 复诊提醒 服务类
 * </p>
 *
 * @author lx
 * @since 2021-12-08
 */
public interface ICureReConsultRemindService extends IService<CureReConsultRemind> {
    /**
     * 医生给患者批量设置处方的复诊提醒
     *
     * @param reConsultRemindCreateDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/12/8 14:42
     */
    CommonResponse<Void> batchInsert(ReConsultRemindCreateDTO reConsultRemindCreateDTO);
    /**
     * 获取复诊提醒模板
     *
     * @param
     * @return {@link CommonResponse< ReConsultRemindVO>}
     * @author lx
     * @date 2021/12/8 14:43
     */
    CommonResponse<ReConsultRemindVO> getReConsultRemindTemplate();

    /**
     * 根据处方id获取对应的复诊提醒
     *
     * @param recomId
     * @return {@link CommonResponse< ReConsultRemindVO>}
     * @author lx
     * @date 2021/12/8 20:33
     */
    CommonResponse<ReConsultRemindVO> getReConsultRemindByRecomId(Long recomId);

    /**
     * 根据医生和患者id获取近一个月的处方诊断信息(去除已经生成复诊的)
     *
     * @param doctorId
     * @param patientId
     * @return {@link CommonResponse< List<SimpleRecomDiagnosisVO>>}
     * @author lx
     * @date 2021/12/9 19:12
     */
    CommonResponse<List<SimpleRecomDiagnosisVO>> getRecomDiagnosisByDoctorIdAndPatientId(Long doctorId, Long patientId);

    /**
     * 物流订单签收“回调”，为处方创建定时任务发送复诊提醒
     * 假回调，而是轮询（一个小时查询一次）
     *
     * @param orderId 订单id
     * @param recomId 处方id
     * @param recomType 处方类型
     * @return {@link CommonResponse<Void>}
     * @author lx
     * @date 2021/12/10 16:14
     */
    CommonResponse<Void> createTaskForSignedOrder(Long orderId, Long recomId, Integer recomType);
    /**
     * 复诊提醒定时任务回调,给患者发送复诊提醒
     *
     * @param reConsultRemindId
     * @return {@link CommonResponse<Void>}
     * @author lx
     * @date 2021/12/10 16:22
     */
    CommonResponse<Void> handleReConsultRemindCallback(Long reConsultRemindId);

    /**
     * 根据随访量表发送id获取复诊提醒内容
     *
     * @param surveySendId
     * @return {@link  String}
     * @author lx
     * @date 2021/12/27 13:50
     */
    String getRemindContentBySurveySendId(Long surveySendId);


    /**
     * 建议处方是否已经设置复诊提醒
     * @param recomId
     * @param recomId
     * @return
     */
    CommonResponse<Integer> checkExist(Long recomId);

    /**
     * 修改患者完善信息+复诊提醒信息
     *
     * @param revisitRemindInfoAndPatientInfoDTO
     * @param patientConfirm
     * @return
     */
    UpdateRevisitInfoAndPatientInfoVO updateRevisitInfoAndPatientInfo(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO, Boolean patientConfirm);

    /**
     * 患者认领处方 + 完善信息
     *
     * @param request
     * @return
     */
    PatientClaimPrescriptionVO patientClaimPrescription(PatientClaimPrescriptionDTO request);

    /**
     * 查询认领处理状态
     * @param prescriptionSn
     * @return
     */
    Integer patientClaimPrescriptionStatus(String prescriptionSn);

    void asynRetryPatientClaimPrescription(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO,
                                           PatientCommonHandleReq patientCommonHandleReq, PatientClaimPrescriptionVO vo,
                                           Long delayMillSeconds, String prescriptionSn);

    String getCache(String key);
}
