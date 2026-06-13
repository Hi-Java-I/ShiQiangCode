package com.naiterui.ehp.bs.patient.controller;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.im.ApplyInterviewPramsBO;
import com.naiterui.ehp.bp.bo.payment.UnifiedOrderRequestBO;
import com.naiterui.ehp.bp.bo.payment.UnifiedOrderResultBO;
import com.naiterui.ehp.bp.constants.OrderSnType;
import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.support.utils.JwtHelper;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.net.IPUtil;
import com.naiterui.ehp.bs.patient.dao.IDrMessageConsultChargeDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.ImFeginClient;
import com.naiterui.ehp.bs.patient.service.*;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.OrderUtils;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.validation.ConsultSessionValidation;
import com.naiterui.ehp.bs.patient.validation.PatientValidation;
import com.naiterui.ehp.bs.patient.vo.consult.ConsultBillVO;
import com.naiterui.ehp.bs.patient.vo.consult.ConsultVO;
import com.naiterui.ehp.bs.patient.vo.consult.MedicationRecomVO;
import com.naiterui.ehp.bs.patient.vo.patient.AppraiseVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 问诊业务控制器
 *
 * @author Amber
 * @since 1.0.0
 */
@RestController
@RequestMapping("patient")
@Api(value = "问诊业务", description = "问诊业务")
@Validated
public class PatientConsultController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientConsultController.class);

    private static final String PATIENT_URL = ConfigKeyUtil.getString("patient.url");

    /**
     * 会话是否有效key
     */
    private final String redisRepeatRequest = "patient_consult_status_";

    private final IPatientService patientService;

    private final IConsultSessionService consultSessionService;

    private final IMedicationRecomService medicationRecomService;

    private final IPatientDoctorService patientDoctorService;

    @Autowired
    private ImFeginClient imFeginClient;
    @Autowired
    private IDrMessageConsultChargeDao messageConsultChargeDao;

    @Autowired
    private IMessageConsultOrderService messageConsultOrderService;

    /**
     * im 回调key
     */
    private final String key = "aA6FWbrwHMkFCjNv";

    public PatientConsultController(IPatientService patientService, IConsultSessionService consultSessionService, IMedicationRecomService medicationRecomService, IPatientDoctorService patientDoctorService) {
        this.patientService = patientService;
        this.consultSessionService = consultSessionService;
        this.medicationRecomService = medicationRecomService;
        this.patientDoctorService = patientDoctorService;
    }

    /**
     * 患者端，立即咨询、切换目标咨询医生
     *
     * @param patientId
     * @param doctorId
     *
     * @return
     */
    @PostMapping("consult/chat")
    public ResponseVO<Void> startChat(@NotNull(message = "患者ID不可为空") Long patientId, @NotNull(message = "医生ID不可为空") Long doctorId) {
        patientDoctorService.startChat(patientId, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 患者端同意问诊协议
     *
     * @param patientId
     *
     * @return
     */
    @PostMapping("consult/disclaimer")
    @ApiOperation(value = "患者端同意问诊协议", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "recordId", value = "记录id", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "记录类型, 1:病历,2:病情描述", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "agree", value = "是否同意协议", required = true, dataType = "boolean", paramType = "query"),
    })
    public ResponseVO<Void> agreeDisclaimer(@NotNull(message = "患者ID不可为空") Long patientId,
                                            @NotNull(message = "医生ID不可为空") Long doctorId,
                                            @NotNull(message = "记录ID不可为空") String recordId,
                                            @NotNull(message = "患者病历类型不可为空") Integer type,
                                            Boolean agree) throws BusinessException {
        patientDoctorService.agreeDisclaimer(patientId, doctorId, type, recordId, agree);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 分页获取咨询记录列表
     * PatientConsultController.getMyConsultSessions()
     *
     * @param patientId
     * @param pageParam
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年1月15日
     * @since 1.0.0
     */
    @RequestMapping("/consult/list")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getMyConsultSessions(Long patientId, PageParamVO pageParam) throws BusinessException {
        LOGGER.info("get consult list start patientId {}, PageParamVO {}", patientId, pageParam);
        // 参数校验
        if (patientId == null) {
            LOGGER.error("get consult list params error. patientId is null, pageParam {}", pageParam);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        PageVO<ConsultVO> consults = this.consultSessionService.getMyConsultSessions(patientId, pageParam.getPage(), pageParam.getNum());
        return PublicService.returnValue(consults);
    }

    /**
     * 会话内推荐用药历史记录(患者端APP侧边栏-咨询记录-医生推荐用药 列表)
     * PatientConsultController.getRecomDrugList()
     *
     * @param patientId
     * @param doctorId
     * @param consultId
     * @param pageParam
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年2月26日
     * @since 1.0.0
     */
    @RequestMapping("recom/list")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getRecomDrugList(Long patientId, Long doctorId, Long consultId, PageParamVO pageParam) throws BusinessException {

        LOGGER.info("get recom drug list start patientId {},doctorId {}, consultId {}, pageParam {}", patientId, doctorId, consultId, pageParam);

        // 参数校验,consultId非必传，为空时查询全部推药记录
        if (patientId == null) {
            LOGGER.error("get recom drug list params error patientId null,consultId {}, pageParam {}", consultId, pageParam);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        PageVO<MedicationRecomVO> recoms = this.medicationRecomService.getRecomDrugList(patientId, doctorId, consultId, pageParam);
        return PublicService.returnValue(recoms);
    }

    /**
     * 获取问诊记录评价信息
     * PatientConsultController.getAppraiseInfo()
     *
     * @param patientId
     * @param consultId
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年2月27日
     * @since 1.0.0
     */

    @RequestMapping("consult/appraise/info")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getAppraiseInfo(Long patientId, Long consultId) throws BusinessException {
        LOGGER.info("get appraise info success patientId {}, consultId {}", patientId, consultId);
        // 参数校验
        if (patientId == null || consultId == null) {
            LOGGER.error("get appraise info params error patientId {}, consultId {}", patientId, consultId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 患者用户信息校验
        Patient patient = this.patientService.getPatient(patientId);

        // 用户信息校验
        PatientValidation.accountStatusValidate(patient, "get appraise info patientId:{}, consultId:{}", patientId, consultId);

        // 问诊信息校验
        ConsultSession session = this.consultSessionService.getConsultSessionById(consultId);

        // 问诊存在、已结束且属于该患者
        ConsultSessionValidation.validateForAppraise(session, patientId, "get appraise info patientId:{}, consultId:{}", patientId, consultId);

        ConsultBillVO consultBillVO = new ConsultBillVO();
        consultBillVO.setConsultId(consultId);
        consultBillVO.setStarsDesc(PatientConstant.STARS_DESC);
        consultBillVO.setHaveAppraise(session.getCommnetStatus() == ConsultSession.HAVE_COMMENT);
        return PublicService.returnValue(consultBillVO);

    }

    /**
     * 评价问诊
     * PatientConsultController.addAppraise()
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年2月27日
     * @since 1.0.0
     */
    @RequestMapping(value = "consult/appraise", method = RequestMethod.POST)
    @ApiOperation(value = "评价问诊", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String addAppraise(AppraiseVO appraiseVO, @RequestHeader(name = "_o") Integer origin) throws Exception {

        LOGGER.info("评价问诊接口 请求参数 appraiseVO:{} _o:{}", appraiseVO, origin);

        // 参数校验
        appraiseVO.validator();

        Long patientId = appraiseVO.getPatientId();
        Long consultId = appraiseVO.getConsultId();
        String sessionId = appraiseVO.getSessionId();

        // 患者用户信息校验
        Patient patient = this.patientService.getPatient(patientId);
        // 账户校验
        PatientValidation.accountStatusValidate(patient, "appraise consult patientId:{} ;consultId:{} ", patientId, consultId);

        ConsultSession session = this.consultSessionService.getConsultSession(consultId, sessionId);
        // 问诊信息校验
        ConsultSessionValidation.validateForAppraise(session, patientId, "appraise consult patientId:{} ;consultId:{}", patientId, consultId);

        // 处理评价,打赏信息(返回订单号)
        Map<String, Object> objectMap = this.patientDoctorService.saveCommentAndPraise(session, appraiseVO.getStarLevel(),
                appraiseVO.getCommentContent(), appraiseVO.getRewardType(),
                appraiseVO.getExtId(), origin);

        // 判断平台，如果是微信 如果是患者APP
        if (HeaderConstant.HEADER_ORIGIN_PATIENT_WX == origin) {
            // 生成预支付
            Object price = objectMap.get("price");
            if (price == null) {
                throw new PatientBusinessException(ExceptionCodes.BILL_NO_CHARGE);
            }

            Object orderNo = objectMap.get("orderNo");
            return PublicService.returnValue(OrderUtils.pay(UnifiedOrderRequestBO.builder()
                                                                                 // 订单号
                                                                                 .orderSn(orderNo.toString())
                                                                                 // 订单名称
                                                                                 .body(orderNo.toString())
                                                                                 // 用户标识
                                                                                 .openId(patient.getOpenId())
                                                                                 // 创建ip
                                                                                 .ip(appraiseVO.getIp())
                                                                                 // 订单金额
                                                                                 .totalFee(Integer.parseInt(price.toString()))
                                                                                 // 订单来源
                                                                                 .origin(origin)
                                                                                 //旧接口，提供给微信公众号，写死0
                                                                                 .originType(UnifiedOrderRequestBO.ORIGIN_TYPE_OFFICIAL_ACCOUNT)
                                                                                 // 业务回调地址
                                                                                 .notifyBusinessUrl(PATIENT_URL + "/inner/notify/pay")
                                                                                 // 订单类型
                                                                                 .orderType(OrderSnType.APPRAISE_ORDERSN).build()));
        }
        return PublicService.returnValue(objectMap);

    }

    /**
     * 获取患者当前问诊状态
     * PatientConsultController.getPatientConsultStatus()
     *
     * @param patientId
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年1月16日
     * @since 1.0.0
     */
    @RequestMapping("consult/status")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getPatientConsultStatus(Long patientId) throws BusinessException {

        LOGGER.info("get consult status params patientId {}", patientId);

        // 参数校验
        if (patientId == null) {
            LOGGER.error("get consult status params patientId is null");
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        Map<String, Object> consultInfo = this.consultSessionService.getPatientConsultStatus(patientId);
        return PublicService.returnValue(consultInfo);

    }

    /**
     * 图文咨询收费信息页
     * PatientConsultController.getPatientConsultFee()
     *
     * @param patientId
     * @param doctorId
     *
     * @return
     *
     * @Author xuchong
     * @Date 2017年3月31日
     * @since 1.0.0
     */
    @RequestMapping("consult/fee")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getPatientConsultFee(Long patientId, Long doctorId) throws BusinessException {

        LOGGER.info("get consult payInfo params patientId {}, doctorId {}", patientId, doctorId);

        // 参数校验
        if (patientId == null || doctorId == null) {
            LOGGER.error("get consult payInfo params patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        Map<String, Object> consultInfo = this.consultSessionService.getPatientConsultFee(patientId, doctorId);
        return PublicService.returnValue(consultInfo);

    }

    /**
     * 图文咨询支付接口
     * PatientConsultController.addPatientConsultPayInfo()
     *
     * @param patientId 患者ID
     * @param doctorId  医生ID
     *
     * @return
     *
     * @Author xuchong
     * @Date 2017年4月1日
     * @since 1.0.0
     */
    @RequestMapping("consult/payinfo")
    @ApiOperation(value = "图文咨询支付接口", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "eduId", value = "宣教ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "price", value = "支付金额", required = true, dataType = "String", paramType = "query") })
    public ResponseVO<UnifiedOrderResultBO> addPatientConsultPayInfo(Long patientId, Long doctorId, Integer price, HttpServletRequest request,
                                                                     @RequestHeader("_o") Integer origin) throws Exception {
        String ip = IPUtil.getIp(request);
        LOGGER.info("图文咨询支付接口 请求参数 patientId {}, doctorId {} ip:{}  price:{}", patientId, doctorId, ip, price);
        // 参数校验
        if (patientId == null || doctorId == null || StringUtils.isEmpty(ip)) {
            LOGGER.error("图文咨询支付接口 参数异常 patientId {}, doctorId {} ip:{} price:{}", patientId, doctorId, ip, price);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        //问诊校验
        imFeginClient.check(doctorId, patientId);

        UnifiedOrderResultBO result = this.consultSessionService.addPatientConsultPayInfo(patientId, doctorId, ip, origin, price);
        return PublicService.returnResponseVO(result);
    }



    /**
     * 校验图文咨询可否聊天接口
     * PatientConsultController.checkMessageConsultStatus()
     *
     * @return
     *
     * @Author xuchong
     * @Date 2017年4月1日
     * @since 1.0.0
     */
    @RequestMapping("consult/status/check")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String checkMessageConsultStatus(Long patientId, Long doctorId) throws BusinessException {
        LOGGER.info("校验图文咨询可否聊天接口 请求参数 patientId {}, doctorId {}", patientId, doctorId);

        // 参数校验
        if (patientId == null || doctorId == null) {
            LOGGER.error("校验图文咨询可否聊天接口 参数异常 patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        return PublicService.returnValue(this.consultSessionService.checkMessageConsultStatus(patientId, doctorId));

    }

    /**
     * <pre>
     *     无效会话
     * </pre>
     *
     * @param patientId 患者ID
     * @param doctorId  医生
     * @param sessionId 会话id
     *
     * @return
     */
    @RequestMapping(value = "consult/invalid", method = RequestMethod.POST)
    public String consultInvalid(Long patientId, Long doctorId, String sessionId, String sign) throws Exception {
        LOGGER.info("会话无效请求参数：patientId = [{}], doctorId = [{}], sessionId = [{}], sign = [{}]", patientId, doctorId, sessionId, sign);
        if (patientId == null || doctorId == null || StringUtils.isEmpty(sessionId) || StringUtils.isEmpty(sign)) {
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        String signPara = "doctorId=" + doctorId + "&patientId=" + patientId + "&sessionId=" + sessionId + "&key=" + this.key;
        if (sign.equalsIgnoreCase(MD5.md5(signPara)) && !this.repeatRequest(sessionId)) {
            this.consultSessionService.updateConsultInvalid(patientId, doctorId, sessionId);
        } else {
            LOGGER.error("会话无效签名错误或重复请求：patientId = [{}], doctorId = [{}], sessionId = [{}], sign = [{}]", patientId, doctorId, sessionId, sign);
        }
        return "success";
    }

    /**
     * <pre>
     *     会话有效，增加积分
     * </pre>
     *
     * @param patientId 患者ID
     * @param doctorId  医生ID
     * @param sessionId 会话id
     *
     * @return
     */
    @RequestMapping(value = "consult/vailability", method = RequestMethod.POST)
    public String consultValid(Long patientId, Long doctorId, String sessionId, String sign, Integer consultSourceType)
            throws PatientBusinessException {
        /*LOGGER.info("会话有效请求参数：patientId = [{}], doctorId = [{}], sessionId = [{}], sign = [{}],consultSourceType=[{}]", patientId, doctorId,
                    sessionId, sign, consultSourceType);
        if (patientId == null || doctorId == null || StringUtils.isAnyBlank(sessionId, sign) || consultSourceType == null) {
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        String signPara = "consultSourceType=" + consultSourceType + "&doctorId=" + doctorId + "&patientId=" + patientId + "&sessionId=" + sessionId
                + "&key=" + this.key;
        String paramSign = MD5.md5(signPara);
        if (sign.equalsIgnoreCase(paramSign) && !this.repeatRequest(sessionId)) {
            try {
                this.consultSessionService.updateConsultValid(patientId, doctorId, sessionId, consultSourceType);
            } catch (Exception e) {
                LOGGER.error("增加积分失败或发送账户动态失败 patientId = [{}], doctorId = [{}], sessionId = [{}]", patientId,
                        doctorId, sessionId, e);
            }
        } else {
            LOGGER.error("会话有效签名错误或重复请求：patientId = [{}], doctorId = [{}], sessionId = [{}], sign = [{}],pramsSign=[{}]", patientId, doctorId,
                         sessionId, sign, paramSign);
        }*/
        return "success";
    }

    /**
     * 是否重复请求，如果重复请求返回true 如果不是重复请求，返回false
     *
     * @param sessionId 会话ID
     *
     * @return
     */
    private boolean repeatRequest(String sessionId) {

        String key = this.redisRepeatRequest + sessionId;

        Long incr = RedisUtil.keyOps().incr(key);

        if (incr > 1L) {
            LOGGER.info("重复请求，sessionId:{}", sessionId);
            return true;
        }

        // 过期时间设置十秒
        RedisUtil.keyOps().expire(key, 10);

        return false;

    }

    @PostMapping("consult/applyInquiry")
    @ResponseBody
    @ApiOperation(value = "患者端发起问诊", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO applyInquiry(@RequestBody ApplyInterviewPramsBO applyInterviewPramsBO, @RequestHeader String token) throws Exception {
        //参数校验
        if ( applyInterviewPramsBO.getDoctorId() == null || applyInterviewPramsBO.getDoctorName() == null){
            return PublicService.returnResponseVO(ExceptionCodes.DOCTOR_INFO_IS_NULL);
        }
        Long patientId = JwtHelper.verifyToken(token).getUserId();

        //诊费是否为 0 校验
        Integer consultCost = messageConsultChargeDao.getChargeById(applyInterviewPramsBO.getDoctorId(), patientId);
        if (consultCost != 0){
            throw new BusinessException(ExceptionCodes.CONSULT_CHARGE_CHANGE, "医生已更改诊费");
        }

        //处理待支付问诊订单
        messageConsultOrderService.handleToPayConsultOrder(patientId, applyInterviewPramsBO.getDoctorId());

        applyInterviewPramsBO.setPatientId(patientId);
        applyInterviewPramsBO.setApplyType(ApplyInterviewPramsBO.PATIENT_TYPE);
        imFeginClient.applyInquiry(applyInterviewPramsBO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

}
