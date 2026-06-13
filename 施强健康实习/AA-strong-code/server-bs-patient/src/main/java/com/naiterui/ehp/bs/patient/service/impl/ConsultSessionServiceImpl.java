package com.naiterui.ehp.bs.patient.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.payment.RefundRequestBO;
import com.naiterui.ehp.bp.bo.payment.UnifiedOrderRequestBO;
import com.naiterui.ehp.bp.bo.payment.UnifiedOrderResultBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.constants.OrderSnType;
import com.naiterui.ehp.bp.constants.PayStatus;
import com.naiterui.ehp.bp.domain.ConsultBill;
import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.ehp.bp.domain.Department;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.ehp.bp.domain.Hospital;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.biz.AppJumpProtocol;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bp.utils.notice.AppPushUtil;
import com.naiterui.ehp.bs.patient.bo.OpenConsultSessionInfoBO;
import com.naiterui.ehp.bs.patient.bo.SendPatientBillBO;
import com.naiterui.ehp.bs.patient.constants.PatientJumperEnum;
import com.naiterui.ehp.bs.patient.dao.IConsultBillDao;
import com.naiterui.ehp.bs.patient.dao.IConsultSessionDao;
import com.naiterui.ehp.bs.patient.dao.IDepartmentDao;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.dao.IDrMessageConsultChargeDao;
import com.naiterui.ehp.bs.patient.dao.IDrMessageConsultOrderDao;
import com.naiterui.ehp.bs.patient.dao.IHospitalDao;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.domain.ConsultActivityOrder;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.ImFeginClient;
import com.naiterui.ehp.bs.patient.rpc.IRemoter;
import com.naiterui.ehp.bs.patient.service.IConsultBillService;
import com.naiterui.ehp.bs.patient.service.IConsultSessionService;
import com.naiterui.ehp.bs.patient.service.IMessageConsultOrderService;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.ImgUtil;
import com.naiterui.ehp.bs.patient.utils.OrderUtils;
import com.naiterui.ehp.bs.patient.utils.SMSUtil;
import com.naiterui.ehp.bs.patient.utils.SMSUtil.Template;
import com.naiterui.ehp.bs.patient.utils.TitleUtil;
import com.naiterui.ehp.bs.patient.utils.cache.BaseParamCacheUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.utils.constants.StringConstant;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.ConsultDetail;
import com.naiterui.ehp.bs.patient.vo.ConsultListParamVO;
import com.naiterui.ehp.bs.patient.vo.consult.ConsultVO;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.patient.vo.im.Message.Extend;
import com.naiterui.ehp.bs.patient.vo.im.TextMessage;
import com.naiterui.ehp.bs.patient.vo.inquiry.ConsultOrderConstant;
import com.naiterui.ehp.bs.patient.vo.inquiry.MessageConsultOrderVO;
import com.naiterui.ehp.bs.patient.vo.parameters.DepartmentVO;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.service.impl.WebAuthorizeApiServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 问诊会话业务接口实现
 *
 * @author Amber
 * @since 1.0.0
 */
@Service
public class ConsultSessionServiceImpl implements IConsultSessionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultSessionServiceImpl.class);

    /**
     * 患者域名
     */
    private static final String PATIENT_URL = ConfigKeyUtil.getString("patient.url");
    /**
     * 图文咨询域名
     */
    private static final String CONSULT_URL = ConfigKeyUtil.getString("consult.url");

    private final IDoctorDao doctorDao;
    private final IPatientDao patientDao;
    private final IPatientService patientService;
    private final IHospitalDao hospitalDao;
    private final IDepartmentDao departmentDao;
    private final IConsultBillDao consultBillDao;
    private final IConsultSessionDao consultSessionDao;
    private final IConsultBillService consultBillService;
    private final IDrMessageConsultOrderDao drMessageConsultOrderDao;
    private final IDrMessageConsultChargeDao drMessageConsultChargeDao;
    //private final IConsultActivityOrderDao consultActivityOrderDao;
    private final IRemoter remoter;
    private final ICustomMsgApiService customMsgApiService;
    private final WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl;

    @Autowired
    private ImFeginClient imFeginClient;

    @Autowired
    private IMessageConsultOrderService messageConsultOrderService;

    public ConsultSessionServiceImpl(IConsultBillDao consultBillDao, IDoctorDao doctorDao, IPatientDao patientDao, IPatientService patientService, IHospitalDao hospitalDao, IDepartmentDao departmentDao, IConsultSessionDao consultSessionDao, IRemoter remoter, IConsultBillService consultBillService
            , IDrMessageConsultOrderDao drMessageConsultOrderDao, IDrMessageConsultChargeDao drMessageConsultChargeDao, ICustomMsgApiService customMsgApiService, WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl) {
        this.consultBillDao = consultBillDao;
        this.doctorDao = doctorDao;
        this.patientDao = patientDao;
        this.patientService = patientService;
        this.hospitalDao = hospitalDao;
        this.departmentDao = departmentDao;
        this.consultSessionDao = consultSessionDao;
        this.remoter = remoter;
        this.consultBillService = consultBillService;
        this.drMessageConsultOrderDao = drMessageConsultOrderDao;
        this.drMessageConsultChargeDao = drMessageConsultChargeDao;
        this.customMsgApiService = customMsgApiService;
        //this.consultActivityOrderDao = consultActivityOrderDao;
        this.webAuthorizeApiServiceImpl = webAuthorizeApiServiceImpl;
    }


    @Override
    public PageVO<ConsultVO> getMyConsultSessions(Long patientId, int page, int num) throws BusinessException {

        // 用户校验
        Patient patient = this.patientDao.get(patientId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("getConsultSessions Error ; patient not exist : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("getConsultSessions Error ; patient account status wrong : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        // 返回结果分页信息VO
        PageVO<ConsultVO> consultPageVO = new PageVO<>();

        // 分页获取问诊会话信息实体，不含进行中的问诊
        Page<ConsultSession> sessionPage = this.consultSessionDao.getConsultSessionPage(patientId, page, num);
        // 会话实体数据集合
        List<ConsultSession> sessions = sessionPage.getResult();
        // 问诊VO列表结果集
        List<ConsultVO> consultVOs = new ArrayList<>();
        // 问诊记录账单id
        List<Long> billIds = new ArrayList<>();

        for (ConsultSession session : sessions) {

            // 会话已产生账单
            if (session.getBillId() != null) {
                billIds.add(session.getBillId());
            }

            // 问诊信息VO
            ConsultVO consultVO = new ConsultVO();
            consultVO.setConsultId(session.getId());
            consultVO.setBillId(session.getBillId());
            consultVO.setCommentStatus(session.getCommnetStatus());
            consultVO.setHaveAppraise(session.getCommnetStatus() == ConsultSession.HAVE_COMMENT);

            // 医生信息
            Long doctorId = session.getDoctorId();
            // 医生存在时，设置基本信息到相应会话信息
            if (doctorId != null) {
                // 初始化医生数据
                Doctor doctor = this.doctorDao.get(doctorId);
                if (doctor != null) {
                    DoctorVO doctorVO = new DoctorVO();
                    doctorVO.setName(doctor.getName());// 姓名

                    // 科室信息
                    if (null != doctor.getDepartmentId() && doctor.getDepartmentId() != 0) {// 存在科室，且非自定义
                        // 缓存中获取科室信息
                        DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
                        if (departmentVO != null) {// 缓存中存在科室
                            doctorVO.setDepartment(departmentVO.getName());// 科室名
                        } else {// 缓存没有科室信息，数据库读取
                            Department department = this.departmentDao.get(doctor.getDepartmentId());
                            doctorVO.setDepartment(department == null ? "" : department.getName());// 科室名，查不到科室是设置""
                        }
                    } else {// 否则按自定义科室名显示
                        doctorVO.setDepartment(doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment());
                    }

                    // 获取医生医院信息
                    if (null != doctor.getHospitalId() && doctor.getHospitalId() != 0) {// 存在医院id，且非自定义
                        String hpName = this.doctorDao.getHospitalName(doctor.getHospitalId());// 数据库获取医院名
                        doctorVO.setHospital(hpName == null ? "" : hpName);// 设置医院名，未查询到时设置为""
                    } else {// 自定义医院
                        doctorVO.setHospital(doctor.getHospitalName());// 设置医院名
                    }

                    // 认证状态
                    doctorVO.setAuthStatus(doctor.getStatus());

                    consultVO.setDoctor(doctorVO);
                }
            }

            // 基础信息
            consultVO.setAmount(session.getCost());// 问诊费用
            consultVO.setHaveRecom(session.getRecomDrugFlag() == ConsultSession.HAVE_RECOM);// 是否有推荐用药

            consultVO.setStartTime(DateUtil.formatDate(session.getStartTime(), DateUtil.DATE_TIME_FORMAT));// 开始时间
            consultVO.setEndTime(DateUtil.formatDate(session.getEndTime(), DateUtil.DATE_TIME_FORMAT));// 结束时间

            consultVOs.add(consultVO);

        }

        // TODO: 2017/6/9 王泽浩 这里需要看以下逻辑是否在使用，和前端确认

        // 批量获取问诊账单支付状态
        Map<Long, ConsultBill> payStatus = this.consultBillService.getConsultBillPayStatus(billIds);
        for (ConsultVO consult : consultVOs) {
            ConsultBill bill = payStatus.get(consult.getBillId());
            if (bill == null) {
                continue;
            }
            consult.setHavePay(bill.getPayStatus() != ConsultBill.PAY_STATUS_NO_PAID);
            // 是否以支付
            if (bill.getPayStatus() == ConsultBill.PAY_STATUS_NO_PAID) {
                // 问诊未支付状态
                consult.setStatus(PatientConstant.CONSULT_STATUS_MAP.get(bill.getPayStatus()));
            } else {
                // 问诊未状态
                consult.setStatus(PatientConstant.CONSULT_COMMENT_STATUS_MAP.get(consult.getCommentStatus()));
            }

            if (bill.getResourceType() == ConsultBill.RESOURCE_TYPE_NORMAL || bill.getResourceType() == ConsultBill.RESOURCE_TYPE_FREE) { //
                // 正常的需要支付，其他为医生不收费或医生主动发起
                consult.setNeedPay(true);// 需要支付
            } else {
                consult.setNeedPay(false);// 不需要支付
            }
        }

        // 处理分页信息
        consultPageVO = CustomizedPageConvertor.pageConvert(sessionPage, consultVOs);
        return consultPageVO;
    }

    @Override
    public Map<String, Object> getPatientConsultStatus(Long patientId) {
        Map<String, Object> result = new HashMap<>();
        // 未结束的会话数
        int noEnd = this.consultSessionDao.getNotEndConsult(patientId);
        // 未支付的账单列表
        List<ConsultBill> bills = this.consultBillDao.getUnPayBills(patientId);
        result.put("noEnd", noEnd);
        if (bills != null && bills.size() > 0) {
            result.put("noPay", bills.size());
            ConsultSession session = this.consultSessionDao.getConsultSessionByBill(bills.get(0).getId());
            result.put("noPayId", session == null ? null : session.getId());
        } else {
            result.put("noPay", 0);
            result.put("noPayId", null);
        }
        return result;
    }

    @Override
    public ConsultSession getConsultSessionById(Long consultId) {
        return this.consultSessionDao.getConsultSession(consultId);
    }

    @Override
    public ConsultSession getLastConsultByPatientAndDoctor(Long patientId, Long doctorId) {
        return this.consultSessionDao.getLastConsultByPatientAndDoctor(patientId, doctorId);
    }

    /**
     * 根据会话、咨询ID获取对应咨询记录
     * IConsultSessionService.getConsultSession()
     *
     * @param consultId 聊天咨询id
     * @param sessionId 会话id
     *
     * @return
     *
     * @throws BusinessException
     * @Author Gaoll
     * @Date 2016年8月7日
     * @since HZD-1.0.0
     */
    @Override
    public ConsultSession getConsultSession(Long consultId, String sessionId) throws BusinessException {
        ConsultSession consultSession;
        if (null != consultId) {
            consultSession = this.getConsultSessionById(consultId);
        } else if (StringUtils.isNotBlank(sessionId)) {
            consultSession = this.consultSessionDao.getConsultSessionBySessionId(sessionId);
        } else {
            LOGGER.error("getConsultSession ERROR ; illegal consultId or sessionId : consultId=null，seeesionId={}", sessionId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 判断医患关系是否删除
        this.patientService.isdDleteDoctorPatientRelation(consultSession.getDoctorId(), consultSession.getPatientId());
        return consultSession;
    }

    @Override
    public OpenConsultSessionInfoBO getConsultSession(Long doctorId, Long patientId, String sendMsg) throws PatientBusinessException {
        LOGGER.debug("患者发送消息开启会话 doctorId = {}, patientId = {}, sendMsg = {}", doctorId, patientId, sendMsg);
        Map<String, String> params = new HashMap<>();
        TextMessage textMessage = new TextMessage(patientId, doctorId, sendMsg);
        /*
         * 2.17 Add By dongqing 标识活动付费咨询, 免费会话
         */
        TextMessage.Extend exd = new TextMessage.Extend();
        exd.setConsultPayStatus(Extend.CONSULT_PAY_TYPE_ACTIVITY);
        exd.setConsultSourceType(CommonConstant.CONSULT_TYPE_ACTIVITY);
        exd.setIgnoreCharge(true);
        exd.setSummary(ConfigKeyUtil.getString("consult_activity_doctor_message_summary"));
        textMessage.setExd(exd);
        try {
            params.put("messages", JacksonMapper.toJson(Lists.newArrayList(textMessage)));
        } catch (JsonProcessingException e) {
            LOGGER.error("json 转换异常 {}", textMessage, e);
            throw new PatientBusinessException(ExceptionCodes.JSON_ERROR, e);
        }
        params.put("origin", HeaderConstant.HEADER_ORIGIN_PATIENT_WX + "");
        params.put("platform", HeaderConstant.HEADER_PLATFORM_PC + "");
        // String result = HttpRequestUtils.doPost(ConfigKeyUtil.getString("im.msg.url"), params);
        String result = RpcHttpUtils.syncCallPost(ConfigKeyUtil.getString("im.msg.url"), params).getData();
        JsonNode data;
        try {
            data = JacksonMapper.toNode(result).get("data").get(0);
        } catch (IOException e) {
            LOGGER.error("开启会话失败 doctorId = {}, patientId = {}", doctorId, patientId, e);
            throw new PatientBusinessException(ExceptionCodes.FAILED, e);
        }
        String sessionId = data.get("sessionId").asText();
        long consultSessionId = data.get("consultSessionId").asLong();
        return new OpenConsultSessionInfoBO(sessionId, consultSessionId);
    }

    @Override
    public PageVO<ConsultDetail> findConsultList(ConsultListParamVO params) throws Exception {

        Map<String, String> paramMap = new HashMap<>();
        // paramMap.put("token", value);
        paramMap.put("patientId", this.convertValue(params.getPatientId()));
        paramMap.put("doctorId", this.convertValue(params.getDoctorId()));
        paramMap.put("status", this.convertValue(params.getStatus()));
        paramMap.put("pageNo", this.convertValue(params.getPageNo()));
        paramMap.put("pageSize", this.convertValue(params.getPageSize()));
        paramMap.put("orderBy", this.convertValue(params.getOrderBy()));

        PageVO<ConsultDetail> resultPageVO = null;

        String ptSessionUrl = ConfigKeyUtil.getString("im.ptList.url");
        HttpClientUtil.HttpVO responseVO = RpcHttpUtils.syncCallPost(ptSessionUrl, paramMap);
        String responseStr = null == responseVO ? "" : responseVO.getData();

        try {
            if (StringUtils.isNotBlank(responseStr)) {
                JsonNode resultNode = JacksonMapper.toNode(responseStr);
                int code = resultNode.get("code").intValue();
                String resultData = resultNode.get("data").get(0).toString();
                if (code == 0) {
                    resultPageVO = JacksonMapper.toObj(resultData, new TypeReference<PageVO<ConsultDetail>>() {
                    });
                    this.handleDoctorMessage(resultPageVO);
                }
            }
        } catch (Exception e) {
            LOGGER.error("findPatientConsultList ERROR ; ", e);
        }
        if (null == resultPageVO) {
            resultPageVO = new PageVO<>();
        }
        return resultPageVO;

    }

    /**
     * ConsultSessionServiceImpl.handleDoctorMessage()
     *
     * @param resultPageVO
     *
     * @return
     *
     * @Author Gaoll
     * @Date 2016年8月12日
     * @since HZD-1.0.0
     */
    private void handleDoctorMessage(PageVO<ConsultDetail> resultPageVO) {

        if (null == resultPageVO || null == resultPageVO.getResult() || resultPageVO.getResult().isEmpty()) {
            return;
        }
        List<ConsultDetail> resultResult = resultPageVO.getResult();

        // 构建参数
        Set<Long> doctorIdSet = new HashSet<>();
        for (ConsultDetail consultDetail : resultResult) {
            Long doctorId = ConsultDetail.CONSULT_SOURCE_PATIENT == consultDetail.getRelation() ? consultDetail.getToId() : consultDetail.getFromId();
            doctorIdSet.add(doctorId);
        }
        Map<Long, Doctor> doctorMap = this.doctorDao.getDoctorMap(doctorIdSet);
        Set<Integer> hospitalIdSet = new HashSet<>();
        for (Doctor tempDoctor : doctorMap.values()) {
            hospitalIdSet.add(tempDoctor.getHospitalId());
        }
        Map<Integer, Hospital> hospitalMap = this.hospitalDao.getHospitalMap(hospitalIdSet);

        // Consult医生信息封装
        for (ConsultDetail consultDetail : resultResult) {
            Long doctorId = ConsultDetail.CONSULT_SOURCE_PATIENT == consultDetail.getRelation() ? consultDetail.getToId() : consultDetail.getFromId();

            Doctor doctor = doctorMap.get(doctorId);
            if (null == doctor) {
                continue;
            }

            String doctorTitle = null == doctor.getTitleId() ? "" : "·" + TitleUtil.getTitle(doctor.getTitleId());
            consultDetail.setName(doctor.getName());
            consultDetail.setHeadUrl(ImgUtil.getDoctorPhoto(doctor.getHeadUrl()));
            consultDetail.setStatus(doctor.getStatus());

            if (null == doctor.getDepartmentId() || doctor.getDepartmentId() <= 0) {
                consultDetail.setDepartment(StringUtils.isBlank(doctor.getCustomDepartment()) ? "" : doctor.getCustomDepartment() + doctorTitle);
            } else {
                DepartmentVO tempDepartment = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
                consultDetail.setDepartment(null == tempDepartment ? "" : tempDepartment.getName() + doctorTitle);
            }

            if (null == doctor.getHospitalId() || doctor.getHospitalId() <= 0) {
                consultDetail.setHospital(StringUtils.isBlank(doctor.getHospitalName()) ? "" : doctor.getHospitalName());
            } else {
                Hospital tempHospital = hospitalMap.get(doctor.getHospitalId());
                consultDetail.setHospital(null == tempHospital ? "" : tempHospital.getName());
            }
        }
    }

    /**
     * 参数转换
     * ConsultSessionServiceImpl.convertValue()
     *
     * @param source
     *
     * @return
     *
     * @Author Gaoll
     * @Date 2016年8月12日
     * @since HZD-1.0.0
     */
    private String convertValue(Object source) {
        return null == source ? "" : source.toString();
    }

    @Override
    public Map<String, Object> getPatientConsultFee(Long patientId, Long doctorId) throws BusinessException {

        Doctor doctor = this.doctorDao.get(doctorId);
        // 患者不存在
        if (doctor == null) {
            LOGGER.error("getPatientConsultPayInfo Error ; doctor not exist : doctorId {}", doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }

        // 医生被禁用
        if (1 == doctor.getAccountStatus()) {
            LOGGER.error("getPatientConsultPayInfo Error ; doctor account error : doctorId {}", doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_ACCOUNT_ERROR);
        }
        // 校验医患关系
        this.patientService.isdDleteDoctorPatientRelation(doctorId, patientId);
        Map<String, Object> consultPayInfoMap = new HashMap<>();
        consultPayInfoMap.put("doctorId", doctorId);
        int doctorStatus = doctor.getStatus();
        if (Doctor.AUTH_STATUS_SUCCESS == doctorStatus) {
            // 审核通过--表示已认证
            consultPayInfoMap.put("drStatus", Doctor.AUTH_STATUS_SUCCESS);
            consultPayInfoMap.put("drHeaderUrl", ImgUtil.getDoctorPhoto(doctor.getHeadUrl()));
        } else {
            // 其他状态都置为0，表示未认证
            consultPayInfoMap.put("drStatus", 0);
            consultPayInfoMap.put("drHeaderUrl", "");
        }
        consultPayInfoMap.put("drName", doctor.getName());
        consultPayInfoMap.put("patientId", patientId);
        Integer consultCost = this.drMessageConsultChargeDao.getChargeById(doctorId, patientId);
        consultPayInfoMap.put("price", consultCost);

        //问诊状态判断
        //查询当前进行中的问诊订单
        DrMessageConsultOrder consultOrder = this.drMessageConsultOrderDao.findByPatientAndDoctorAndStatus(patientId, doctorId,ConsultOrderConstant.DOING_STATUS);
        if (consultOrder != null){
            consultPayInfoMap.put("inquiryStatus", 1);
        }else {
            consultPayInfoMap.put("inquiryStatus", 0);
        }
        return consultPayInfoMap;
    }

    @Override
    public UnifiedOrderResultBO addPatientConsultPayInfo(Long patientId, Long doctorId, String ip, Integer origin, Integer price) throws Exception {
        LOGGER.info("图文咨询支付请求参数: patientId {}, doctorId {}", patientId, doctorId);
        // 判断医患关系是否删除
        this.patientService.isdDleteDoctorPatientRelation(doctorId, patientId);
        // 查询医生的设置的价格
        Integer consultCost = this.drMessageConsultChargeDao.getChargeById(doctorId, patientId);
        if (0 == consultCost) {
            // 如果价格为零,会话无需支付
            throw new BusinessException(ExceptionCodes.SESSION_STATUS_NO_PAY);
        }

        //查询当前待支付的问诊订单
        DrMessageConsultOrder consultOrder = this.drMessageConsultOrderDao.findByPatientAndDoctorAndPayStatusAndStatus(patientId, doctorId,
                PayStatus.WAIT_PAY.getValue(), ConsultOrderConstant.TO_PAY_STATUS);


        //诊费改变   当前诊费与待支付订单不一致   取消之前的待支付订单
        if (consultOrder != null  &&  !consultOrder.getPrice().equals(consultCost)){
            consultOrder.setPayStatus(PayStatus.ORDER_CLOSE.getValue());
            consultOrder.setStatus(ConsultOrderConstant.CANCEL_STATUS);
            consultOrder.setChangedAt(new Date());
            consultOrder.setCreatedBy("system");
            drMessageConsultOrderDao.update(consultOrder);
        }


        //诊费发生变化  当前诊费与前端传入的金额不一致  前端刷新页面
        if (!consultCost.equals(price)){
            //取消已创建待支付的问诊订单
            if (consultOrder != null){
                consultOrder.setPayStatus(PayStatus.ORDER_CLOSE.getValue());
                consultOrder.setStatus(ConsultOrderConstant.CANCEL_STATUS);
                consultOrder.setChangedAt(new Date());
                consultOrder.setCreatedBy("system");
                drMessageConsultOrderDao.update(consultOrder);
            }
            throw new BusinessException(ExceptionCodes.CONSULT_CHARGE_CHANGE, "诊费发生变化");
        }

        ConsultSession lastConsultSession = this.getLastConsultByPatientAndDoctor(patientId, doctorId);
        if (lastConsultSession != null && lastConsultSession.getEndTime() == null) {
            // 如果有进行中的会话，会话无需支付
            throw new BusinessException(ExceptionCodes.SESSION_STATUS_NO_PAY);
        }

//        DrMessageConsultOrder consultOrder = this.drMessageConsultOrderDao.findByPatientAndDoctorAndPayStatus(patientId, doctorId,
//                PayStatus.WAIT_PAY.getValue());

        //没有待支付的订单，或待支付订单诊费与最新诊费不一致 重新生成问诊订单
        if (consultOrder == null || (consultOrder != null  &&  !consultOrder.getPrice().equals(consultCost))) {
            LOGGER.info("支付请求图文咨询订单号,生成新的订单,参数: patientId {}, doctorId {}", patientId, doctorId);
            // 设置唯一key，值为支付状态，待支付
            String orderSn = OrderUtils.getOrderSn(OrderSnType.MESSAGE_CONSULT_ORDERSN);
            consultOrder = new DrMessageConsultOrder();
            consultOrder.setOrderSn(orderSn);
            consultOrder.setDoctorId(doctorId);
            consultOrder.setPatientId(patientId);
            // 设置支付状态，待支付
            consultOrder.setPayStatus(PayStatus.WAIT_PAY.getValue());

            //设置问诊状态
            consultOrder.setStatus(ConsultOrderConstant.TO_PAY_STATUS);
        }
        consultOrder.setPrice(consultCost);
        // 保存积分
        consultOrder.setPoint(consultCost / 10);
        // 这里是订单时间，所以需要更新创建时间
        consultOrder.setCreatedAt(new Date());
        this.drMessageConsultOrderDao.saveOrUpdate(consultOrder);
        String orderSn = consultOrder.getOrderSn();
        Patient patient = this.patientDao.get(patientId);
        return OrderUtils.pay(UnifiedOrderRequestBO.builder()
                                                   // 订单号
                                                   .orderSn(orderSn)
                                                   // 商品名称
                                                   .body(orderSn)
                                                   // 用户OPEN id
                                                   .openId(patient.getOpenId())
                                                   // 用户ip
                                                   .ip(ip)
                                                   // 订单金额
                                                   .totalFee(consultCost)
                                                   // 订单来源
                                                   .origin(origin)
                                                   //旧接口，提供给微信公众号，写死0
                                                   .originType(UnifiedOrderRequestBO.ORIGIN_TYPE_OFFICIAL_ACCOUNT)
                                                   // 业务通知地址
                                                   .notifyBusinessUrl(PATIENT_URL + "/inner/notify/pay")
                                                   // 订单类型
                                                   .orderType(OrderSnType.MESSAGE_CONSULT_ORDERSN)
                                                   .agencyId(patient.getAgencyId()).build());
    }


    @Override
    @Transactional
    public Map<String, Object> checkMessageConsultStatus(Long patientId, Long doctorId) throws BusinessException {
        // 判断关系
        this.patientService.isdDleteDoctorPatientRelation(doctorId, patientId);

        Map<String, Object> statusMap = new HashMap<>();
        Doctor doctor = this.doctorDao.get(doctorId);
        statusMap.put("doctorName", doctor.getName());
        Integer consultCost = this.drMessageConsultChargeDao.getChargeById(doctorId, patientId);
        statusMap.put("consultCost", consultCost);
        Integer charge = this.drMessageConsultChargeDao.getChargeById(doctorId, patientId);
        if (charge < 1) {
            // 0表示免费
            statusMap.put("flag", 0);
            return statusMap;
        }

        // 查询支付成功并且会话开启中的订单，有直接返回true，表示可以聊
        DrMessageConsultOrder drMessageConsultOrder = this.drMessageConsultOrderDao
                .findOrderByPatientAndDoctorAndConsultSessionStatus(patientId, doctorId, DrMessageConsultOrder.CONSULT_SESSION_STATUS_BEGIN);
        if (drMessageConsultOrder != null) {
            statusMap.put("flag", PayStatus.PAY_SUCCESS.getValue());
            return statusMap;
        }

        // 如果没有支付成功并且会话开启的订单，则查看是否有待支付的订单
        DrMessageConsultOrder drConsultOrder = this.drMessageConsultOrderDao.findByPatientAndDoctorAndPayStatus(patientId, doctorId,
                PayStatus.WAIT_PAY.getValue());
        if (drConsultOrder == null) {
            // 如果没有待支付的订单,看是否又支付中的订单
            DrMessageConsultOrder consultOrder = this.drMessageConsultOrderDao
                    .findByPatientAndDoctorAndPayStatus(patientId, doctorId, PayStatus.PAY_NOT_CONFIRMED.getValue());
            // 如果没有支付中订单，表示没有发起支付
            if (consultOrder == null) {
                statusMap.put("flag", PayStatus.WAIT_PAY.getValue());
            } else {
                // 有支付中的订单，表示正在支付
                statusMap.put("flag", PayStatus.PAY_NOT_CONFIRMED.getValue());
            }
            return statusMap;
        }

        try {
            // 调用微信接口查询支付状态
            Integer payStatus = OrderUtils.query(drConsultOrder.getOrderSn());
            if (PayStatus.WAIT_PAY.getValue() == payStatus) {
                // 主动查询微信结果，未支付
                statusMap.put("flag", PayStatus.WAIT_PAY.getValue());
            } else if (PayStatus.PAY_FAIL.getValue() == payStatus) {
                // 主动查询微信结果，支付失败，表示支付失败
                statusMap.put("flag", PayStatus.PAY_FAIL.getValue());
            } else if (PayStatus.PAY_SUCCESS.getValue() == payStatus) {
                // 主动查询微信结果，支付成功，表示支付中
                statusMap.put("flag", PayStatus.PAY_NOT_CONFIRMED.getValue());
            } else {
                // 主动查询微信结果，其他情况默认表示支付失败，DBYZ-5604 临时解决方案 by Amber
                statusMap.put("flag", PayStatus.PAY_FAIL.getValue());
            }
        } catch (Exception e) {
            LOGGER.error("校验图文咨询可否聊天接口主动查询微信支付结果失败,orderSn {}", drConsultOrder.getOrderSn(), e);
            // 异常认为是待支付顶大
            statusMap.put("flag", PayStatus.WAIT_PAY.getValue());
        }

        return statusMap;
    }

    @Override
    public void updateNotifyPay(String orderSn, Integer payStatus) {
        LOGGER.info("图文咨询支付微信回调开始。orderSn {},status {} ", orderSn, payStatus);
        DrMessageConsultOrder drMessageConsultOrder = this.drMessageConsultOrderDao.findMessageConsultOrderByOrderSn(orderSn);
        // 更改订单状态为回调状态
        drMessageConsultOrder.setPayStatus(payStatus);
        if (PayStatus.PAY_SUCCESS.getValue() == payStatus){
            drMessageConsultOrder.setStatus(ConsultOrderConstant.DOING_STATUS);
        }
        drMessageConsultOrder.setChangedAt(new Date());
        drMessageConsultOrder.setChangedBy("WX");
        this.drMessageConsultOrderDao.update(drMessageConsultOrder);
        if (PayStatus.PAY_SUCCESS.getValue() != payStatus) {
            return;
        }
        Long patientId = drMessageConsultOrder.getPatientId();
        Long doctorId = drMessageConsultOrder.getDoctorId();

        Patient patient = this.patientDao.get(patientId);
        Doctor doctor = this.doctorDao.get(drMessageConsultOrder.getDoctorId());
        Integer price = drMessageConsultOrder.getPrice();
        String patientName = StringUtils.isNotEmpty(patient.getName()) ? patient.getName() : patient.getNickName();
        // 开启会话
        LOGGER.info("调用IM接口开启会话开始，参数:patientId {}, doctorId {}", patientId, doctorId);
        String url = ConfigKeyUtil.getString(ConfigKeyUtil.PATIENT_MESSAGE_CONSULT_TO_IM);
        Map<String, String> params = new HashMap<>();
        params.put("patientId", patientId + "");
        params.put("doctorId", doctorId + "");
        params.put("payAmount", price + "");
        params.put("patientName", patientName);
        params.put("doctorName", doctor.getName());
        params.put("orderSn", drMessageConsultOrder.getOrderSn());
        String sessionId = null;
        Long consultSessionId = null;
        try {
            HttpClientUtil.HttpVO result = RpcHttpUtils.syncCallPost(url, params);
            LOGGER.info("调用IM接口开启会话结束,结果: {}", result);
            JsonNode resultJson = JacksonMapper.toNode(result.getData());
            // 返回0表示创建会话成功
            if (0 == resultJson.get("code").asInt()) {
                RedisUtil.valueOps().set(CommonConstant.PT_MESSAGE_CONSULT + patientId + "_" + doctorId, PayStatus.PAY_SUCCESS.getValue());
                JsonNode dataNode = JacksonMapper.toNode(resultJson.get("data"));
                JsonNode dataJsonObj = dataNode.get(0);
                sessionId = dataJsonObj.get("sessionId").asText();
                consultSessionId = dataJsonObj.get("consultSessionId").asLong();
            }
        } catch (Exception e) {
            LOGGER.error("转换JSON异常", e);
        }

        // 若异常，未获取sessionId、consultSessionId则尝试redis获取
        if (StringUtils.isBlank(sessionId) || consultSessionId == null) {
            sessionId = RedisUtil.hashOps().hget(CommonConstant.PAY_CONSULT_SESSION_KEY + drMessageConsultOrder.getOrderSn(), "sessionId");
            String consultIdStr = RedisUtil.hashOps().hget(CommonConstant.PAY_CONSULT_SESSION_KEY + drMessageConsultOrder.getOrderSn(),
                    "consultSessionId");
            consultSessionId = StringUtils.isNumeric(consultIdStr) ? Long.valueOf(consultIdStr) : null;
            LOGGER.warn("调用IM接口开启会话 IM接口异常，尝试Redis获取 ；sessionId={}，consultSessionId={}", sessionId, consultSessionId);
        }

        LOGGER.info("调用IM接口开启会话 INFO ; sessionId:{},consultSessionId:{},orderSn:{}", sessionId, consultSessionId, drMessageConsultOrder.getOrderSn());
        drMessageConsultOrder.setSessionId(sessionId);
        drMessageConsultOrder.setConsultSessionId(consultSessionId);
        drMessageConsultOrder.setConsultSessionStatus(DrMessageConsultOrder.CONSULT_SESSION_STATUS_BEGIN);

        // 保存会话id，会话状态
        this.drMessageConsultOrderDao.update(drMessageConsultOrder);

        RedisUtil.keyOps().expire(CommonConstant.PAY_CONSULT_SESSION_KEY + drMessageConsultOrder.getOrderSn(), 60 * 60 * 24);

        // 发送短信
        String dateStr = DateUtil.formatDate(new Date(), "MM-dd HH:mm");
        String content = String.format(StringConstant.SMS_MESSAGE_CONSULT_POINT_NOTICE, patientName, dateStr, price / 100);
        Template tmpl = Template.SMS_MESSAGE_CONSULT_POINT_NOTICE_TEMPLATE;
        SMSUtil.asyncSendSMS(doctor.getPhone(), tmpl, patientName, dateStr, price / 100);

        // 发送push
        try {
            AppPushUtil.sendDrPush(ConfigKeyUtil.getString("push.message.server"), doctorId, content, AppJumpProtocol.DR_HOME);
        } catch (Exception e) {
            LOGGER.error("调用IM接口开启会话 推送PUSH ERROR ", e);
        }
        LOGGER.info("图文咨询支付微信回调结束。orderSn {},payStatus {} ", orderSn, payStatus);
    }

    @Override
    public void updateConsultInvalid(Long patientId, Long doctorId, String sessionId) throws Exception {
        // 2018/3/19 王泽浩 这里要先判断是不是图文付费业务，如果没有，那么就去查询是不是咨询活动业务 然后发起退款
        DrMessageConsultOrder drMessageConsultOrder = this.drMessageConsultOrderDao.getBySessionId(patientId, doctorId, sessionId);
        //ConsultActivityOrder consultActivityOrder = this.consultActivityOrderDao.findBySessionId(sessionId);
        String orderSn;
        int price;
        if (drMessageConsultOrder != null) {
            orderSn = drMessageConsultOrder.getOrderSn();
            price = drMessageConsultOrder.getPrice();
            this.refund(PATIENT_URL, orderSn, price);
        }
        /*else if (consultActivityOrder != null) {
            orderSn = consultActivityOrder.getOrderSn();
            price = consultActivityOrder.getPrice();
            this.refund(PATIENT_URL, orderSn, price);
        }
        else {
            // 判断找医生，线上诊室订单
            ConsultRoomOrderBO consultRoomOrderBO = this.remoter.getConsultRoomOrderBySessionId(sessionId);
            if (consultRoomOrderBO != null) {
                orderSn = consultRoomOrderBO.getOrderSn();
                price = consultRoomOrderBO.getPrice();
                this.refund(CONSULT_URL, orderSn, price);
            } else {
                LOGGER.info("免费会话，不需要更新状态 patientId:{} doctorId:{} sessionId:{}", patientId, doctorId, sessionId);
                return;
            }
        }*/
    }

    // 调用退款接口，不需要等待返回，会有重试机制去判断
    private void refund(String url, String orderSn, int price) throws Exception {
        LOGGER.info("调用退款接口 orderSn:{}", orderSn);
        OrderUtils.refund(RefundRequestBO.builder()
                                         // 订单号
                                         .orderSn(orderSn)
                                         // 订单金额
                                         .totalFee(price)
                                         // 退款金额
                                         .refundFee(price)
                                         // 业务回调地址
                                         .notifyBusinessUrl(url + "/inner/notify/refund").build());
    }

    @Override
    public void updateNoticePatient(boolean success, String orderSn) {
        LOGGER.info("退款业务，是否成功：{} 订单号：{}", success, orderSn);
        DrMessageConsultOrder messageConsultOrder = this.drMessageConsultOrderDao.findMessageConsultOrderByOrderSn(orderSn);
        if (messageConsultOrder == null || messageConsultOrder.getPayStatus() != PayStatus.PAY_SUCCESS.getValue()) {
            LOGGER.error("没有查询到图文收费订单或者订单状态不是支付成功状态，不处理退款业务。订单号:{}", orderSn);
            return;
        }
        // 退款
        messageConsultOrder.setPayStatus(PayStatus.REFUND.getValue());
        this.drMessageConsultOrderDao.update(messageConsultOrder);
        Long doctorId = messageConsultOrder.getDoctorId();
        Doctor doctor = this.doctorDao.get(doctorId);
        Long patientId = messageConsultOrder.getPatientId();
        Patient patient = this.patientDao.get(patientId);
        // 给患者退费
        this.sendPatientBill(patient.getAgencyId(), SendPatientBillBO.newBuilder()
                                              .success(success)
                                              .sessionId(messageConsultOrder.getSessionId())
                                              .doctorId(doctorId)
                                              .doctorName(doctor.getName())
                                              .patientId(patientId)
                                              .patientOpenId(patient.getOpenId())
                                              .price(messageConsultOrder.getPrice())
                                              .orderDate(messageConsultOrder.getCreatedAt())
                                              .build());
    }

    /**
     * 退费给患者推送通知
     *
     * @param sendPatientBillBO 通知信息
     */
    @Override
    public void sendPatientBill(Integer agencyId, SendPatientBillBO sendPatientBillBO) {
        LOGGER.debug("退费给患者推送通知 {}", sendPatientBillBO);
        // 订单时间
        String orderDate = DateUtil.formatDate(sendPatientBillBO.getOrderDate(), "MM-dd HH:mm");
        // 订单金额
        Integer price = sendPatientBillBO.getPrice();
        String content = sendPatientBillBO.getSuccess()
                ? String.format(ConfigKeyUtil.getString("retry.refund.order.success"), orderDate, price / 100) + "\n----------\n" +
                webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(agencyId,
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.DOCTOR_DETAIL.encodeWxParamStr(sendPatientBillBO.getDoctorId().toString()),
                        "再次咨询" + sendPatientBillBO.getDoctorName() + "医生")
                : String.format(ConfigKeyUtil.getString("retry.refund.order.fail"), orderDate, price / 100);
        // 会话结束，生成账单，触发患者端提示
        customMsgApiService.sendSystemMsg(agencyId, sendPatientBillBO.getPatientOpenId(), content);

        /*
        Map<String, String> params = new HashMap<>();
        params.put("type", "bill");
        params.put("consultId", sendPatientBillBO.getSessionId());
        params.put("openId", sendPatientBillBO.getPatientOpenId());
        params.put("doctorName", sendPatientBillBO.getDoctorName());
        params.put("doctorId", sendPatientBillBO.getDoctorId() + "");
        params.put("patientId", sendPatientBillBO.getPatientId() + "");
        params.put("content", content);
        // 这个字段只是在图文退费的时候使用
        params.put("msgtype", 1 + "");
        try {
            String body = JacksonMapper.toJson(params);
            HttpClientUtil.HttpVO resultVO = HttpClientUtil.doPost(ConfigKeyUtil.getString("weixin.patient.bill"), body);
            if (resultVO.getStatus() == HttpStatus.SC_OK) {
                LOGGER.debug("退款通知患者端成功。 params {},resultData {}", body, resultVO);
            }
        } catch (Exception e) {
            LOGGER.error("退款发送通知失败msg:{}", e.getMessage());
        }*/
    }

}
