package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.ConsultReservationBacklogListReq;
import com.drstrong.health.common.request.cure.ConfirmConsultReservationRequest;
import com.drstrong.health.common.response.cure.ConsultReservationConfirmedResponse;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.common.response.cure.ConsultRoomInfoResponse;
import com.drstrong.health.common.response.doctorassistant.CallInfoVO;
import com.drstrong.health.common.response.doctorassistant.ConsultReservationBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.ConsultReservationStatusVO;
import com.drstrong.health.common.vo.tccc.PatientDoctorCallStatusVO;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.request.LastTimeSmsRequest;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 咨询预约信息 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-11-10
 */
public interface IConsultReservationInfoService extends IService<ConsultReservationInfo> {

    /**
     * 确认预约时间
     *
     * @param request
     */
    void confirmReservationTime(ConfirmConsultReservationRequest request);

    ConsultReservationInfo getByConsultId(Long consultId);

    List<ConsultReservationInfo> getByConsultIds(List<Long> consultIds);


    /**
     * 通过问诊ID查询
     *
     * @param consultId
     * @return
     */
    ConsultReservationInfoResponse getReservationInfoByConsultId(Long consultId);

    /**
     * 电话咨询/视频咨询医生待办分页列表
     *
     * @param request
     * @return
     */
    PageResult<ConsultReservationBacklogInfoVO> queryConsultReservationBacklogPage(ConsultReservationBacklogListReq request);

    /**
     * 查询电话咨询/视频咨询预约状态+待办数量
     *
     * @param doctorId
     * @param backlogBusinessType
     * @param startTime
     * @param endTime
     * @return
     */
    List<ConsultReservationStatusVO> queryConsultReservationStatus(Long doctorId, Integer backlogBusinessType, Date startTime, Date endTime);

    /**
     * 发送提醒延时MQ
     *
     * @param consultReservationInfo
     * @param cureConsult
     * @param eventType
     */
    void sendConsultReservationRemindMq(ConsultReservationInfo consultReservationInfo, CureConsult cureConsult, Integer eventType);

    /**
     * 获取医患是否通话中
     *
     * @return
     */
    PatientDoctorCallStatusVO getPatientAndDoctorOnTheCall(Long consultId, Long ucPatientId, Long ucDoctorId);

    Map<Long, CallInfoVO> getCallInfoVOMap(List<Long> cureConsultIdList);


    ConsultReservationInfoResponse getConfirmAppointmentByConsultId(Long consultId);


    ConsultReservationInfoResponse getSimpleInfoByConsultId(Long consultId);

    void sendSmsToLastMinuteReservation(LastTimeSmsRequest request);

    Long calculateVideoConsultEffectiveDuration(ConsultReservationInfo reservationInfo, CureConsult consult);

    ConsultRoomInfoResponse getConsultRoomByConsultId(Long consultId);
}
