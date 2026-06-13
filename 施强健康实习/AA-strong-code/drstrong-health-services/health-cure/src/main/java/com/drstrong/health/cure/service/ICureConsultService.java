package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.PatientCountDTO;
import com.drstrong.health.common.dto.cure.PhoneConsultCallBackDTO;
import com.drstrong.health.common.dto.cure.PhoneConsultTimerDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.DoctorCureRecordReq;
import com.drstrong.health.common.request.cure.NoFollowUpReconsultCntRequest;
import com.drstrong.health.common.response.cure.ConsultDurationInfoResponse;
import com.drstrong.health.common.response.cure.NoFollowUpReconsultCntResponse;
import com.drstrong.health.common.vo.PatientDoctorConsultInfoVO;
import com.drstrong.health.common.vo.cure.*;
import com.drstrong.health.common.vo.workBench.ReconsultPatientInfoVO;
import com.drstrong.health.cure.dto.*;
import com.drstrong.health.cure.dto.request.ConsultDoctorStatisticsRequest;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.cure.ConsultFeeConfigEntity;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.request.ConsultationPushScaleRequest;
import com.drstrong.health.cure.request.GiftConsultTimesReq;
import com.drstrong.health.cure.vo.LatestDoctorVO;
import com.drstrong.health.cure.vo.consult.CureConsultVO;
import com.drstrong.health.cure.vo.consult.*;
import com.drstrong.health.user.vo.patient.PatientVO;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 *
 * <p>
 * 问诊 服务类
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
public interface ICureConsultService extends IService<CureConsult> {

    /**
     * 分页获取我的问诊记录
     *
     * @param patientProfileSearchKey
     * @param current                 当前页
     * @param size                    每页显示条数
     * @return
     */
    CommonResponse<PageResult<CureConsultListVO>> listMyConsults(Long doctorUcId, Integer consultType, Integer consultStatus, String patientProfileSearchKey, Integer current, Integer size);


    /**
     * 问诊状态
     */
    Integer getCureConsultStatusVoById(Long id);

    /**
     * 问诊记录
     *
     * @param id
     * @return
     */
    CureConsultListVO getCureConsultListVoById(Long id);

    /**
     * 问诊详情
     *
     * @param consultId 问诊id
     * @return
     */
    CommonResponse<CureConsultDetailVO> detail(Long consultId);

    /**
     * 支付前的问诊查询
     *
     * @param consultId 问诊id
     * @return
     */
    CommonResponse<CureConsultVO> getConsultInfoBeforePay(Long consultId);

    CureConsultVO selectCureByUcPatientIdUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId,@RequestParam("ucDoctorId") Long ucDoctorId,@RequestParam("consultStatus")Integer consultStatus);

    CureConsultVO selectCureByUcPatientIdUcDoctorIdV2(@RequestParam("ucPatientId") Long ucPatientId,@RequestParam("ucDoctorId") Long ucDoctorId,@RequestParam("consultStatus")Integer consultStatus);
    /**
     * 发起问诊
     *
     * @param cureConsultDTO
     * @return
     */
    CommonResponse<SimpleCureConsultVO> startConsult(CureConsultDTO cureConsultDTO);

    /**
     * 医生主动关闭问诊
     *
     * @param consultId
     * @return
     */
    CommonResponse doctorCloseConsult(Long consultId);

    /**
     * 医生主动取消问诊
     *
     * @param consultId
     * @return
     */
    CommonResponse doctorCancelConsult(Long consultId);

    /**
     * 患者主动取消问诊
     *
     * @param consultId
     * @return
     */
    CommonResponse patientCancelConsult(Long consultId, String orderSn);


    /**
     *获取是否开启医助和问诊剩余时间
     *
     * @param doctorId
     * @param patientId
     * @return
     */
    CommonResponse<ConsultInfoVO> getConsultInfo(Long doctorId, Long patientId);

    /**
     * 患者获取和医生的问诊状态和诊费，患者服务调用
     * @param patientId
     * @param doctorIds
     * @return
     */
    CommonResponse<List<PatientDoctorConsultInfoVO>> getConsultInfoByDoctorAndPatient(Long patientId, List<Long> doctorIds);

    /**
     * 医生获取患者的问诊次数
     * @param doctorId
     * @param patientId
     * @return
     */
    CommonResponse<DoctorPatientConsultInfoVO> countConsultByDoctorIdAndPatientId(Long doctorId, Long patientId);

    /**
     * 获取问诊次数
     * @param doctorId
     * @param patientId
     * @return
     */
    Integer getConsultTimesByDoctorIdAndPatientId(Long doctorId, Long patientId);

    /**
     * 问诊次数+1
     * @param doctorId
     * @param patientId
     */
    void increaseConsultTimes(Long doctorId, Long patientId);

    /**
     * 批量获取问诊次数和最近问诊时间
     * @param params
     * @return
     */
    CommonResponse<List<DoctorPatientConsultInfoVO>> batchCountConsultByDoctorIdAndPatientId(List<DoctorPatientConsultInfoVO> params);


    /**
     * 医生获取我的问诊记录
     *
     * @param current       当前页
     * @param size          每页显示条数
     * @param consultStatus 问诊状态：无表示所有，1问诊中，2已结束，5待接诊
     * @return {@link CommonResponse< PageResult< CureConsultListVO>>}
     * @author lx
     * @date 2021/12/22 15:08
     */
    CommonResponse<PageResult<CureConsultListVO>> listDoctorMyConsults(Integer current, Integer size, Integer consultStatus);
    /**
     * 医生接诊或拒诊
     *
     * @param consultId
     * @return {@link CommonResponse}
     * @author lx
     * @date 2021/12/22 15:12
     */
    CommonResponse<Void> doctorAcceptConsult(Long consultId);

    /**
     * 医生拒诊
     *
     * @param consultId
     * @param rejectType
     * @param rejectReason
     * @param remindTime
     * @return {@link CommonResponse}
     * @author lx
     * @date 2021/12/22 15:12
     */
    CommonResponse<Void> doctorRejectConsult(Long consultId, Integer rejectType, String rejectReason, Date remindTime);

    /**
     * 获取问诊状态和剩余时间，
     * 如果是问诊中的，则为剩余问诊时间。如果是待接诊的，则为剩余待接诊时间。
     *
     * @param ucDoctorId 医生用户中心id
     * @param ucPatientId 患者用户中心id
     * @return {@link CommonResponse< ConsultInfoAndTimeLeftVO>}
     * @author lx
     * @date 2021/12/22 15:24
     */
    CommonResponse<ConsultInfoAndTimeLeftVO> getConsultStatusInfoByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId);

    /**
     * 获取问诊状态和剩余时间
     * 如果问诊进心中，取问诊的，否者取配置的
     *
     * @author liuqiuyi
     * @date 2025/11/1 19:31
     */
    CommonResponse<ConsultInfoAndTimeLeftVO> getConsultStatusInfoByUcDoctorIdAndUcPatientIdAndStatus(Long ucDoctorId, Long ucPatientId, Integer consultType);

    /**
     * 获取医生未处理【待接诊和问诊中】的问诊个数
     *
     * @return {@link CommonResponse< ConsultCountVO>}
     * @author lx
     * @date 2021/12/22 15:49
     */
    CommonResponse<ConsultCountVO> countDoctorNotHandleConsult();

    /**
     * 患者发起问诊
     *
     * @param patientStartConsultDTO
     * @return {@link CommonResponse< SimpleCureConsultVO>}
     * @author lx
     * @date 2021/12/31 17:27
     */
    CommonResponse<SimpleCureConsultVO> patientStartGraphicConsult(PatientStartConsultDTO dto);

    CommonResponse<SimpleCureConsultVO> patientStartPhoneConsult(PatientStartConsultDTO dto);

    CommonResponse<SimpleCureConsultVO> patientStartVideoConsult(PatientStartConsultDTO dto);


    CommonResponse<SimpleCureConsultVO> patientStartConsult(PatientStartConsultDTO dto);


    CureConsult handleCallBackBind(ConsultParamDTO params);


    /**
     * 获取当前患者和医生的诊费信息
     * @param ucDoctorId
     * @param patientId
     * @return
     */
    CommonResponse<List<ConsultFeesVO>> getPatientConsultFees(Long ucDoctorId, Long patientId);

    /**
     * 获取医生和患者的问诊次数和上次咨询时间【批量】 多个医生
     *
     * @param params
     * @return {@link CommonResponse< List< DoctorPatientConsultInfoVO>>}
     * @author lx
     * @date 2022/1/17 16:42
     */
    CommonResponse<List<DoctorPatientConsultInfoVO>> batchGetDoctorPatientConsultInfo(List<DoctorPatientConsultInfoVO> params);

    /**
     * 分页获取问诊列表【附带问诊评价信息】
     *
     * @param current
     * @param size
     * @param ucDoctorId
     * @param ucPatientId
     * @return {@link CommonResponse< PageResult<  ConsultEvaluationVO >>}
     * @author lx
     * @date 2022/4/21 14:29
     */
    CommonResponse<PageResult<ConsultEvaluationVO>> pageConsultWithEval(Integer current, Integer size, Long ucDoctorId, Long ucPatientId);

    /**
     * 医助发起问诊
     * @param dto
     * @return
     */
    CommonResponse<SimpleCureConsultVO> doctorAssistantStartConsult(DoctorAssistantStartConsultDTO dto);

    /**
     * 查询问诊状态及群组id
     * @param consultId
     * @return
     */
    CommonResponse<CureConsultInfoVO> getCureConsultInfo(Long consultId);

    /**
     * 线下预约挂号入口 获取问诊id 没有则新开启问诊
     * 击开具处方，1已在问诊中，将该预约单和已存在的问诊进行关联，2不在问诊中，生成一个问诊单，将该问诊与预约单关联，
     * 3待接诊状态自动接诊，4待支付状态关闭待支付订单，生成新问诊，5问诊异常时Toast提示系统异常，请重试
     * 234需要做埋点记录，在运营后台问诊记录中可查。
     * @param reserve
     * @return
     */
    Long forceGetConsultId(CureReserveOrder reserve);

    /**
     * 获取医生出诊时间及已预约人数接口
     * @param doctorId
     * @param queryType
     * @return
     */
    CommonResponse<List<ReserveDateCountVO>> getFutureVisitAndNumInfo(Long doctorId, Integer queryType);

    /**
     * 获取医生出诊时间及已预约人数接口V2
     *
     * @param doctorId
     * @param queryType
     * @param hospitalId
     * @return
     */
    CommonResponse<List<ReserveDateCountVO>> getFutureVisitAndNumInfoV2(Long doctorId, Integer queryType, Long hospitalId);

    /**
     * 预约挂号入口生成
     * @param reserve
     * @return
     */
    Long startReserveConsult(CureReserveOrder reserve);

    /**
     * 查询当前存在的未结束的问诊
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultType
     * @return
     */
    List<CureConsult> getUnclosedConsult(Long ucDoctorId, Long ucPatientId, Integer consultType);

    /**
     * 查询当前存在的进行中的问诊
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    List<CureConsult> getOnGoingConsult(Long ucDoctorId, Long ucPatientId, Integer consultType);


    /**
     * 查询一批患者昨天问诊信息
     * @param ucPatientIds
     * @return
     */
    List<CureConsultPatientDateVO> getYesterdayCureConsults(Set<Long> ucPatientIds);

    /**
     * 医生端，获取问诊统计信息
     *
     * @param request 请求
     * @return {@link CommonResponse}<{@link PageResult}<{@link ConsultDoctorStatisticsVO}>>
     */
    CommonResponse<PageResult<ConsultDoctorStatisticsVO>> getConsultDoctorStatistics(ConsultDoctorStatisticsRequest request);

    /**
     * 医生续方时，获取问诊id
     *
     * 续方底层逻辑改造（包括医生在IM中点击续方），续方发出后，需要把该处方和问诊关联
     * 1不在问诊中，自动生成一条免费的问诊；
     * 2在问诊中，正常发送，将该处方所产生的积分关联到该问诊中；
     * 3待接诊状态，自动接诊；
     * 4待支付状态关闭待支付订单，生成新问诊
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param source 续方来源：6医生主动续方，7患者申请续方。问诊中需要保存此字段
     * @return 问诊id
     */
    Long getConsultIdForXuFang(Long ucDoctorId, Long ucPatientId, Integer source);

    /**
     * 医生续方时，获取问诊id
     *
     * 续方底层逻辑改造（包括医生在IM中点击续方），续方发出后，需要把该处方和问诊关联
     * 1不在问诊中，自动生成一条免费的问诊；
     * 2在问诊中，正常发送，将该处方所产生的积分关联到该问诊中；
     * 3待接诊状态，自动接诊；
     * 4待支付状态关闭待支付订单，生成新问诊
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param source 续方来源：6医生主动续方，7患者申请续方。问诊中需要保存此字段
     * @return 问诊id
     */
    Long getConsultIdForXuFangV2(Long ucDoctorId, Long ucPatientId, Integer source, Long patientProfileId);

    /**
     * 根据患者id和医生id查询最新问诊时间
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    Date getNewCureDateByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId);

    List<CureConsultPatientDateVO> getCureTimeByDateAndId(SimpleIdTimeRequest request);

    Integer  selectCountByDateAndIdAndCreatTime(Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo);

    Result<List<InCureConsultVO>> getListDoctorConsults(List<Long> ucDoctorIdList);

    List<InCureConsultVO> getCureConsultList(List<Long> ucDoctorIdList);

    Result<LatestDoctorVO> getLatestDoctor(Long ucPatientId);

    /**
     * 待接诊工单生成
     */
    List<PatientDoctorCureVO> getCureByDateAndStatus(LocalDate startDate, Integer consultStatus);


    Result getGroupIdByConsult(Long ucDoctorId);

    /**
     * 患者导诊导医，创建导诊群，让医助协助患者绑定医生
     * 如果该患者已绑定医生，直接返回医患群信息
     * 如果该患者未绑定医生，创建患者导诊群，顺带发送欢迎语消息，最后返回导诊群信息，
     *
     * @param medicalGuideDTO 医疗指导dto
     * @return {@link Result}<{@link ConsultGroupInfoVO}>
     */
    Result<ConsultGroupInfoVO> patientMedicalGuide(MedicalGuideDTO medicalGuideDTO);


    ConsultGroupInfoVO createGuideGroupAndSayHelloWhenPatientMedicalGuide(PatientVO patientVO);

    /**
     * 患者发起问诊时发送导诊来源提示消息
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @param groupId
     */
    void sendToGuideMsg(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId);

    Boolean checkConsult(Long ucDoctorId, Long ucPatientId, Long consultId);

    void generateConsultRecord(SyncCureOrderRequest syncCureOrderRequest);

    CureConsult getByConsultId(Long consultId);

    List<CureConsult> listByConsultIdList(List<Long> consultIdList);

    void syncConsultRecord(Date startTime, Date endTime);

    List<CureConsult> selectListByDateAndId(Long ucDoctorId, Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo);

    CureConsultRecentlyVO getConsultRecently(Long ucPatientId, Long ucDoctorId);

    CureConsultRecentlyVO getGraphicsOrPhoneConsultRecently (Long ucPatientId, Long ucDoctorId);

    List<DoctorConsultationFeeConfigVo> getDoctorPhoneConfiguration (Long ucPatientId, Set<Long> ucDoctorIds, Integer configStatus);

    Integer getNoFollowUpReconsultCnt(NoFollowUpReconsultCntRequest request);

    List<NoFollowUpReconsultCntResponse> getNoFollowUpReconsultCntGroupByDoctor(NoFollowUpReconsultCntRequest request);

    List<ReconsultPatientInfoVO> getNoFollowUpReconsultPatients(NoFollowUpReconsultCntRequest request);

    CureConsultPatientDateVO getOnlyConsultRecently(Long ucPatientId, Long ucDoctorId);

    CommonResponse cancelPaymentAndSendCard(Long consultId);

    List<PatientCountDTO> listCureByDate(LocalDate startDate);

    /**
     * 发起首次问诊，推送量表
     * @param consultationPushScaleRequest
     */
    void firstConsultationPushScale(ConsultationPushScaleRequest consultationPushScaleRequest);

    CureConsultPatientDateVO getLastInfo(Long ucPatientId);

    CureConsultVO doctorTeamStartConsult(Long ucDoctorId, Long ucPatientId);

    Boolean checkLastConsultByGroupId(String groupId);

    CureConsultVO patientStartFreeConsultProjectAutoStart(Long ucDoctorId, Long ucPatientId, String groupId, Integer consultSource);

    CureConsult getLatestConsultBefore(Long beforeTime, Long patientId, Long doctorId);

    DoctorCureRecordQuantityVO getDoctorCureRecordQuantity(DoctorCureRecordReq doctorCureRecordReq) throws ParseException;

    PageResult<DoctorCureRecordInfoVO> pageQueryDoctorCureRecord(DoctorCureRecordReq doctorCureRecordReq) throws ParseException;

    Long reduceConsultTimes(Long consultId, String groupId, Long ucDoctorId);

    void giftConsultTimes(GiftConsultTimesReq giftConsultTimesReq);

    List<CureConsultOrderVO> getConsultOrderInfoList(List<Long> consultIdList);

    ConsultOrderCheckInfo getConsultOrderInfo(String ordrSn);

    InitConsultReservationInfoVO getInitConsultReservationInfo(Long ucDoctorId, Long ucPatientId, Integer consultType);

    Long phoneConsultTimer(PhoneConsultTimerDTO phoneConsultTimerDTO);

    Boolean phoneConsultCallback(PhoneConsultCallBackDTO phoneConsultCallbackDTO);

    Boolean phoneConsultCheck(Long consultId);

    List<com.drstrong.health.common.vo.cure.CureConsultVO> queryCureConsultInfoList(List<Long> cureConsultIdList);

    List<DoctorConsultationFeeConfigVo> getDoctorVideoConfiguration(Long ucPatientId, Set<Long> ucDoctorIds, Integer configStatus);

    /**
     * 会议邀请
     *
     * @param consultId
     * @param inviterRole
     */
    void inviteVideoConference(Long consultId, Integer inviterRole);

    /**
     * 获取问诊时长信息
     *
     * @param consultId
     * @return
     */
    ConsultDurationInfoResponse getConsultDurationInfoById(Long consultId);

}
