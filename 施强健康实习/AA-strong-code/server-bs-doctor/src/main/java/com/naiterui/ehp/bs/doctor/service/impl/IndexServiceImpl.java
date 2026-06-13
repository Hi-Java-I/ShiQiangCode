package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.doctor.common.model.doctor.request.DocDoctorUpdateRequest;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.cooperation.hospital.enums.CooperativeStatusEnum;
import com.drstrong.health.cooperation.hospital.enums.CooperativeTypeEnum;
import com.drstrong.health.cooperation.hospital.model.bo.CooperationHospitalInfoBO;
import com.drstrong.health.finance.model.enums.TaxStatusEnum;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.message.model.request.GenerateMiniQrCodeRequest;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.enums.ThirdPartyRegisterExamineEnum;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.BuildThirdPartyUrlRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.BuildThirdPartyUrlResponse;
import com.drstrong.health.user.api.UcUserAgreementResultFacade;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.ActivityProjectStatusEnum;
import com.drstrong.health.user.enums.ActivityProjectTypeEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.AgreementVO;
import com.drstrong.health.user.vo.ThirdPartyUserStatusVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.DrBaseBusinessDataBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.constants.PaQrCodeEnum;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.domain.education.EduAnalysis;
import com.naiterui.ehp.bp.domain.education.EduInfo;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.AppJumpProtocol;
import com.naiterui.ehp.bp.utils.biz.TitleUtil;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.qr.WeiXinEncrypUtil;
import com.naiterui.ehp.bs.doctor.config.JoinTeamConfig;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.constants.WeChatConstants;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.dao.mongo.BannerReadDao;
import com.naiterui.ehp.bs.doctor.dao.mongo.NoticeReaderDao;
import com.naiterui.ehp.bs.doctor.domain.DoctorLabel;
import com.naiterui.ehp.bs.doctor.domain.DrNoticeInfo;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.enums.DrTitleEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalConfigFacade;
import com.naiterui.ehp.bs.doctor.fegin.CureFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.EmrFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.PatientFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.prodocl.BannerRead;
import com.naiterui.ehp.bs.doctor.prodocl.NoticeReader;
import com.naiterui.ehp.bs.doctor.remote.IRemoter;
import com.naiterui.ehp.bs.doctor.remote.pro.*;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.service.config.DoctorConfigService;
import com.naiterui.ehp.bs.doctor.service.user.IDoctorRecordService;
import com.naiterui.ehp.bs.doctor.utils.*;
import com.naiterui.ehp.bs.doctor.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class IndexServiceImpl implements IIndexService {
    /**
     * cms端服务地址
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(IndexServiceImpl.class);

    /**
     * 合作医院参数信息
     */
    private static final String COOPERATION_HOSPITAL_PARAM = "?hospitalId=%s&departmentId=%s&source=%s&doctorId=%s&remarks=%s&fromWechat=%s";

    @Autowired
    private IDoctorService doctorService;
    @Resource
    DoctorConfigService doctorConfigService;
    @Autowired
    private IDepartmentDao departmentDao;
    @Autowired
    private IHospitalDao hospitalDao;
    @Autowired
    private IBannerInfoDao bannerInfoDao;
    @Autowired
    private IMessagePushHistoryDao messagePushHistoryDao;
    @Autowired
    private INoticeInfoDao noticeInfoDao;
    @Autowired
    private INoticeTopicDao noticTopicDao;
    @Autowired
    private NoticeReaderDao noticeReaderDao;
    @Autowired
    private IDrConsultCommentDao drConsultCommentDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private BannerReadDao bannerReadDao;
    @Autowired
    private IDoctorCertificateVoucherService doctorCertificateVoucherService;
    @Autowired
    private IEduDao eduDao;
    @Autowired
    private IBannerLabelDao bannerLabelDao;
    @Autowired
    private IDrNoticeInfoDao drNoticeInfoDao;
    @Autowired
    private ISurveySendDao surveySendDao;
    @Autowired
    private IInvterLogService invterLogService;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private IIndexService indexService;
    @Autowired
    private RecomFeginClient recomFeginClient;
    @Autowired
    private IChineseDoctorService chineseDoctorService;
    @Autowired
    private IDoctorRecordService doctorRecordService;
    @Autowired
    private PatientFeignClient patientFeignClient;
    @Resource
    CooperationHospitalRemoteService cooperationHospitalRemoteService;
    @Resource
    CooperationHospitalConfigFacade cooperationHospitalConfigFacade;

    @Value("${url.upgrade}")
    private String urlUpgrade;

    @Value("${cooperation-hospital.url}")
    private String cooperationHospitalUrl;

    @Value("${qr.code.expire.time:30}")
    private int qrCodeExpireTime;

    @Autowired
    private EmrFeignClient emrFeignClient;

    @Autowired
    private UcUserAgreementResultFacade ucUserAgreementResultFacade;

    @Resource
    private CureRemoteFeignPlus cureRemoteFeignPlus;

    @Resource
    private MessageRemoteApiPlus messageRemoteApiPlus;

    @Resource
    private com.drstrong.health.redis.utils.RedisUtils redisUtils;

    @Resource
    private DoctorCenterRemoteApiPlus doctorCenterRemoteApiPlus;

    @Resource
    private DrBusinessSwitchService businessSwitchService;
    @Resource
    private AppNoticeBoardService appNoticeBoardService;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Value("${mini.program.address:https://filetest4.drstrong.cn/login?doctorId=%s&source=21&fromWechat=1}")
    private String miniProgramAddress;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private FinanceRemoteApiPlus financeRemoteApiPlus;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Resource
    private IBankCardService bankCardService;

    @Value("${digital-marketing.project.url}")
    private String digitalMarketingProjectUrl;

    @Value("${digital-marketing.index.button.display:true}")
    private Boolean digitalMarketingIndexButtonDisplay;

    @Value("${digital-marketing.index.button.not-display.list}")
    private String digitalMarketingIndexButtonNotDisplayList;

    @Resource
    JoinTeamConfig joinTeamConfig;

    @Override
    public String getSpreadCodeUrlByDoctorId(Long doctorId, Integer role) {
        // 1.获取医生信息
        Doctor doctor = this.getSpreadDoctorInfo(doctorId);
        String spreadPtUrl = null;
        // 3.判断是否为合作医院\科室,并且合作状态已经开始,主页已经配置
        CooperationHospitalInfoBO infoBO = cooperationHospitalRemoteService.getCooperationHospital(doctor.getHospitalId(), doctor.getDepartmentId());
        boolean isCooperationHospital = Objects.nonNull(infoBO) && infoBO.getCooperativeFlag() && Objects.equals(infoBO.getCooperativeStatus(), CooperativeStatusEnum.OPEN.getCode());
        if (isCooperationHospital) {
            // 如果是 合作医院/科室 ,则设置要跳转的小程序链接
            String urlParam = String.format(COOPERATION_HOSPITAL_PARAM, doctor.getHospitalId(), doctor.getDepartmentId(), 5, doctor.getUcUserId(), "合作医院", 1);
            spreadPtUrl = cooperationHospitalUrl + urlParam;
        } else {
            //添加来源
            if (AccountTypeEnum.isAssistant(role)) {
                spreadPtUrl = this.getSpreadPatientUrlSaaS(doctorId, UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE.getValue());
            } else if (AccountTypeEnum.isDoctorHelper(role)) {
                spreadPtUrl = this.getSpreadPatientUrlSaaS(doctorId, UcUserSourceEnum.WECHAT_DOCTOR_HELPER_CODE.getValue());
            }
            if (spreadPtUrl == null) {
                LOGGER.error("获取医生推广患者的二维码为空,doctorId=" + doctorId);
                spreadPtUrl = this.getSpreadPatientUrlSaaS(doctorId, UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE.getValue());
            }
        }
        return spreadPtUrl;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,readOnly = false)
    public SpreadVo findSpreadByDoctorId(Long doctorId, Integer refreshFlag) throws BusinessException {
        // 1.获取医生信息
        Doctor doctor = this.getSpreadDoctorInfo(doctorId);
        // 2.获取分享基本信息
        SpreadBaseVo base = this.getSpreadInfo(doctor);
        SpreadVo vo = new SpreadVo();
        vo.copyBasePro(base);

        SpreadPatientVo spreadPatient = new SpreadPatientVo();
        String spreadPtUrl = null;
        // 3.判断是否为合作医院\科室,并且合作状态已经开始,主页已经配置
        CooperationHospitalInfoBO infoBO = cooperationHospitalRemoteService.getCooperationHospital(doctor.getHospitalId(), doctor.getDepartmentId());
        boolean isCooperationHospital = Objects.nonNull(infoBO) && infoBO.getCooperativeFlag() && Objects.equals(infoBO.getCooperativeStatus(), CooperativeStatusEnum.OPEN.getCode());
        if (isCooperationHospital) {
            // 如果是 合作医院/科室 ,则设置要跳转的小程序链接
            String urlParam = String.format(COOPERATION_HOSPITAL_PARAM, doctor.getHospitalId(), doctor.getDepartmentId(), 5, doctor.getUcUserId(), "合作医院", 1);
            spreadPtUrl = cooperationHospitalUrl + urlParam;
            vo.setCooperativeHospitalMark(true);
            // 如果是合作科室,获取科室的名称
            if (Objects.equals(CooperativeTypeEnum.DEPARTMENT_TYPE.getCode(), infoBO.getCooperativeType()) && Objects.nonNull(infoBO.getDepartmentId())) {
                String departmentName = Optional.ofNullable(departmentDao.get(infoBO.getDepartmentId().intValue())).map(Department::getName).orElse("");
                vo.setHospital(vo.getHospital() + departmentName);
            }
        } else {
            Pair<String, Long> pair = this.getSpreadPatientUrlSaaSV2(doctorId, UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue(), refreshFlag);
            if (pair == null || StrUtil.isEmpty(pair.getLeft())) {
                LOGGER.error("获取医生推广患者的二维码为空,doctorId=" + doctorId);
                pair = this.getSpreadPatientUrlSaaSV2(doctorId, UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue(), refreshFlag);
            }
            spreadPtUrl = Optional.ofNullable(pair).map(Pair::getLeft).orElse(StrUtil.EMPTY);
            spreadPatient.setInvalidTime(Optional.ofNullable(pair).map(Pair::getRight).orElse(0L));
            vo.setCooperativeHospitalMark(false);
        }
        spreadPatient.setMiniQrUrl(generateMiniQrCode(doctor));
        // 公众号二维码改成小程序二维码，此处放地址由前端根据地址适配跳转
        spreadPatient.setQrUrl(String.format(miniProgramAddress, doctor.getUcUserId()));
        vo.setSpreadPatient(spreadPatient);

        SpreadDoctorVo spreadDoctor = new SpreadDoctorVo();
        // 推广医生
        String spreadDrUrl = this.getSpreadDoctorUrl(doctorId);
        if (spreadDrUrl == null) {
            LOGGER.error("获取医生推广医生的二维码为空,doctorId=" + doctorId);
            spreadDrUrl = this.getSpreadDoctorUrl(doctorId);
        }
        Map<Long, List<DoctorCooperationInfoResponse>> cooperationInfoMap = cooperationHospitalConfigFacade.getCooperationInfoByDoctorIds(new DoctorCooperationInfoRequest(Collections.singletonList(doctorId), new ArrayList<>()));
        vo.setCooperationInfoResponses(cooperationInfoMap.get(doctorId));

        spreadDoctor.setSpreadCode(doctor.getRecommCode());
        spreadDoctor.setQrUrl(spreadDrUrl);
        vo.setSpreadDoctor(spreadDoctor);
        vo.setSpreadDrUrl(AppSpreadDataUtil.getSpreadDrUrl(doctorId));
        vo.setSpreadPtUrl(AppSpreadDataUtil.getSpreadPtUrl(doctorId));

        return vo;
    }

    private String generateMiniQrCode(Doctor doctor) {
        if (StrUtil.isNotEmpty(doctor.getQrCode())) {
            return doctor.getQrCode();
        }

        GenerateMiniQrCodeRequest generateMiniQrCodeRequest = new GenerateMiniQrCodeRequest();
        generateMiniQrCodeRequest.setDoctorId(doctor.getId());
        generateMiniQrCodeRequest.setPage(WeChatConstants.MINI_QR_PAGE);
        generateMiniQrCodeRequest.setScene(String.format(WeChatConstants.MINI_QR_SCENE, doctor.getUcUserId(), YesNoEnum.YES.getValue()));
        LOGGER.info("请求生成小程序二维码 generateMiniQrCodeRequest:{}", generateMiniQrCodeRequest);
        try {
            String miniQrUrl = messageRemoteApiPlus.generateMiniQrCode(generateMiniQrCodeRequest);

            if (StrUtil.isNotEmpty(miniQrUrl)) {
                doctor.setQrCode(miniQrUrl);
                doctorService.update(doctor);
            }
            return miniQrUrl;
        } catch (Exception e) {
            return StrUtil.EMPTY;
        }
    }


    // 获取医生推广患者二维码SaaS
    private String getSpreadPatientUrlSaaS(Long doctorId, Integer source) {

        try {
            // 推广患者
            RecordHospitalVO doctorRecordHospital = doctorRecordService.getDoctorRecordHospital(doctorId);
            Integer agencyId = doctorRecordHospital.getId();
            String ptSpreadCodeKey = null;
            if (Objects.equals(source, UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue())) {
                ptSpreadCodeKey = this.getPtSpreadCodeKey(doctorId, agencyId);
            } else if (Objects.equals(source, UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE.getValue())) {
                ptSpreadCodeKey = this.getPtSpreadCodeBDKey(doctorId, agencyId);
            } else if (Objects.equals(source, UcUserSourceEnum.WECHAT_DOCTOR_HELPER_CODE.getValue())) {
                ptSpreadCodeKey = this.getPtSpreadCodeDHKey(doctorId, agencyId);
            }
            Object cachePtUrl = RedisUtils.get(ptSpreadCodeKey);
            if (cachePtUrl != null) {
                LOGGER.info("从缓存中将患者二维码返回" + cachePtUrl);
                return (String) cachePtUrl;
            }
            // 推广患者
            String ptCodeUrl = null;
            if (Objects.equals(source, UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue())) {
                ptCodeUrl = patientFeignClient.generateQrcodeSaas(PaQrCodeEnum.INVITE.getValue(), doctorId.toString(), doctorRecordHospital.getId(), UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue());
            } else if (Objects.equals(source, UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE.getValue())) {
                ptCodeUrl = patientFeignClient.generateQrcodeSaas(PaQrCodeEnum.INVITE.getValue(), doctorId.toString(), doctorRecordHospital.getId(), UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE.getValue());
            } else if (Objects.equals(source, UcUserSourceEnum.WECHAT_DOCTOR_HELPER_CODE.getValue())) {
                ptCodeUrl = patientFeignClient.generateQrcodeSaas(PaQrCodeEnum.INVITE.getValue(), doctorId.toString(), doctorRecordHospital.getId(), UcUserSourceEnum.WECHAT_DOCTOR_HELPER_CODE.getValue());
            }
            if (ptCodeUrl != null) {
                RedisUtils.set(ptSpreadCodeKey, ptCodeUrl, 24 * 60 * 60);
            }
            return ptCodeUrl;
        } catch (Exception e) {
            LOGGER.error("获取医生推广患者的二维码为异常,doctorId=" + doctorId, e);
            return null;
        }
    }

    // 获取医生推广患者二维码SaaS
    private Pair<String, Long> getSpreadPatientUrlSaaSV2(Long doctorId, Integer source, Integer refreshFlag) {
        try {
            // 推广患者
            RecordHospitalVO doctorRecordHospital = doctorRecordService.getDoctorRecordHospital(doctorId);
            Integer agencyId = doctorRecordHospital.getId();
            String ptSpreadCodeKey = null;
            if (Objects.equals(source, UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue())) {
                ptSpreadCodeKey = this.getPtSpreadCodeKey(doctorId, agencyId);
            } else if (Objects.equals(source, UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE.getValue())) {
                ptSpreadCodeKey = this.getPtSpreadCodeBDKey(doctorId, agencyId);
            } else if (Objects.equals(source, UcUserSourceEnum.WECHAT_DOCTOR_HELPER_CODE.getValue())) {
                ptSpreadCodeKey = this.getPtSpreadCodeDHKey(doctorId, agencyId);
            }
            Object cachePtUrl = RedisUtils.get(ptSpreadCodeKey);
            if (cachePtUrl != null && !YesNoEnum.isYes(refreshFlag)) {
                long expireTime = redisUtils.getExpire(ptSpreadCodeKey) / (24 * 60 * 60);
                if (expireTime > 0) {
                    LOGGER.info("从缓存中将患者二维码返回" + cachePtUrl);
                    return Pair.of((String) cachePtUrl, expireTime);
                }
            }
            // 推广患者
            String ptCodeUrl = null;
            if (Objects.equals(source, UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue())) {
                ptCodeUrl = patientFeignClient.generateQrcodeSaas(PaQrCodeEnum.INVITE.getValue(), doctorId.toString(), doctorRecordHospital.getId(), UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue());
            } else if (Objects.equals(source, UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE.getValue())) {
                ptCodeUrl = patientFeignClient.generateQrcodeSaas(PaQrCodeEnum.INVITE.getValue(), doctorId.toString(), doctorRecordHospital.getId(), UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE.getValue());
            } else if (Objects.equals(source, UcUserSourceEnum.WECHAT_DOCTOR_HELPER_CODE.getValue())) {
                ptCodeUrl = patientFeignClient.generateQrcodeSaas(PaQrCodeEnum.INVITE.getValue(), doctorId.toString(), doctorRecordHospital.getId(), UcUserSourceEnum.WECHAT_DOCTOR_HELPER_CODE.getValue());
            }
            if (ptCodeUrl != null) {
                RedisUtils.set(ptSpreadCodeKey, ptCodeUrl, qrCodeExpireTime * 24 * 60 * 60);
            }
            return Pair.of((String) ptCodeUrl, (long) qrCodeExpireTime - 1);
        } catch (Exception e) {
            LOGGER.error("获取医生推广患者的二维码为异常,doctorId=" + doctorId, e);
            return null;
        }
    }

    @Override
    public SpreadAppVo getAppSpreadInfo(Long doctorId, int type) throws BusinessException {

        // 1.获取医生信息
        Doctor doctor = this.getSpreadDoctorInfo(doctorId);

        // 2.获取分享基本信息
        SpreadBaseVo base = this.getSpreadInfo(doctor);
        SpreadAppVo vo = new SpreadAppVo();
        vo.copyBasePro(base);

        // 4.设置二维码
        if (type == PropertyValueConstants.APP_DOCTOR_2_DOCTOR_TYPE) {
            String spreadDrUrl = this.getSpreadDoctorUrl(doctorId);
            if (spreadDrUrl == null) {
                LOGGER.error("获取医生推广医生的二维码为空,doctorId=" + doctorId);
                spreadDrUrl = this.getSpreadDoctorUrl(doctorId);
            }
            vo.setSpreadQrUrl(spreadDrUrl);
            vo.setSpreadType(1);
        } else if (type == PropertyValueConstants.APP_DOCTOR_2_PATIENT_TYPE) {// 患者
            String spreadPtUrl = this.getSpreadPatientUrl(doctorId);
            if (spreadPtUrl == null) {
                LOGGER.error("获取医生推广患者的二维码为空,doctorId=" + doctorId);
                spreadPtUrl = this.getSpreadPatientUrl(doctorId);
            }
            vo.setSpreadQrUrl(spreadPtUrl);
            vo.setSpreadType(2);
        }

        return vo;
    }

    // 获取医生推广患者二维码
    private String getSpreadPatientUrl(Long doctorId) {

        try {
            // 推广患者
            RecordHospitalVO doctorRecordHospital = doctorRecordService.getDoctorRecordHospital(doctorId);
            Integer agencyId = doctorRecordHospital.getId();
            String ptSpreadCodeKey = this.getPtSpreadCodeKey(doctorId,agencyId);
            Object cachePtUrl = RedisUtils.get(ptSpreadCodeKey);
            if (cachePtUrl != null) {
                LOGGER.info("从缓存中将患者二维码返回" + cachePtUrl);
                return (String) cachePtUrl;
            }
            // 推广患者
            //String patientUrl = remoter.getInviteCodeUrl(PaQrCodeEnum.INVITE, doctorId);
//            String ptCodeUrl = remoter.getInviteCodeUrl(PaQrCodeEnum.INVITE, doctorId);
            String ptCodeUrl = patientFeignClient.generateQrcode(PaQrCodeEnum.INVITE.getValue(), doctorId.toString());
            if (ptCodeUrl != null) {
                RedisUtils.set(ptSpreadCodeKey, ptCodeUrl, 24 * 60 * 60);
            }
            return ptCodeUrl;
        } catch (Exception e) {

            LOGGER.error("获取医生推广患者的二维码为异常,doctorId=" + doctorId, e);
            return null;
        }
    }

    private String getPtSpreadCodeKey(Long doctorId, Integer agencyId) {
        return PropertyValueConstants.SPREAD_PT_URL_KEY + agencyId + "_" + doctorId;
    }

    private String getPtSpreadCodeBDKey(Long doctorId, Integer agencyId) {
        return PropertyValueConstants.SPREAD_PT_URL_BD_KEY + agencyId + "_" + doctorId;
    }

    private String getPtSpreadCodeDHKey(Long doctorId, Integer agencyId) {
        return PropertyValueConstants.SPREAD_PT_URL_DH_KEY + agencyId + "_" + doctorId;
    }


    // 获取医生推广医生二维码
    private String getSpreadDoctorUrl(Long doctorId) {

        String baseDoctorUrl = ConfigUtil.getString("weixin.spread.doctor.url");
        return WeiXinEncrypUtil.encryUrl(baseDoctorUrl, doctorId, CommonConstant.DOCTOR_SPREAD_TYPE_DOCTOR);

    }

    // 获取医生是否可以推广，如果可以推广返回医生信息，否则抛出异常
    private Doctor getSpreadDoctorInfo(Long doctorId) throws BusinessException {

        Doctor doctor = doctorService.getDoctorById(doctorId);

        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.DOCTORID_NOT_EXITS);
        }

        return doctor;
    }

    // 获取医生的基本信息
    private SpreadBaseVo getSpreadInfo(Doctor doctor) throws BusinessException {
        if (doctor == null) {
            LOGGER.warn("医生账户不存在");
            throw new BusinessException(ExceptionCodes.DOCTORID_NOT_EXITS);
        }
        SpreadBaseVo vo = new SpreadBaseVo();

        vo.setName(doctor.getName());
        Integer status = doctor.getStatus();
        if (status == Doctor.AUTH_STATUS_SUCCESS && !StringUtils.isEmpty(doctor.getHeadUrl())) {
            vo.setIconUrl(ImageUrlUtil.genFilePath(doctor.getHeadUrl()));
        } else {
            // 未认证医生设置默认图片
            vo.setIconUrl(ConfigUtil.getString("dr.defualt.head"));
        }

        // 设置职称
        if (doctor.getTitleId() != null) {
            String title = TitleUtil.getTitle(doctor.getTitleId());
            vo.setTitle(title);
        }

        // 设置科室
        String department = "";
        if (doctor.getDepartmentId() != null) {
            if (doctor.getDepartmentId().equals(0)) {
                department = doctor.getCustomDepartment();
            } else {
                Department departmentObj = departmentDao.get(doctor.getDepartmentId());
                if (departmentObj != null) {
                    department = departmentObj.getName();
                }
            }
        }
        vo.setDepartment(department);

        String hospital = "";
        if (doctor.getHospitalId() != null) {
            if (doctor.getHospitalId().equals(0)) {
                hospital = doctor.getHospitalName();
            } else {
                Hospital hospitalObj = hospitalDao.get(doctor.getHospitalId());
                if (hospitalObj != null) {
                    hospital = hospitalObj.getName();
                }
            }
        }
        vo.setHospital(hospital);
        // 注册时间
        vo.setRegistDate(DateUtil.formatDate(doctor.getCreatedAt(), DateUtil.YEAR_MONTH_FORMAT));

        vo.setStatus(doctor.getStatus());
        vo.setRecordStatus(doctor.getRecordStatus());
        vo.setExpertise(doctor.getExpertise());
        return vo;
    }

    @Override
    public BaseInfoVO getIndexBaseInfo(Long doctorId, Long ucDoctorId, Integer roleId) throws BusinessException, IOException {

        Doctor doctor = doctorService.get(doctorId);
        DoctorLabel label = new DoctorLabel(doctor.getLabelType());

        // 首页banner轮盘，显示数量、缓存时长
        Integer bannerCount = ConfigUtil.getInt("index.banner.count");
        Integer bannerTimeout = ConfigUtil.getInt("index.banner.timeout");
        bannerCount = bannerCount <= 0 ? 5 : bannerCount;
        bannerTimeout = bannerTimeout <= 0 ? 900 : bannerTimeout;

        List<BannerVO> bannerVOList = (List<BannerVO>) RedisUtils.get(PropertyValueConstants.getDoctorBannerCache(doctorId));
        if (CollectionUtils.isEmpty(bannerVOList)) {
            bannerVOList = new ArrayList<>();
            List<BannerInfo> bannerList = bannerInfoDao.findByBannerType(BannerInfo.BANNER_TYPE_BANNER, bannerCount);
            if (CollectionUtils.isNotEmpty(bannerList)) {
                for (BannerInfo bannerInfo : bannerList) {
                    if (bannerInfo.getIsLabel()) {
                        List<Long> ids = bannerLabelDao.getLabelIds(bannerInfo.getId());
                        if (ids.size() > 0) {
                            // 是否要展示当前banner
                            // 根据医生id及bannerI判断，该医生是否包含此标签，是否要展示当前banner
                            Boolean result = CmsServiceUtil.drContainLabelId(doctorId, ids);
                            if (!result) {
                                continue;
                            }
                        }
                    }
                    // APP端跳转统一规范
                    BannerVO tempBannerVO = new BannerVO();
                    String imgUrl = bannerInfo.getImgUrl();
                    tempBannerVO.setImageUrl(imgUrl);
                    if (bannerInfo.getIsExternal() == 1 && !StringUtils.isBlank(bannerInfo.getTargetUrl())) {
                        Integer share = (null != bannerInfo.getShare() && !bannerInfo.getShare()) ? NoticeInfo.SHART_N : NoticeInfo.SHARE_Y;
                        BannerShareVO shareVO = new BannerShareVO(bannerInfo.getTitle(), share);
                        tempBannerVO.setTargetUrl(AppJumpProtocol.DR_WEB.parse(UrlUtil.medliveConvert(bannerInfo.getTargetUrl(), doctorId), shareVO));
                    } else {
                        tempBannerVO.setTargetUrl(bannerInfo.getTargetUrl());
                    }
                    String versionCode = imgUrl.substring(imgUrl.lastIndexOf("/") + 1, imgUrl.lastIndexOf("."));
                    tempBannerVO.setVersionCode(versionCode);
                    bannerVOList.add(tempBannerVO);
                }
            }
            // 缓存处理
            RedisUtils.set(PropertyValueConstants.getDoctorBannerCache(doctorId), bannerVOList, bannerTimeout);
        }


        /**
         * 2.3.1 安卓升级有问题  因此加判断  当安卓 且版本小于2.3.1时 返回对应的跳转升级链接
         */
        boolean flag = checkVersion();
        List<BannerVO> layerVOList = new ArrayList<>();
        if (flag) {
            BannerVO vo = new BannerVO();
            vo.setImageUrl(urlUpgrade);
            vo.setTargetUrl("{\"K\":\"web\",\"V\":\"https://www.pgyer.com/hZaW\"}");
            vo.setVersionCode(String.valueOf(System.currentTimeMillis()));
            layerVOList.add(vo);
        } else {
            layerVOList = (List<BannerVO>) RedisUtils.get(PropertyValueConstants.getDoctorLayerCache(doctorId));
            if (CollectionUtils.isEmpty(layerVOList)) {
                layerVOList = new ArrayList<>();
                List<BannerInfo> layerInfos = bannerInfoDao.findByBannerType(BannerInfo.BANNER_TYPE_LAYER, null);
                // int isRead = BannerVO.IS_READ_N; //未读
                if (!CollectionUtils.isEmpty(layerInfos)) {
                    BannerInfo layerInfo = layerInfos.get(0);
                    LOGGER.info("layerInfo：{}", layerInfo);
                /*
                BannerRead bannerRead = bannerReadDao.getBannerByConditions(doctorId, layerInfo.getDoctorId());
                if(bannerRead!=null){
                    isRead = BannerVO.IS_READ_Y; //已读
                }
                */
                    // 是否要展示当前浮层，不带标签的浮层默认展示
                    Boolean display = true;
                    if (layerInfo.getIsLabel()) {
                        // 带标签的浮层默认不展示
                        display = false;
                        List<Long> ids = bannerLabelDao.getLabelIds(layerInfo.getId());
                        if (ids.size() > 0) {
                            // 根据医生id及bannerI判断 该医生是否包含此标签，是否展示当前浮层
                            display = CmsServiceUtil.drContainLabelId(doctorId, ids);
                        }
                    }
                    if (display) {
                        BannerVO tempBannerVO = new BannerVO();
                        // APP端跳转统一规范
                        String imgUrl = layerInfo.getImgUrl();
                        tempBannerVO.setImageUrl(imgUrl);
                        Integer share = (null != layerInfo.getShare() && !layerInfo.getShare()) ? NoticeInfo.SHART_N : NoticeInfo.SHARE_Y;
                        BannerShareVO shareVO = new BannerShareVO(layerInfo.getTitle(), share);
                        if (layerInfo.getIsExternal() == BannerInfo.IS_EXTERNAL_Y && !StringUtils.isBlank(layerInfo.getTargetUrl())) {
                            // tempBannerVO.setTargetUrl(AppJumpProtocol.DR_WEB.parse(UrlUtil.medliveConvert(layerInfo.getTargetUrl(),
                            // doctorId)));
                            tempBannerVO.setTargetUrl(AppJumpProtocol.DR_WEB.parse(UrlUtil.medliveConvert(layerInfo.getTargetUrl(), doctorId)));
                        }
                        String versionCode = imgUrl.substring(imgUrl.lastIndexOf("/") + 1, imgUrl.lastIndexOf("."));
                        tempBannerVO.setVersionCode(versionCode);
                        layerVOList.add(tempBannerVO);
                    }
                    // 不使用外链 直接插入阅读记录
                /*
                if (layerInfo.getIsExternal() == layerInfo.IS_EXTERNAL_N) {
                countBannerReadNum(doctorId, layerInfo.getDoctorId());
                }
                */
                }
                // 缓存处理
                RedisUtils.set(PropertyValueConstants.getDoctorLayerCache(doctorId), layerVOList, bannerTimeout);

            }
        }

        // 获取用户是否存在协议提醒
        List<AgreementVO> agreementVOs = new ArrayList<>();
        try {
            agreementVOs = ucUserAgreementResultFacade.getUserUnread(doctor.getUcUserId(), 2).getData();
        }catch (Exception e){
            LOGGER.info("协议提醒异常：{}",e);
        }

        // v2.3获取账户可提现积分、好评数
        //int applyingPoint = this.pointService.findApplyingPointByDoctorId(doctorId);

        // TODO 星级记录数
        int commentCount = (int) drConsultCommentDao.getCommentCount(doctorId);

        BaseInfoVO baseInfoVO = new BaseInfoVO();
        Long userId = UserUtil.getUserId();
        baseInfoVO.setCreateNewDoctorTeamFlag(joinTeamConfig.hasCreateTeamPermission(userId));
        baseInfoVO.setStatus(doctor.getStatus());
        baseInfoVO.setDoctorId(doctorId);
        String headUrl = doctor.getHeadUrl();
        if (StringUtils.isNotBlank(headUrl)) {
            baseInfoVO.setHeaderImageUrl(ImageUrlUtil.genFilePath(headUrl));
        }
        baseInfoVO.setBanner(bannerVOList);
        baseInfoVO.setRecomTrialTimes(0);// 推荐用药试用次数

        //baseInfoVO.setApplyingPoint(applyingPoint);
        baseInfoVO.setCommentCount(commentCount);
        baseInfoVO.setLayer(layerVOList);
        baseInfoVO.setAgreementList(agreementVOs);
        // V2.5.0 添加推荐购药处方笺必要信息
        baseInfoVO.setName(doctor.getName());
        baseInfoVO.setJobTitle(DrTitleEnum.getDrTitleName(doctor.getTitleId()));
        baseInfoVO.setDepartmentId(doctor.getDepartmentId());
        baseInfoVO.setTitle(Doctor.AUTH_STATUS_SUCCESS == doctor.getStatus() ? doctor.getName() + "医生云工作室" : "医生云工作室");
        //医生项目首页通知
        NoticeBoardInfoVO noticeBoardInfo = appNoticeBoardService.getNoticeBoardInfo(NoticeTypeEnum.PROJECT_JOIN.getType(), ucDoctorId, roleId);
        //医生加入项目列表
        List<Long> notDisplayDoctorIds = new ArrayList<>();
        if (StringUtils.isNotBlank(digitalMarketingIndexButtonNotDisplayList)) {
            notDisplayDoctorIds = Arrays.stream(digitalMarketingIndexButtonNotDisplayList.split(",")).map(Long::parseLong).distinct().collect(Collectors.toList());
        }
        List<ActivityManageInfoResponse> joinProjectList = ucUserFacadePlus.getJoinProjectList(roleId, ucDoctorId);
        // 找出首页需要展示的最新的项目详情
        if (ObjectUtil.isNotNull(noticeBoardInfo)) {
            ActivityManageInfoResponse activityManageInfoResponse = joinProjectList.stream()
                    .filter(p -> ObjectUtil.equals(noticeBoardInfo.getBussinessCode(), p.getProjectCode()) && ObjectUtil.equals(ActivityProjectStatusEnum.IN_PROGRESS.getValue(), p.getProjectStatus()))
                    .findFirst()
                    .orElse(new ActivityManageInfoResponse());
            noticeBoardInfo.setProjectType(activityManageInfoResponse.getProjectType());
            if (ActivityProjectTypeEnum.DIGITAL_MARKETING.getCode().equals(activityManageInfoResponse.getProjectType())) {
                // 说明是数字营销项目
                NoticeTypeEnum noticeTypeEnum = NoticeTypeEnum.getNameByType(noticeBoardInfo.getNoticeType());
                noticeBoardInfo.setNoticeContent(String.format(noticeTypeEnum.getNoticeMsg(), ActivityProjectTypeEnum.DIGITAL_MARKETING.getDescription()));
            }
        }
        // 具体赋值（首页通知 + 项目列表）
        baseInfoVO.setProjectInfos(filterProjectInfoForDigital(joinProjectList, noticeBoardInfo, doctor.getUcUserId(), notDisplayDoctorIds));
        // 全局配置的校验
        if (ObjectUtil.isNotNull(noticeBoardInfo) && ObjectUtil.equals(ActivityProjectTypeEnum.DEFAULT.getCode(), noticeBoardInfo.getProjectType())) {
            // 默认项目，展示
            baseInfoVO.setNoticeBoardInfo(noticeBoardInfo);
        } else if (digitalMarketingIndexButtonDisplay && !notDisplayDoctorIds.contains(doctor.getUcUserId())) {
            baseInfoVO.setNoticeBoardInfo(noticeBoardInfo);
        } else {
            baseInfoVO.setNoticeBoardInfo(null);
        }
        // 添加医生备案状态
        baseInfoVO.setRecordStatus(doctor.getRecordStatus());

        //职业类型
        baseInfoVO.setCareerType(doctor.getCareerType());
        List<Integer> prescribePermissions = Lists.newArrayList();
        prescribePermissions.add(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
        if (doctor.getCareerType() == 1 && doctor.getPracType() == 1) {
            prescribePermissions.add(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
        } else if (doctor.getCareerType() == 1 && doctor.getPracType() == 2) {
            prescribePermissions.add(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
            prescribePermissions.add(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
        }
        //职业对应开方权限
        baseInfoVO.setPrescribePermissions(prescribePermissions);

        baseInfoVO.setIsPublic(label.getKeepRule() ? Doctor.PUBLIC_STATUS_YES : Doctor.PUBLIC_STATUS_NO);

        // 2.9 添加医生最近一次申请证书登记的手机号
        String lastCertificationPhone = doctorCertificateVoucherService.getLastCertificationPhone(doctorId);
        baseInfoVO.setLastCertificationPhone(lastCertificationPhone);// 最近一次申请证书登记的手机号

        // 2.12.0 健康检查医生标识
        Integer cityId = doctorService.getDoctorAreaCityId(doctorId, doctor);
        //baseInfoVO.setExamine(this.specialDoctorFunc.isExamineDoctor(doctorId, cityId) ? BaseInfoVO.EXAMINE_DOCTOR_FLAG_TRUE : BaseInfoVO
        // .EXAMINE_DOCTOR_FLAG_FALSE);
        baseInfoVO.setExamine(BaseInfoVO.EXAMINE_DOCTOR_FLAG_TRUE);
        LOGGER.info("检查入口；cityId：{}，isExamine：{}", cityId, baseInfoVO.getExamine());

        // 2.19.0医嘱处方标识
        baseInfoVO.setRecordRecom(label.getRecordRecom() ? 1 : 0);
        // 2.19加在这里主诉和既往史必填标识
//        baseInfoVO.setRequiredFlag(remoter.getRequiredFlag());
        baseInfoVO.setRequiredFlag(emrFeignClient.getRequiredFlag());

        //是否安全用药范围医生  
        baseInfoVO.setRecomSafe(label.getRecomSafe() ? 1 : 0);
        // 科室-2.19
        Integer departmentId = doctor.getDepartmentId();
        int departmentParentId = 0;
        if (departmentId != null) {
            if (departmentId == 0) {
                baseInfoVO.setDepartmentName(doctor.getCustomDepartment());// 自定义可是名
            } else {
                // 科室名称
                Department department = departmentDao.get(departmentId);
                baseInfoVO.setDepartmentName(department.getName());
                departmentParentId = department.getParentId();
            }
        }

        //父级科室或自定义科室
        String firstDepartmentName = baseInfoVO.getDepartmentName();
        if (departmentParentId != 0) {
            Department parentDepartment = departmentDao.get(departmentParentId);
            if (parentDepartment != null) {
                firstDepartmentName = parentDepartment.getName();
            }
        }
        baseInfoVO.setFirstDepartmentName(firstDepartmentName);
        // 医院-2.19
        Integer hospitalId = doctor.getHospitalId();
        if (hospitalId != null) {
            if (hospitalId == 0) {
                baseInfoVO.setHospitalName(doctor.getHospitalName());
            } else {
                Hospital hospital = hospitalDao.getHospitalById(hospitalId);
                baseInfoVO.setHospitalName(hospital.getName());
            }
            baseInfoVO.setHospitalId(hospitalId);
        }

        baseInfoVO.setParentId(invterLogService.getParentIdByDoctorId(doctorId));
        // 最新一条公告或消息-2.21添加
        LateNoticeVO lateTitle = null;
        try {
            lateTitle = indexService.getLateNotice(doctorId);
        } catch (Exception e) {
            LOGGER.info("查询最近一条公告或通知错误,message:{}", e.getMessage());
        }
        baseInfoVO.setLateTitle(lateTitle);

        baseInfoVO.setShowCommission(0);
        baseInfoVO.setShowGoodsCommission(0);
        DrBaseBusinessDataBO baseBusinessDataBO = recomFeginClient.getDrBaseBusinessData(doctorId);
        // 待处理求药数
        baseInfoVO.setUntreatedRequireNum(null == baseBusinessDataBO.getUntreatedRequireNum() ? 0 : baseBusinessDataBO.getUntreatedRequireNum());
        // 获取随访推送记录中待指导状态的总数
        baseInfoVO.setSurveySendUnguidedNum(surveySendDao.countBusinessSendByDoctorIdAndStatus(doctorId, SurveySend.STATUS_ANSWERED));
        Boolean b = chineseDoctorService.ifChinese(doctorId);
        if (b){
            baseInfoVO.setChineseMedicine(1);
        }else {
            baseInfoVO.setChineseMedicine(0);
        }
        // 设置医生诊费设置
        setDefaultDoctorGlobalCharge(doctor.getUcUserId(),doctor.getId());

        // 阳光收入提醒
        Integer doctorSwitchStatus = businessSwitchService.getDoctorSwitchStatus(doctor.getUcUserId(), DoctorConstants.DR_BUSINESS_INCOME_REMIND);
        baseInfoVO.setSunshineIncomeRemind(ObjectUtil.equal(doctorSwitchStatus, DoctorConstants.DR_BUSINESS_SWITCH_OPEN) ? cureRemoteFeignPlus.getIncomeRemind(doctor.getUcUserId()) : 0);

        //更新医生操作时间
        updateDoctorOperateDate(doctor);
        // 处理医生医院名称的显示
        cn.hutool.core.lang.Pair<Integer, String> typeNamePair = doctorConfigService.buildDoctorHospitalName(doctor.getCommonConfigItem(), doctor.getId(), baseInfoVO.getHospitalName());
        baseInfoVO.setHospitalDisplayType(typeNamePair.getKey());
        baseInfoVO.setHospitalDisplayName(typeNamePair.getValue());

        // 获取医生配置
        DoctorCommonConfigItemDto doctorCommonConfigItemDto = doctorConfigService.queryDoctorCommonConfigItem(doctor.getCommonConfigItem(), doctorId, null);
        baseInfoVO.setIsShowBankCardSetting(Objects.isNull(doctorCommonConfigItemDto) || Objects.isNull(doctorCommonConfigItemDto.getIsShowBankCardSetting()) ? DoctorCommonConfigItemDto.TRUE : doctorCommonConfigItemDto.getIsShowBankCardSetting());
        baseInfoVO.setIsShowMyIncome(Objects.isNull(doctorCommonConfigItemDto) || Objects.isNull(doctorCommonConfigItemDto.getIsShowMyIncome()) ? DoctorCommonConfigItemDto.TRUE : doctorCommonConfigItemDto.getIsShowMyIncome());
        return baseInfoVO;
    }

    @Value("${is.change.cure.free:0}")
    private Integer isChangeCureFree;
    @Value("${is.change.cure.free.app.version:替换版本号}")
    private String isChangeCureFreeAppVersion;


    @Resource
    private CureFeignClient cureFeignClient;

    private void setDefaultDoctorGlobalCharge(Long ucDoctorId, Long doctorId) {
        try {
            if (isChangeCureFree == 1) {
                if (!checkIsChangeCureFreeAppVersion()) {
                    LOGGER.info("当前获取APP版本未升级");
                    return;
                }
                ConsultChargeGlobalVO consultChargeGlobalVO = ConsultChargeGlobalVO.builder()
                        .doctorId(doctorId)
                        .ucDoctorId(ucDoctorId)
                        .firsCureFree(1)
                        .doctorAddCureFree(1)
                        .build();
                Result<Integer> result = cureFeignClient.saveIfNotExist(consultChargeGlobalVO);
                LOGGER.info("invoke saveIfNotExist success:{}", result);
            }
        } catch (Exception e) {
            LOGGER.error("设置医生默认全局诊费失败 e:{}", e.getMessage());
        }
    }

    private void updateDoctorOperateDate(Doctor doctor) {
        DocDoctorUpdateRequest request = new DocDoctorUpdateRequest();
        request.setId(doctor.getId());
        request.setUserId(doctor.getId());
        request.setLastOperateTime(LocalDateTime.now());
        doctorCenterRemoteApiPlus.updateDoctor(request);
    }

    private boolean checkIsChangeCureFreeAppVersion() {
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");

        if (VersionUtil.compareVersion(isChangeCureFreeAppVersion, version) <= 0) {
            return true;
        }
        return false;
    }

    /**
     * 版本号 < 2.3.1 且为安卓时 返回true  否则返回false
     * @return
     */
    private boolean checkVersion() {
        /**
         * _p 平台  0 安卓 1 ios
         */
        String header = RequestContextHolderUtil.getRequest().getHeader("_p");

        /**
         * _v  版本号   版本号大于
         */
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");

        if ("0".equals(header) && VersionUtil.compareVersion("2.3.2", version) == 1) {
            return true;
        }
        return false;
    }


    @Override
    public PageVO<MessagePushHistory> getUserDynamics(Long doctorId, PageParamVO page) {
        Page<MessagePushHistory> resultPage = messagePushHistoryDao.findPagePaList(doctorId, page.getPage(), page.getNum(), new Date(), MessagePushHistory.DINAMIC_INFO);
        return CustomizedPageConvertor.pageConvert(resultPage);
    }

    /*
     * 获取系统公告分页数据
     * IIndexService.getNoticePage()
     */
    @Override
    public PageVO<NoticePageVO> getNoticePage(Long doctorId, Integer sort, String limitTime, Long topic, PageParamVO pageParam)
            throws BusinessException {
        // Page<NoticeInfo> result = new Page<NoticeInfo>();
        Doctor doctor = doctorDao.get(doctorId);

        if (null == doctor) {
            LOGGER.error(" getNoticePage ERROR ; doctor not exist : doctorId={}", doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_ACC_NOT_EXITS);
        }

        Page<CustomNoticeInfo> result = noticeInfoDao.getNoticePage(pageParam, limitTime, topic, doctor);

        Page<NoticePageVO> resultPage = new Page<>();
        resultPage.setPageNo(result.getPageNo());
        resultPage.setPageSize(result.getPageSize());
        resultPage.setTotalCount(result.getTotalCount());

        List<NoticePageVO> resultList = new ArrayList<>();
        if (null != result.getResult() && !result.getResult().isEmpty()) {
            // cms公告id
            List<Long> cmsIdList = new ArrayList<>();
            // 自定义公告id
            List<Long> drIdList = new ArrayList<>();
            for (CustomNoticeInfo info : result.getResult()) {
                if (info.getTableType() == CustomNoticeInfo.TABLE_TYPE_CMS) {
                    cmsIdList.add(info.getId());
                } else if (info.getTableType() == CustomNoticeInfo.TABLE_TYPE_DR) {
                    drIdList.add(info.getId());
                }
            }
            // cms公告
            Map<Long, NoticeInfo> cmsNoticeInfoMap = noticeInfoDao.getNoticeInfoByList(cmsIdList);
            // 自定义公告
            Map<Long, DrNoticeInfo> drNoticeInfoMap = drNoticeInfoDao.getDrNoticeInfoByList(drIdList);
            // 公告主题
            Map<Long, NoticeTopic> topicMap = noticTopicDao.getTopicMap();

            for (CustomNoticeInfo customInfo : result.getResult()) {
                // 构建cmsVO
                if (customInfo.getTableType() == CustomNoticeInfo.TABLE_TYPE_CMS) {
                    NoticeInfo noticeInfo = cmsNoticeInfoMap.get(customInfo.getId());
                    NoticePageVO noticePageVO = new NoticePageVO(noticeInfo);
                    // 公告主题
                    NoticeTopic tempTopic = topicMap.get(noticeInfo.getTopicId());
                    noticePageVO.setTopic(null == tempTopic ? "" : tempTopic.getName());
                    // 若为非图文类型公告，则列表页返回正文
                    if (NoticeInfo.NOTICE_TYPE_LINK_URL == noticeInfo.getNoticeType()) {
                        noticePageVO.setContent(UrlUtil.medliveConvert(noticeInfo.getContent(), doctorId));
                    } else if (NoticeInfo.NOTICE_TYPE_PIC_TEXT != noticeInfo.getNoticeType()) {
                        noticePageVO.setContent(noticeInfo.getContent());
                    }
                    resultList.add(noticePageVO);

                    // 处理阅读数(纯文本类 公告)
                    if (NoticeInfo.NOTICE_TYPE_PLAIN_TEXT == noticeInfo.getNoticeType()) {
                        this.handleReadNum(doctorId, noticeInfo);
                    }
                } else if (customInfo.getTableType() == CustomNoticeInfo.TABLE_TYPE_DR) {
                    DrNoticeInfo drNoticeInfo = drNoticeInfoMap.get(customInfo.getId());
                    NoticePageVO noticePageVO = new NoticePageVO();
                    // 公告主题
                    NoticeTopic tempTopic = topicMap.get(drNoticeInfo.getTopicId());
                    noticePageVO.setTopic(null == tempTopic ? "" : tempTopic.getName());
                    noticePageVO.setId(drNoticeInfo.getId());
                    noticePageVO.setNoticeType(drNoticeInfo.getNoticeType());
                    noticePageVO.setStartTime(drNoticeInfo.getStartTime());
                    noticePageVO.setTitle(drNoticeInfo.getTitle());
                    // 图片处理
                    if (StringUtils.isNotEmpty(drNoticeInfo.getCoverImg())) {
                        noticePageVO.setCoverImg(ImageUrlUtil.genNoticePath(drNoticeInfo.getCoverImg()));
                        noticePageVO.setShowCoverImg(NoticeInfo.NOTICE_COVER_HIDDEN);
                    }
                    // 若为非图文类型公告，则列表页返回正文
                    if (NoticeInfo.NOTICE_TYPE_LINK_URL == drNoticeInfo.getNoticeType()) {
                        noticePageVO.setContent(UrlUtil.medliveConvert(drNoticeInfo.getContent(), doctorId));
                    } else if (NoticeInfo.NOTICE_TYPE_PIC_TEXT != drNoticeInfo.getNoticeType()) {
                        noticePageVO.setContent(drNoticeInfo.getContent());
                    }
                    resultList.add(noticePageVO);
                }

            }
        }

        // 处理公告页面内排序(默认1，1：正序，2：倒叙)
        if (null == sort || sort == 1) {
            Collections.reverse(resultList);
        }

        resultPage.setResult(resultList);

        return CustomizedPageConvertor.pageConvert(resultPage);
    }

    /*
     * 获取系统公告详情 IIndexService.getNoticeDetail()
     */
    @Override
    public NoticePageVO getNoticeDetail(Long doctorId, Long noticeId) throws BusinessException {

        NoticeInfo noticeInfo = noticeInfoDao.get(noticeId);
        if (null == noticeInfo) {
            LOGGER.error(" getNoticeDetail ERROR ; NoticeInfo not exist : noticeId={}", noticeId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        NoticePageVO noticePageVO = new NoticePageVO(noticeInfo);
        NoticeTopic tempTopic = noticTopicDao.get(noticeInfo.getTopicId());
        noticePageVO.setTopic(null == tempTopic ? "" : tempTopic.getName());
        noticePageVO.setContent(noticeInfo.getContent());
        noticePageVO.setDecodeContent(HtmlUtils.htmlUnescape(noticeInfo.getContent()));

        // 处理阅读数(非纯文本类 公告)
        if (null != doctorId && NoticeInfo.NOTICE_TYPE_PLAIN_TEXT != noticeInfo.getNoticeType()) {
            this.handleReadNum(doctorId, noticeInfo);
        }
        // 2.13
        // buttonComment app按钮文案
        if (StringUtils.isNotBlank(noticeInfo.getLinkComment())) {
            if (NoticeInfo.URL_TYPE_EDU.intValue() == noticeInfo.getUrlType().intValue()) {
                List<EduInfo> eduInfos = eduDao.getEduInfoByUrl(UrlUtil.urlEncode(noticeInfo.getUrlLink()));
                if (eduInfos.size() > 0) {
                    noticePageVO.setButtonComment(noticeInfo.getLinkComment());
                    // eduUrl 宣教地址
                    noticePageVO.setUrlType(NoticeInfo.URL_TYPE_EDU);
                    noticePageVO.setEduUrl(noticeInfo.getUrlLink());

                    EduInfo eduInfo = eduInfos.get(0);
                    // eduTitle 宣教标题
                    // eduOrigin 宣教来源
                    noticePageVO.setEduId(eduInfo.getId());
                    noticePageVO.setEduTitle(eduInfo.getEduTitle());
                    noticePageVO.setEduOrigin(eduInfo.getEduOrigin());
                    // 宣教id-阅读数
                    List<EduAnalysis> analysis = eduDao.getReadCount(eduInfo.getId(), doctorId);
                    LOGGER.info("根据宣教id及医生id 获取宣教的阅读量 analysis:{}", analysis);
                    // readCount 阅读数
                    if (analysis.size() <= 0) {
                        noticePageVO.setReadCount(0);
                    } else {
                        EduAnalysis eduAnalysis = analysis.get(0);
                        noticePageVO.setReadCount(eduAnalysis.getReadCount());
                    }
                }
            } else {
                noticePageVO.setButtonComment(noticeInfo.getLinkComment());
                noticePageVO.setUrlType(NoticeInfo.URL_TYPE_USER);
            }
        }
        return noticePageVO;
    }

    /**
     * 处理公告阅读数
     * IndexServiceImpl.handleReadNum()
     *
     * @param doctorId
     * @param noticeInfo
     *
     * @Date 2016年3月30日
     * @since 2.3.0
     */
    private void handleReadNum(Long doctorId, NoticeInfo noticeInfo) {

        // mongo处理公告阅读数
        NoticeReader noticeReader = noticeReaderDao.getNoticeReader(noticeInfo.getId(), doctorId);

        if (null == noticeReader) {
            noticeReader = new NoticeReader();
            noticeReader.setNoticeId(noticeInfo.getId());
            noticeReader.setReader(doctorId);
            noticeReader.setReadTime(DateUtil.getCurrentFormatDateTime());
            noticeReaderDao.saveNoticeReader(noticeReader);
        }

    }

    /**
     * Banner图计数
     *
     * @param doctorId
     * @param bannerId
     *
     * @Author YongYang
     * @Date 2016年6月24日
     * @see IIndexService#countBannerReadNum(java.lang.Long,
     * java.lang.Long)
     * @since 1.0.0
     */
    @Override
    public void countBannerReadNum(Long doctorId, Long bannerId) {
        BannerRead bannerRead = bannerReadDao.getBannerByConditions(doctorId, bannerId);
        if (bannerRead == null) {
            bannerRead = new BannerRead();
            bannerRead.setBannerId(bannerId);
            bannerRead.setDoctorId(doctorId);
            bannerRead.setLastReadTime(DateUtil.getCurrentFormatDateTime());
            bannerReadDao.save(bannerRead);
        }
    }

    @Override
    public StartInfoVO getStartInfo(Long doctorId) throws Exception {
        StartInfoVO resultVO = new StartInfoVO(new ArrayList<>());
        List<BannerVO> startup = new ArrayList<>();
        List<BannerInfo> bannerInfoList = bannerInfoDao.findByBannerType(BannerInfo.BANNER_TYPE_START, null);
        List<BannerInfo> canShowList = new ArrayList<>();
        if (null != bannerInfoList && bannerInfoList.size() > 0) {
            for (BannerInfo bannerInfo : bannerInfoList) {
                if (this.canShow(bannerInfo, doctorId)) {
                    canShowList.add(bannerInfo);
                }
            }
        }
        // 从可展示范围列表随机取一张进行返回
        if (canShowList.size() > 0) {
            int size = canShowList.size();
            int randomIndex = new SecureRandom().nextInt(size);
            BannerInfo resultBanner = canShowList.get(randomIndex);
            BannerVO vo = new BannerVO();
            vo.setImageUrl(ImageUrlUtil.genBannerPath(resultBanner.getImgUrl()));
            Integer share = (null != resultBanner.getShare() && !resultBanner.getShare()) ? NoticeInfo.SHART_N : NoticeInfo.SHARE_Y;
            BannerShareVO shareVO = new BannerShareVO(resultBanner.getTitle(), share);
            if (resultBanner.getIsExternal() == BannerInfo.IS_EXTERNAL_Y && !StringUtils.isEmpty(resultBanner.getTargetUrl())) {
                vo.setTargetUrl(AppJumpProtocol.DR_WEB.parse(UrlUtil.medliveConvert(resultBanner.getTargetUrl(), doctorId), shareVO));
            }
            startup.add(vo);
            resultVO.setStartup(startup);
        }
        return resultVO;
    }

    /**
     * 给定首页启动图活动是否可以在指定医生客户端展示
     * 注：仅限启动图可使用此方法
     * 逻辑如下：
     * 1、doctorId为空，banner非标签，可展示；
     * 2、doctorId为空，banner带标签，不可展示；
     * 3、doctorId非空，banner非标签，可展示；
     * 4、doctorId非空，banner带标签，根据双方标签交集判断是否展示；
     * IndexServiceImpl.canShow()
     *
     * @param bannerInfo
     * @param doctorId
     *
     * @return
     *
     * @author fangguanhong
     * @Date 2018年4月26日
     * @since 1.0.0
     */
    public boolean canShow(BannerInfo bannerInfo, Long doctorId) {
        boolean result = true;
        if (bannerInfo.getIsLabel()) {
            if (null != doctorId) {
                // 带标签的活动在可以拿到用户信息的情况下需要判断用户是否包含此活动所携带标签，以此判断是否可以显示此活动
                List<Long> ids = bannerLabelDao.getLabelIds(bannerInfo.getId());
                result = CmsServiceUtil.drContainLabelId(doctorId, ids);
            } else {
                // 带标签的活动在拿不到用户信息的情况下必定不展示
                result = false;
            }
        }
        return result;
    }

    @Override
    public List<NoticeListTypeVO> getNoticeListType(Long doctorId) throws Exception {
        List<NoticeListTypeVO> list = new ArrayList<>();
        Doctor doctor = doctorService.get(doctorId);
        // 公告类型
        Map<Long, NoticeTopic> map = noticTopicDao.getTopicMap();
        NoticeTopic systemTopic = map.get(NoticeListTypeVO.NOTICETYPE_SYSTEM);// 系统公告

        /*
         * 系统公告
         */
        // 最近一条系统公告
        NoticeInfo systemNotice = noticeInfoDao.getLateNoticeInfo(doctor, systemTopic.getId());
        NoticeListTypeVO systemNoticeVO = new NoticeListTypeVO();
        systemNoticeVO.setNoticeType(NoticeListTypeVO.NOTICETYPE_SYSTEM);
        systemNoticeVO.setLogo(ImageUrlUtil.genNoticePath(ConfigUtil.getString("notice.logo.system")));
        systemNoticeVO.setName(systemTopic.getName());
        if (systemNotice != null) {
            systemNoticeVO.setTitle(systemNotice.getTitle());// 标题内容
            systemNoticeVO.setSendTime(systemNotice.getStartTime().getTime());// 发送时间
            // linkUrl
            String systemTargetUrl = IMnoticeUtil.getTargetUrl(systemTopic);
            String systemLinkUrl = AppJumpProtocol.DR_WEB.parse(systemTargetUrl);
            systemNoticeVO.setLinkUrl(systemLinkUrl);
            list.add(systemNoticeVO);
        }

        /*
         * 系统通知
         */
        // 最近一条系统通知
        MessagePushHistory dynamicMsg = messagePushHistoryDao.getLateMessage(doctorId, MessagePushHistory.DINAMIC_INFO);
        NoticeListTypeVO dynamicMsgVO = new NoticeListTypeVO();
        dynamicMsgVO.setNoticeType(NoticeListTypeVO.NOTICETYPE_DYNAMIC);
        dynamicMsgVO.setLogo(ImageUrlUtil.genNoticePath(ConfigUtil.getString("notice.logo.dynamic")));
        dynamicMsgVO.setName(ConfigUtil.getString("notice.dynamic.text"));
        if (dynamicMsg != null) {
            dynamicMsgVO.setTitle(dynamicMsg.getContent());// 标题内容
            dynamicMsgVO.setSendTime(dynamicMsg.getCreatedAt().getTime());// 发送时间
            // linkUrl
            dynamicMsgVO.setLinkUrl(AppJumpProtocol.DR_DYNAMIC.parse());
            list.add(dynamicMsgVO);
        }

        /*
         * 随访结果通知
         */
        // 最近一条随访结果
        MessagePushHistory message = messagePushHistoryDao.getLateMessage(doctorId, MessagePushHistory.FOLLOW_UP_INFO);
        NoticeListTypeVO messageVO = new NoticeListTypeVO();
        messageVO.setNoticeType(NoticeListTypeVO.FOLLOWUP_CALLBACK);
        messageVO.setLogo(ImageUrlUtil.genNoticePath(ConfigUtil.getString("notice.logo.followup")));
        messageVO.setName(ConfigUtil.getString("notice.followup.text"));
        if (message != null) {
            messageVO.setTitle(message.getContent());// 标题内容
            messageVO.setSendTime(message.getCreatedAt().getTime());// 发送时间
            // linkUrl
            messageVO.setLinkUrl(AppJumpProtocol.DR_FOLLOWUP.parse());
            list.add(messageVO);
        }

        return list;
    }

    @Override
    public LateNoticeVO getLateNotice(Long doctorId) throws Exception {
        Doctor doctor = doctorService.get(doctorId);
        // 最近一条通用公告
        NoticeInfo notice = noticeInfoDao.getLateNoticeInfo(doctor, null);
        // 新手教程
        //DrNoticeInfo drNotice = this.drNoticeInfoDao.getNewDoctorNotice(doctorId, DrNoticeInfo.MSG_SCENE_NEW_DOCTOR);
        // 最近一条系统通知
        MessagePushHistory message = messagePushHistoryDao.getLateMessage(doctorId, MessagePushHistory.DINAMIC_INFO);
        // 公告类型
        Map<Long, NoticeTopic> map = noticTopicDao.getTopicMap();
        //NoticeTopic newTopic = map.get(LateNoticeVO.NOTICETYPE_NEW);// 行业新闻
        //NoticeTopic doctorTopic = map.get(LateNoticeVO.NOTICETYPE_DOCTOR);// 医生学院
        NoticeTopic systemTopic = map.get(LateNoticeVO.NOTICETYPE_SYSTEM);// 系统公告
        // 取时间最近一条消息
        String title = null;
        Long noticeType = null;
        String linkUrl = null;
        Long time = null;// 用于比较
        // 判断通用公告
        if (notice != null) {
            title = notice.getTitle();
            time = notice.getStartTime().getTime();

            if (notice.getTopicId().longValue() == systemTopic.getId().longValue()) {// 系统公告
                noticeType = LateNoticeVO.NOTICETYPE_SYSTEM;
                String systemTargetUrl = IMnoticeUtil.getTargetUrl(systemTopic);
                linkUrl = AppJumpProtocol.DR_WEB.parse(systemTargetUrl);
            }
        }

        // 判断系统通知
        if (message != null) {
            if (time != null) {
                if (time < message.getCreatedAt().getTime()) {
                    title = message.getContent();
                    time = message.getCreatedAt().getTime();
                    noticeType = LateNoticeVO.NOTICETYPE_DYNAMIC;
                    linkUrl = AppJumpProtocol.DR_DYNAMIC.parse();
                }
            } else {
                title = message.getContent();
                time = message.getCreatedAt().getTime();
                noticeType = LateNoticeVO.NOTICETYPE_DYNAMIC;
                linkUrl = AppJumpProtocol.DR_DYNAMIC.parse();
            }
        }
        LateNoticeVO lateVO = null;
        if (title != null) {
            lateVO = new LateNoticeVO();
            lateVO.setTitle(title);
            lateVO.setSendTime(time);
            lateVO.setNoticeType(noticeType);
            lateVO.setLinkUrl(linkUrl);

        }
        return lateVO;
    }

    /**
     * 医生首页展示（目前对于数字营销项目（应用包含多个项目），进行去重，应用只展示一个，对应详情都要展示）
     *
     * @param joinProjectList 医生加入的项目
     * @param noticeBoardInfo
     * @param ucUserId
     * @return
     */
    private List<ProjectInfoVO> filterProjectInfoForDigital(List<ActivityManageInfoResponse> joinProjectList, NoticeBoardInfoVO noticeBoardInfo, Long ucUserId, List<Long> notDisplayDoctorIds) throws IOException {
        // 数字营销应用配置
        Map<String, String> digitalMarketingProjectUrlMap = objectMapper.readValue(digitalMarketingProjectUrl, new TypeReference<Map<String, String>>() {});
        // 1. 处理非 DIGITAL_MARKETING 类型的项目（DEFAULT 和其他类型）
        List<ProjectInfoVO> nonDigitalProjects = Optional.ofNullable(joinProjectList)
                .orElse(Lists.newArrayList())
                .stream()
                .filter(p -> !ObjectUtil.equals(ActivityProjectTypeEnum.DIGITAL_MARKETING.getCode(), p.getProjectType()))
                .map(s -> ProjectInfoVO.builder()
                        .projectId(s.getProjectId())
                        .projectName(s.getProjectName())
                        .projectCode(s.getProjectCode())
                        .projectType(s.getProjectType())
                        .multipleProjectsFlag(Boolean.FALSE)
                        .build())
                .collect(Collectors.toList());

        // 2. 处理 DIGITAL_MARKETING 类型的项目
        List<ProjectInfoVO> digitalProjects = Lists.newArrayList();
        if (digitalMarketingIndexButtonDisplay && !notDisplayDoctorIds.contains(ucUserId)) {
            digitalProjects = Optional.ofNullable(joinProjectList)
                    .orElse(Lists.newArrayList())
                    .stream()
                    .filter(p ->
                            ObjectUtil.equals(ActivityProjectTypeEnum.DIGITAL_MARKETING.getCode(), p.getProjectType()) &&
                                    digitalMarketingProjectUrlMap.containsKey(p.getProjectCode()) &&
                                    ObjectUtil.equals(ActivityProjectStatusEnum.IN_PROGRESS.getValue(), p.getProjectStatus())
                    )
                    .collect(Collectors.collectingAndThen(
                            Collectors.toList(),
                            list -> {
                                if (list.isEmpty()) {
                                    return Collections.emptyList();
                                } else if (list.size() == 1) {
                                    // 单个项目：保留原始信息
                                    ActivityManageInfoResponse project = list.get(0);
                                    if (ObjectUtil.isNotNull(noticeBoardInfo)) {
                                        noticeBoardInfo.setMultipleProjectsFlag(Boolean.FALSE);
                                    }
                                    return Collections.singletonList(
                                            ProjectInfoVO.builder()
                                                    .projectId(project.getProjectId())
                                                    .projectName(ActivityProjectTypeEnum.DIGITAL_MARKETING.getDescription())
                                                    .projectCode(project.getProjectCode())
                                                    .projectType(project.getProjectType())
                                                    .multipleProjectsFlag(Boolean.FALSE)
                                                    .build()
                                    );
                                } else {
                                    // 多个项目：合并为一条特殊记录(数字营销项目才进行处理)
                                    if (ObjectUtil.isNotNull(noticeBoardInfo) && ActivityProjectTypeEnum.DIGITAL_MARKETING.getCode().equals(noticeBoardInfo.getProjectType())) {
                                        noticeBoardInfo.setMultipleProjectsFlag(Boolean.TRUE);
                                        noticeBoardInfo.setProjectUrl(null);
                                        noticeBoardInfo.setBussinessCode(null);
                                        noticeBoardInfo.setBussinessId(null);
                                    }
                                    return Collections.singletonList(
                                            ProjectInfoVO.builder()
                                                    .projectId(null)
                                                    .projectName(ActivityProjectTypeEnum.DIGITAL_MARKETING.getDescription())
                                                    .projectCode(null)
                                                    .projectType(ActivityProjectTypeEnum.DIGITAL_MARKETING.getCode())
                                                    .multipleProjectsFlag(Boolean.TRUE)
                                                    .build()
                                    );
                                }
                            }
                    ));
        }

        // 3. 合并所有结果
        List<ProjectInfoVO> allProjects = new ArrayList<>();
        allProjects.addAll(nonDigitalProjects);
        allProjects.addAll(digitalProjects);

        return allProjects;
    }

    @Override
    public List<ProjectInfoVO> findDigitalMarketingListByUcDoctorId() {
        // 查询该医生加入的数字营销项目
        List<ActivityManageInfoResponse> joinProjectList = ucUserFacadePlus.getJoinProjectList(UserUtil.getRole(), UserUtil.getUserId());
        List<ActivityManageInfoResponse> digitalMarketingProjectList = joinProjectList.stream().filter(p -> ObjectUtil.equals(ActivityProjectTypeEnum.DIGITAL_MARKETING.getCode(), p.getProjectType()) && ObjectUtil.equals(ActivityProjectStatusEnum.IN_PROGRESS.getValue(), p.getProjectStatus())).collect(Collectors.toList());
        return Optional.ofNullable(digitalMarketingProjectList)
                .orElse(Lists.newArrayList())
                .stream().filter(p -> ObjectUtil.equals(ActivityProjectTypeEnum.DIGITAL_MARKETING.getCode(), p.getProjectType()) && ObjectUtil.equals(ActivityProjectStatusEnum.IN_PROGRESS.getValue(), p.getProjectStatus()))
                .map(p -> ProjectInfoVO.builder()
                        .projectId(p.getProjectId())
                        .projectName(p.getProjectName())
                        .projectCode(p.getProjectCode())
                        .projectType(p.getProjectType())
                        .multipleProjectsFlag(Boolean.FALSE)
                        .startTime(p.getStartTime())
                        .endTime(p.getEndTime())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public OpenVerificationDigitalVO openVerificationDigitalMarketing(String projectCode) throws IOException {
        if (StrUtil.isEmpty(projectCode)) {
            throw new BusinessException(Integer.parseInt(ResultStatus.FAIL.getCode()), "服务异常，请联系管理人员");
        }
        // 首先判断医生是否完成平台认证
        Long ucDoctorId = UserUtil.getUserId();
        Doctor doctor = doctorService.getDoctorByUcId(ucDoctorId);
        if (ObjectUtil.isNull(doctor) || ObjectUtil.notEqual(DoctorRecordStatusEnum.SUCCESS.getValue(), doctor.getRecordStatus())) {
            log.info("当前医生未完成平台认证，ucDoctorId:{}", ucDoctorId);
            throw new BusinessException(Integer.parseInt(ResultStatus.FAIL.getCode()), "您尚未完成平台认证审核，无法使用");
        }
        // 判断医生是否完成临税登记
        TaxStatusResponse taxStatusResponse = financeRemoteApiPlus.selectByUcUserIdAndAgencyId(ucDoctorId, AgencyIdEnum.TONG_LU.getCode());
        if (ObjectUtil.isNull(taxStatusResponse) || ObjectUtil.notEqual(TaxStatusEnum.SUCCESS.getValue(), taxStatusResponse.getTaxStatus())) {
            log.info("当前医生未完成临税登记，ucDoctorId:{}", ucDoctorId);
            throw new BusinessException(Integer.parseInt(ResultStatus.FAIL.getCode()), "您尚未完成临税登记审核，无法使用");
        }
        // 查询一下医生的银行卡信息
        List<BankCardVO> bankcardList = bankCardService.bankcardList(doctor.getId());
        if (CollectionUtil.isEmpty(bankcardList) || bankcardList.stream().allMatch(b -> ObjectUtil.isEmpty(b.getLongNum()))) {
            log.info("当前医生的所有银行卡号为空或不符合规则，ucDoctorId:{}", ucDoctorId);
            throw new BusinessException(Integer.parseInt(ResultStatus.FAIL.getCode()), "您尚未完成临税登记审核，无法使用");
        }
        // 判断医生是否完成三方资料校验
        List<ThirdPartyUserStatusVO> thirdPartyUserStatusList = ucUserFacadePlus.queryUserStatusByPhone(doctor.getPhone());
        if (CollectionUtil.isEmpty(thirdPartyUserStatusList)) {
            log.info("当前医生未完成三方资料校验，即未进行注册，ucDoctorId:{}", ucDoctorId);
            throw new BusinessException(Integer.parseInt(ResultStatus.FAIL.getCode()), "您尚未完成三方资料校验，无法使用");
        }
        // 获取三方资料
        ActivityEnum activityEnum = ActivityEnum.getByCode(projectCode);
        ThirdPartyUserStatusVO thirdPartyUserStatusVO = thirdPartyUserStatusList.stream()
                .filter(t -> isMatchThirdParty(t, activityEnum))
                .findFirst()
                .orElse(null);
        if (ObjectUtil.isNull(thirdPartyUserStatusVO) || ObjectUtil.notEqual(ThirdPartyRegisterExamineEnum.REGISTER_SUCCESS_AND_EXAMINE_SUCCESS.getValue(), thirdPartyUserStatusVO.getUserStatus())) {
            log.info("当前医生未完成三方资料校验，注册/审核失败，ucDoctorId:{}", ucDoctorId);
            throw new BusinessException(Integer.parseInt(ResultStatus.FAIL.getCode()), "您尚未完成三方资料校验，无法使用");
        }
        // 拼接三方免登录URL
        Map<String, String> digitalMarketingProjectUrlMap = objectMapper.readValue(digitalMarketingProjectUrl, new TypeReference<Map<String, String>>() {});
        BuildThirdPartyUrlRequest request = new BuildThirdPartyUrlRequest();
        request.setThirdPartyType(ObjectUtil.equal(ActivityEnum.DM_HEALTHWAY, activityEnum) ? ThirdPartyEnum.HEALTH_WAY.getValue() : ObjectUtil.equal(ActivityEnum.DM_HUIYIDAO, activityEnum) ? ThirdPartyEnum.HUI_YI_DAO.getValue() : null);
        request.setUsername(doctor.getName());
        request.setMobile(doctor.getPhone());
        request.setThirdPartyUrl(digitalMarketingProjectUrlMap.get(projectCode));
        BuildThirdPartyUrlResponse response = thirdPartyFeignPlus.buildThirdPartyUrl(request);
        if (ObjectUtil.isNull(response) || StrUtil.isEmpty(response.getUrl())) {
            log.info("当前医生免登录错误，无法跳转三方平台，request:{}", request);
            if (ObjectUtil.equals(ThirdPartyEnum.HUI_YI_DAO.getValue(), request.getThirdPartyType())) {
                // 慧医道特殊报错（从未分配任务拿不到对应的token，免登录错误）
                throw new BusinessException(Integer.parseInt(ResultStatus.FAIL.getCode()), "您尚未分配项目任务，无法使用");
            }
            throw new BusinessException(Integer.parseInt(ResultStatus.FAIL.getCode()), "您尚未完成三方资料校验，无法使用");
        }
        return OpenVerificationDigitalVO.builder().thirdPartyUrl(response.getUrl()).build();
    }


    /**
     * 校验三方和健康的枚举是否匹配
     *
     * @param vo
     * @param activity
     * @return
     */
    private boolean isMatchThirdParty(ThirdPartyUserStatusVO vo, ActivityEnum activity) {
        if (ObjectUtil.equals(ThirdPartyEnum.HEALTH_WAY.getValue(), vo.getThirdPartyType())) {
            // 三方回调是健康之路，需要匹配我们这边的健康之路的枚举
            return ObjectUtil.equals(ActivityEnum.DM_HEALTHWAY, activity);
        } else if (ObjectUtil.equals(ThirdPartyEnum.HUI_YI_DAO.getValue(), vo.getThirdPartyType())) {
            // 三方回调是慧医道，需要匹配我们这边的慧医道的枚举
            return ObjectUtil.equals(ActivityEnum.DM_HUIYIDAO, activity);
        } else {
            return Boolean.FALSE;
        }
    }


    @Override
    public List<ProjectInfoVO> getProjectInfo(Long ucUserId, Integer role) throws Exception {
        NoticeBoardInfoVO noticeBoardInfo = appNoticeBoardService.getNoticeBoardInfo(NoticeTypeEnum.PROJECT_JOIN.getType(), ucUserId, role);
        List<ActivityManageInfoResponse> joinProjectList = ucUserFacadePlus.getJoinProjectList(role, ucUserId);
        return filterProjectInfoForDigital(joinProjectList, noticeBoardInfo, ucUserId, new ArrayList<>());
    }
}
