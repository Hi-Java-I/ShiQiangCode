package com.naiterui.ehp.bs.patient.service;

import com.drstrong.health.common.followup.PatientFollowUpPlanCardVO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.FillHealthInfoMqMsg;
import com.drstrong.health.common.request.SendWorkOrderRequest;
import com.drstrong.health.common.vo.prescription.PatientPrescriptionVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.pool.PatientPoolParam;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.patient.bo.notice.RegisterParamBO;
import com.naiterui.ehp.bs.patient.domain.PatientDoctorBaseInfoVo;
import com.naiterui.ehp.bs.patient.dto.bind.ConsultDoctorTeamDTO;
import com.naiterui.ehp.bs.patient.dto.bind.DrPatientBindDTO;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.DeviceVerifyVO;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.patient.vo.inner.InnerPatientVO;
import com.naiterui.ehp.bs.patient.vo.parameters.BindDoctorRequest;
import com.naiterui.ehp.bs.patient.vo.parameters.BindDoctorVO;
import com.naiterui.ehp.bs.patient.vo.parameters.ChangeBindDoctorRequest;
import com.naiterui.ehp.bs.patient.vo.patient.PatientRealnameCheckVO;
import com.naiterui.ehp.bs.patient.vo.patient.PatientVO;
import com.naiterui.ehp.bs.patient.vo.patient.PersonalRelation;
import com.naiterui.ehp.bs.patient.vo.patient.SimpleInfo;
import com.naiterui.ehp.bs.patient.vo.requestparam.PatientBaseParam;
import com.naiterui.ehp.bs.patient.vo.requestparam.WXParam;
import com.naiterui.ehp.bs.wechat.protocol.result.UserInfo;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * 患者业务逻辑接口
 *
 * @version 2015年6月18日 下午5:07:29 by Amber
 * @Description
 * @see
 */
public interface IPatientService {

    /**
     * B2C端根据患者unionId查询患者私人医生列表
     *
     * @param unionId
     * @return
     * @Description IPatientService.myPrivateDoctor()
     * @Author linhf
     * @Date 2016年4月13日
     * @since 1.0.0
     */
    PageVO<DoctorVO> getMyPrivateDoctors(String unionId, int page, int num) throws BusinessException;

    /**
     * 获取患者基础信息
     *
     * @param id
     * @return 患者vo
     * @throws BusinessException PatientVo <返回值描述>
     * @History 2015年6月19日 下午1:17:01 by Amber
     */
    PatientVO getPatientBaseInfo(Long id) throws PatientBusinessException;

    /**
     * 注册逻辑处理
     * 在当前openId没有用户的情况下创建用户，并获取b2c用户数据。
     *
     * @param wXParam
     * @return
     * @throws BusinessException
     * @Throws 异常信息
     * @History 2015年6月20日 下午2:56:14 by Amber
     */
    PatientVO regist(WXParam wXParam) throws BusinessException;

    /**
     * 登录逻辑处理
     * 通过openId获取患者用户信息、加密信息以及b2c用户信息。
     *
     * @param openId
     * @return 患者实体信息含患者id，加密sign，患者b2c用户id（可能没有）
     * @throws BusinessException PatientVo <用户不存在>
     * @History 2015年6月20日 下午3:01:00 by Amber
     */
    PatientVO login(String openId) throws BusinessException;

    /**
     * 保存患者基础信息
     *
     * @param patientId 患者id
     * @param baseParam 基础信息
     * @return PatientVo <返回值描述>
     * @History 2015年6月24日 下午7:36:28 by Amber
     */
    PatientVO saveBaseInfo(Long patientId, PatientBaseParam baseParam) throws BusinessException;

    /**
     * 保存手机号 IPatientService.savePhone()<BR> <P>Author : Amber </P> <P>Date :
     * 2015年9月17日 </P>
     *
     * @param patientId 目标患者
     * @param phoneNum  新手机号
     * @return
     * @throws PatientBusinessException
     */
    PatientVO savePhone(Long patientId, String phoneNum) throws PatientBusinessException;

    void savePhone(String unionId, String phone) throws BusinessException;

    /**
     * 通过ID获取患者简单的基本信息
     * IPatientService.getSimpleInfo()
     *
     * @param patientId
     * @return
     * @Author wangzehao
     * @Date 2016年7月22日
     * @since 1.0.0
     */
    SimpleInfo getSimpleInfo(Long patientId);

    /**
     * 获取患者简报
     *
     * @param patientId 患者id
     * @param unionKey  密钥
     * @return PatientVo <患者简要信息>
     * @History 2015年6月25日 下午2:35:23 by Amber
     */
    PatientVO getSimpleInfo(Long patientId, String unionKey) throws PatientBusinessException;

    /**
     * 提交意见
     *
     * @param patientId  患者id
     * @param suggestion
     * @param phone      手机号
     *                   void <返回值描述>
     * @History 2015年6月25日 下午10:55:28 by Amber
     */
    void saveSuggest(Long patientId, String suggestion, String phone) throws PatientBusinessException;

    /**
     * b2c用户信息绑定
     *
     * @param unionId 唯一标识
     * @param userId  b2c用户id
     * @throws Exception void <返回值描述>
     * @History 2015年6月27日 下午2:59:28 by Amber
     */
    void addUser(String unionId, Long userId) throws PatientBusinessException;

    /**
     * 增加新欢患者积分
     *
     * @param patientId 患者id
     * @return void <返回值描述>
     * @throws Exception
     * @History 2015年7月3日 下午11:25:26 by Amber
     */
    void addNewPatientPoint(Long patientId) throws PatientBusinessException;

    /**
     * 用户手机号唯一校验
     *
     * @param phoneNum 手机号
     * @return boolean <true:通过，目标手机号不存在；false：不通过，手机号已存在>
     * @History 2015年7月5日 下午9:22:43 by Amber
     */
    boolean unionValidate(String phoneNum);

    boolean unionValidate(String phoneNum, Long patientId);

    /**
     * 获取患者私人医生信息，是否有私人医生。
     * IPatientService.getPersonalInfo()<BR> <P>Author : Amber </P> <P>Date :
     * 2015年8月6日 </P>
     *
     * @param openId
     * @return
     * @throws Exception
     */
    PatientVO getPersonalInfo(String openId) throws PatientBusinessException;

    /**
     * 提供获取用户信息的接口，用于b2c创建处方药回拨单信息纪录了。
     * IPatientService.getPatientInfoForB2c()<BR> <P>Author : Amber </P> <P>Date
     * : 2015年8月8日 </P>
     *
     * @param unionId
     * @return
     */
    PatientVO getPatientInfoForB2c(String unionId) throws PatientBusinessException;

    /**
     * <发放优惠券>
     *
     * @param patientParam
     * @param personalRelation
     *
     * @throws BusinessException void <返回值描述>
     * @Throws 异常信息
     * @History 2015年11月10日 下午2:17:57 by Amber
     */
    //Rvoid sendCoupon(WXParam patientParam, PersonalRelation personalRelation) throws BusinessException;

    /**
     * <补发优惠券>
     *
     * @param patients void <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015年11月10日 下午4:41:54 by Amber
     */
    // void addCoupon(String[] patients);

    /**
     * <获取患者手机号>
     *
     * @param unionId
     * @return
     * @throws BusinessException Map<String,String> <返回值描述>
     * @Throws 异常信息
     * @History 2015年11月13日 下午1:57:34 by Amber
     */
    Map<String, String> getPatientPhone(String unionId) throws BusinessException;

    /**
     * 取消关注公众号 IPatientService.cancelAttend()
     *
     * @param openId
     * @throws BusinessException
     * @Author Amber
     * @Date 2015年12月3日
     * @since 1.0.0
     */
    void cancelAttend(String openId) throws BusinessException;

    /**
     * 获取用户openId IPatientService.getOpenId()
     *
     * @param unionId
     * @return
     * @throws BusinessException
     * @Author Amber
     * @Date 2015年12月3日
     * @since 1.0.0
     */
    PatientVO getOpenId(String unionId) throws BusinessException;

    /**
     * 注册加绑定 IPatientService.registAndBind()</p>
     * 包含注册加绑定逻辑，如果医生id为空，为自主注册，否则为推荐注册。
     *
     * @param patientParam
     * @param doctorId
     * @return
     * @Author Amber
     * @Date 2015年12月5日
     * @since 1.0.0
     */
    PersonalRelation registAndBind(WXParam patientParam, Long doctorId, Long activityId, Integer source) throws Exception;

    /**
     * IPatientService.registAndBind4PC()
     * 包含注册加绑定逻辑，如果医生id为空，为自主注册，否则为推荐注册,reportId为患者提交的报告id。
     *
     * @param patientParam
     * @param doctorId
     * @param reportId
     * @param activityId
     * @param qrcodeSource 扫码来源(1：患者邀请医生二维码（默认）；2:活动找医生二维码；3：场景二维码;4 :pc)
     * @return
     * @throws BusinessException
     * @Author chenlin
     * @Date 2016年11月7日
     * @since 1.0.0
     */
    PersonalRelation registAndBind4PC(WXParam patientParam, Long doctorId, Long reportId, Long activityId, Integer qrcodeSource) throws Exception;

    /**
     * 获取患者实体
     * IPatientService.getPatient()
     *
     * @param patientId
     * @return
     * @throws BusinessException
     * @Author Amber
     * @Date 2015年12月8日
     * @since 1.0.0
     */
    Patient getPatient(Long patientId);

    /**
     * 更新患者为未取消关注状态
     * IPatientService.updateCancelNo()
     *
     * @param unionId
     * @Author Amber
     * @Date 2015年12月14日
     * @since 1.0.0
     */
    void updateNoCancel(String unionId);

    /**
     * 是否存在私有医生
     * IPatientService.getPersonalIds()
     *
     * @param patientId
     * @return
     * @Author YongYang
     * @Date 2016年7月21日
     * @since 1.0.0
     */
    List<BigInteger> getPersonalIds(Long patientId);

    /**
     * 通过患者ID，分页获取患者积分
     * IPatientService.getBalance()
     *
     * @param patientId 患者ID
     * @param page
     * @param num
     * @return
     * @Author wangzehao
     * @Date 2016年7月22日
     * @since 1.0.0
     */
    String getBalance(Long patientId, int page, int num) throws IOException;

    /**
     * 根据用户在微信sdk的授权码进行注册患者用户
     * IPatientService.savePatientByAccessCode()
     *
     * @param accessCode
     * @param deviceSn
     * @param request
     * @return
     * @throws Exception
     * @Author chenlin
     * @Date 2016年7月22日
     * @since 1.0.0
     */
    Patient savePatientByAccessCode(String accessCode, String deviceSn, HttpServletRequest request) throws BusinessException;

    /**
     * 获取校验信息
     * IPatientService.getVerifyInfo()
     *
     * @param patientId
     * @param deviceSN
     * @return
     * @throws PatientBusinessException
     * @Author chenlin
     * @Date 2016年8月5日
     * @since 1.0.0
     */
    DeviceVerifyVO getVerifyInfo(Long patientId, String deviceSN) throws PatientBusinessException;

    /**
     * 根据患者提交的咨询报告id查询对应的医生
     * IPatientService.getDoctorIdByReportId()
     *
     * @param reportId
     * @return
     * @Author chenlin
     * @Date 2016年11月7日
     * @since 1.0.0
     */
    Long getDoctorIdByReportId(Long reportId);

    /**
     * 根据患者unionId获取患者信息
     * IPatientService.getPatientByUnionId()
     *
     * @param unionId
     * @return
     * @Author guoyongxiang
     * @Date 2017年9月19日
     * @since 2.11.0
     */
    InnerPatientVO getPatientById(String unionId, Long patientId);

    /**
     * <pre>
     *     获取患者医生是否全部禁用，如果禁用返回true，否则返回false
     * </pre>
     *
     * @param patientId 患者ID
     * @return 禁用返回true，没有返回false
     */
    void isAllDoctorsDisable(Long patientId) throws PatientBusinessException;

    /**
     * <pre>
     *     医患关系是否删除，如果已经删除，那么返回true，否则返回false
     * </pre>
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     * @return 如果已经删除，那么返回true，否则返回false
     */
    void isdDleteDoctorPatientRelation(Long doctorId, Long patientId) throws BusinessException;

    /**
     * 注册-保存患者信息
     *
     * @param register 用户注册信息
     */
    void saveRegisterInfo(Integer agencyId, RegisterParamBO register) throws BusinessException;


    /**
     * 患者关注公众号更新openId
     *
     * @param ucUserId
     * @param openId
     * @param agencyId
     */
    void updateOpenId(Long ucUserId, String openId, Integer agencyId);

    void saveRegisterInfoByUserCenter(Patient patient) throws BusinessException;


    void scanBind(BindDoctorVO bindDoctorVO) throws BusinessException;


    DrPatientBindDTO scanBindWithValue(BindDoctorVO bindDoctorVO) throws BusinessException;

    /**
     * 微信H5授权，业务code换取token
     *
     * @param code
     * @return
     */
    String updateCode2token(String code) throws PatientBusinessException;

    /**
     * 医生处理患者求药，暂停用药模板消息通知
     *
     * @param requireReplyTemplateMsgBO
     */
    public void requireProcessNotice(RequireReplyTemplateMsgBO requireReplyTemplateMsgBO);

    /**
     * 根据openId获取医生Id
     *
     * @param openId
     * @return
     */
    String getDoctorByOpenId(String openId);

    /**
     * 去健康管家页面
     *
     * @param doctorId
     * @param patientId
     */
    void toHealthSteward(Long doctorId, Long patientId);

    /**
     * 注销患者
     *
     * @param phone 患者手机号
     * @return 患者ID
     */
    Long deregister(String phone) throws BusinessException;

    /**
     * 医患关系简单绑定
     * <p> 仅绑定医患关系和创建环信群聊 </>
     *
     * @param ucPatientId 账户中心的患者 id
     * @param ucDoctorId  医生 id (账户中心 id)
     * @return IM 群聊 id
     * @throws BusinessException 业务异常
     * @author liuqiuyi
     * @date 2022/4/14 19:32
     */
    String simpleBindDoctor(Long ucPatientId, Long ucDoctorId) throws BusinessException;

    void bindDoctor(String openId, Long doctorId, Patient patient) throws BusinessException;

    /**
     * MCN 老患者绑定医生
     *
     * @param ucPatientId
     * @param doctorId
     * @throws BusinessException
     */
    void bindDoctor(Long ucPatientId, Long doctorId) throws BusinessException;

    String bindPatientDoctor(BindDoctorVO bindDoctorVO) throws BusinessException;

    void changeBindDoctor(ChangeBindDoctorRequest changeBindDoctor);

    void deleteDoctorBind(ChangeBindDoctorRequest changeBindDoctor);

    void recoverDoctorBind(ChangeBindDoctorRequest changeBindDoctor);

    DrPatientBindDTO bindPatientDoctorWithValue(BindDoctorVO bindDoctorVO) throws BusinessException;

    Boolean checkPatientBindDoctor(Long ucDoctorId);

    void sendHealthInfo(Long ucPatientId, Long ucDoctorId, String groupId);


    void sendAuthenticationMessage(Doctor doctor, Integer agencyId, String openId);

    /**
     * @param agencyId
     * @param openId
     */
    void sendMessageByUserCenter(Long ucPatientId, Integer agencyId, String openId, String content);

    void sendNewMessageByUserCenter(Long doctorId, Integer agencyId, String openId);


    void wechatRegisterHandler(Long ucUserId) throws BusinessException;

    void registerHandler(Long userId, int registerType) throws BusinessException;

    String getPatientHeadUrlById(Long ucUserId);

    void bindCache(String unionId, Long doctorId, Integer source);

    void bindCache(String unionId, BindDoctorVO bindDoctorVO);

    void addBindSourceCache(Long ucUserId, Long doctorId, Integer source);

    void addBindSourceCache(Long ucUserId, BindDoctorVO bindDoctorVO);

    /**
     * 患者是否发起三方回话权限
     */
    Boolean checkImLimit(Long ucPatientId);

    Boolean existPatientDoctorRelation(String phone, Long ucDoctorId);

    Map<String, Long> getUserIdsByPhoneNum(List<String> patientPhoneNums);

    void testCreateFillHealthInfoWorkOrder(FillHealthInfoMqMsg fillHealthInfoMqMsg);

    Doctor getDoctor(Long doctor);

    String bindDoctorWithSource(BindDoctorRequest bindDoctorRequest);

    PageResult<PatientPoolVO> getPatientPoolList(PatientPoolParam patientPoolParam);

    PageResult<PatientPoolVO> getPatientPoolInfoList(PatientPoolParam patientPoolParam);

    /**
     * 发送补充诊疗记录卡片
     *
     * @return
     */
    void sendInvitePreOffline(Doctor doctor, Patient patient, Integer source);

    /**
     * 患者确认复诊日期，发送公众号消息
     *
     * @return
     */
    void sendPatientCureMessage(Long ucDoctorId, Long ucPatientId, Integer createdAccountType);

    /**
     * 扫码绑定医生3小时后，未补充诊疗记录或开方，推送卡片
     *
     * @return
     */
    void dealHealthInfoMsg(UserInfo user, DrPatientBindDTO drPatientBindDTO, Integer agencyId, Long ucUserId, Long groupId);

    void recordEffectiveScanCash(String unionId);

    /**
     * 患者修改复诊日期，发送公众号消息
     *
     * @return
     */
    void sendPatientofficialAccountMessage(Long ucDoctorId, Long ucPatientId, String reserveDate, Long reserveId);

    PatientRealnameCheckVO realnameValidationCheck();

    void repairPatientNamePY(List<Long> patientUcIds);

    void consultDoctorTeam(ConsultDoctorTeamDTO request);

    Map<String, Boolean> canSendSupplementMedicalRecordWorkOrderOrNot(List<SendWorkOrderRequest> sendWorkOrderRequest);

    PageResult<PatientFollowUpPlanCardVO> pageQueryFollowUpPlanCard(Integer pageNo, Integer pageSize, Long doctorUcId, String patientProfileSearchKey);

    PageResult<PatientPrescriptionVO> pageQueryPrescriptionInfo(Long doctorUcId, String patientProfileSearchKey, Integer pageNo, Integer pageSize);

    /**
     * 获取患者和医生关系创建时间,可用于判断是否绑定
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    PatientDoctorBaseInfoVo queryBaseInfoById(Long ucDoctorId, Long ucPatientId);

    boolean canSendSupplementMedicalRecordWorkOrderOrNot(Long ucDoctorId, Long ucPatientId);
}
