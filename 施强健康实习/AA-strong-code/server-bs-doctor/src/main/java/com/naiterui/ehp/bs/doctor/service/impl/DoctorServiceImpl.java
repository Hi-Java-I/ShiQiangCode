package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Page;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.StagingSourceConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.dto.DoctorCooperationStatusDTO;
import com.drstrong.health.common.dto.doctor.ConsultationTimeChangeDTO;
import com.drstrong.health.common.dto.doctor.DrOutpatientInfoListDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.drstrong.health.common.request.DoctorHospitalMappingRequest;
import com.drstrong.health.common.request.DoctorRequest;
import com.drstrong.health.common.utils.*;
import com.drstrong.health.common.utils.DoctorUtil;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;
import com.drstrong.health.common.vo.DrOutpatientSimpleVO;
import com.drstrong.health.common.vo.doctor.CareerPermissionVO;
import com.drstrong.health.common.vo.doctor.DoctorCommonVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalMappingVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalNumberSourceVO;
import com.drstrong.health.cooperation.hospital.model.request.doctor.DoctorListRequest;
import com.drstrong.health.cooperation.hospital.model.response.PageVO;
import com.drstrong.health.cooperation.hospital.model.response.doctor.DoctorHosDepResponse;
import com.drstrong.health.cooperation.hospital.model.response.doctor.DoctorListResponse;
import com.drstrong.health.cooperation.hospital.model.response.hospital.CooperativeHospitalDoctorInformationVO;
import com.drstrong.health.cooperation.hospital.remote.api.CooperationHospitalRemoteApi;
import com.drstrong.health.evaluation.remote.api.EvaluationServiceApi;
import com.drstrong.health.finance.model.request.policy.DoctorPolicyListRequest;
import com.drstrong.health.finance.model.response.policy.DoctorPolicyListResponse;
import com.drstrong.health.order.model.request.DoctorQueryRequest;
import com.drstrong.health.product.model.dto.DictDTO;
import com.drstrong.health.third.party.model.bigdata.request.ServiceDoctorRequest;
import com.drstrong.health.third.party.model.bigdata.response.DaServiceDoctorResponse;
import com.drstrong.health.third.party.model.bigdata.response.DoctorServicePatientResponse;
import com.drstrong.health.third.party.model.letao.response.DoctorServiceResponse;
import com.drstrong.health.third.party.remote.api.bigdata.BigDataRemoteApi;
import com.drstrong.health.third.party.remote.api.letao.DoctorServiceDataRemoteApi;
import com.drstrong.health.user.api.RemarkInfoFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.doctor.*;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.constants.CommonConstantEnum;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.domain.pc.PCNews;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolParam;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolVO;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import com.naiterui.ehp.bp.utils.biz.TitleUtil;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.doctor.bo.AppletsDoctorQueryRequest;
import com.naiterui.ehp.bs.doctor.bo.BsUserDoctorBo;
import com.naiterui.ehp.bs.doctor.bo.EvaluationScoreQueryBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigPageDoctorBO;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.constants.StringConstants;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.domain.*;
import com.naiterui.ehp.bs.doctor.domain.SynthesisedEvaluation.EvaluationScoreInfo;
import com.naiterui.ehp.bs.doctor.dto.DoctorServiceRecordDTO;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoCommonDTO;
import com.naiterui.ehp.bs.doctor.dto.RemindDTO;
import com.naiterui.ehp.bs.doctor.enums.DoctorLevelScoreRangeEnum;
import com.naiterui.ehp.bs.doctor.enums.DrTitleEnum;
import com.naiterui.ehp.bs.doctor.enums.MessageTitleEnum;
import com.naiterui.ehp.bs.doctor.enums.StagingStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.UserTypeEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.CureFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.ICmsFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.PatientFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.CmsFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.handler.PatientNoticeRecordHandler;
import com.naiterui.ehp.bs.doctor.mapper.*;
import com.naiterui.ehp.bs.doctor.remote.pro.CooperationHospitalRemoteService;
import com.naiterui.ehp.bs.doctor.remote.pro.CureRemoteFeignPlus;
import com.naiterui.ehp.bs.doctor.remote.pro.DoctorFacadePlus;
import com.naiterui.ehp.bs.doctor.remote.pro.FinanceRemoteApiPlus;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.request.DoctorReserveSettingRequest;
import com.naiterui.ehp.bs.doctor.request.DoctorUpdateConsultationTimeRequest;
import com.naiterui.ehp.bs.doctor.request.HospitalMappingRequest;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.service.config.DoctorConfigService;
import com.naiterui.ehp.bs.doctor.service.user.IDoctorRecordService;
import com.naiterui.ehp.bs.doctor.service.user.ILicenceService;
import com.naiterui.ehp.bs.doctor.utils.*;
import com.naiterui.ehp.bs.doctor.vo.*;
import com.naiterui.ehp.bs.doctor.vo.record.AuditRecordStagingVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.naiterui.ehp.bp.domain.Licence.DOCTOR_LICENCE_TYPE_IDCARD;
import static java.util.stream.Collectors.toMap;

@Slf4j
@Service
public class DoctorServiceImpl implements IDoctorService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorServiceImpl.class);

    @Autowired
    private ICityDao cityDao;
    @Autowired
    private ILoginDao loginDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IDoctorMybatisService doctorMybatisService;
    @Autowired
    private IPAService paService;
    @Autowired
    private ICityService cityService;
    @Autowired
    private IHospitalDao hospitalDao;
    @Autowired
    private ILoginService loginService;

    @Autowired
    private INoticeInfoDao noticeInfoDao;
    @Autowired
    private IDepartmentDao departmentDao;
    @Autowired
    private ILicenceService licenceService;
    @Autowired
    private INoticeTopicDao noticeTopicDao;

    @Autowired
    private IDoctorRecordService doctorRecordService;
    @Autowired
    private IDrAccountOperateLogDao drAccountOperateLogDao;

    @Autowired
    private INoticeLabelDao noticeLabelDao;
    @Autowired
    private RecomFeginClient recomFeginClient;
    @Autowired
    private PatientFeignClient patientFeignClient;
    @Autowired
    private ITaxAuditDao taxAuditDao;
    @Autowired
    private IPatientDao patientDao;
    @Autowired
    private IPatientMybatisService patientMybatisService;

    @Resource
    private IPatientPersonDao patientPersonDao;

    @Resource
    private DrOutpatientInfoService drOutpatientInfoService;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Resource
    private CureConsultMapper cureConsultMapper;

    @Autowired
    private DrAuthorizeSignService drAuthorizeSignService;

    @Autowired
    private ILoginMybatisService LoginMybatisService;
    @Resource
    private ReDoctorDao reDoctorDao;

    @Autowired
    private IDoctorRecordRelationDao recordRelationDao;

    @Resource
    CooperationHospitalRemoteService cooperationHospitalRemoteService;

    @Resource
    private IDrMessageConsultChargeService iDrMessageConsultChargeService;

    @Resource
    private IHospitalService hospitalService;

    @Resource
    private ConsultStatusMapper consultStatusMapper;

    @Autowired
    private IDoctorRecordRelationDao doctorRecordRelationDao;

    @Resource
    private BsUserDoctorMapper bsUserDoctorMapper;

    @Resource
    private IBsUserInfoDao bsUserInfoDao;

    @Resource
    private DataAnalyMapper dataAnalyMapper;

    @Resource
    private CooperationHospitalRemoteApi cooperationHospitalRemoteApi;

    @Autowired
    private DrBusinessSwitchService drBusinessSwitchService;

    @Autowired
    private EvaluationServiceApi evaluationServiceApi;

    @Autowired
    private CureFeignClient cureFeignClient;

    @Autowired
    private CompareUtil compareUtil;

    @Autowired
    private UserInformationStagingMapper userInformationStagingMapper;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private AuditLogUtil auditLogUtil;

    @Resource
    ICmsFeignClient cmsFeignClient;

    @Value("${push.scheduling.change}")
    private boolean pushSchedulingChange;

    @Value("${no.consultation.time}")
    private String noConsultationTime;

    @Value("${rocketmq.topic.work-order-event-topic}")
    private String workOrderEventTopic;

    @Value("${rocketmq.tag.biz-complete-event-tag}")
    private String bizCompleteEventTag;

    @Resource
    private DoctorServiceDataRemoteApi serviceDataRemoteApi;

    @Resource
    private BigDataRemoteApi bigDataRemoteApi;

    @Resource
    private IDrSynthesisedEvaluationService evaluationService;

    @Resource
    private IDrServiceRecordService recordService;

    @Resource
    private IPatientService patientService;

    @Resource
    private FinanceRemoteApiPlus financeRemoteApiPlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private IMessagePushHistoryDao pushHistoryDao;

    @Resource
    private CureRemoteFeignPlus cureRemoteFeignPlus;

    @Resource
    private ILogService logService;

    @Resource
    private RemarkInfoFacade remarkInfoFacade;

    @Value("${img.file.url}")
    private String prefixUrl;
    @Resource
    private CmsFeignPlus cmsFeightPlus;

    @Resource
    private HospitalDoctorMappingService hospitalDoctorMappingService;

    @Resource
    private PatientNoticeRecordHandler patientNoticeRecordHandler;

    @Resource
    DoctorConfigService doctorConfigService;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private ProductFeignPlus productFeignPlus;

    /**
     * 获取职业名称
     * @param careerType
     * @return
     */
    @Override
    public String getCareer(Integer careerType) {
        String career = DoctorCareerTypeEnum.getDescriptionByValue(careerType);
        if (StrUtil.isNotEmpty(career)) {
            return career;
        }
        return productFeignPlus.getDictByType("DOCTOR_CAREER").stream().filter(s -> s.getDictValue().equals(careerType.toString())).map(DictDTO::getDictName).findFirst().orElse(null);
    }

    /**
     * 用户中心
     * DoctorServiceImpl.getUserCenter()
     *
     * @param doctorId 医生ID
     * @param type
     * @return
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2016年1月13日
     * @since 2.0.0
     */
    @Override
    public UserCenterVO getUserCenter(Long doctorId) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            LOGGER.warn("医生不存在id:" + doctorId);
            throw new BusinessException(ExceptionCodes.DOCTORID_NOT_EXITS);
        }

        // 职称
        Integer titleRecord = null;
        String title = "";
        Integer titleId = doctor.getTitleId();

        titleRecord = UserCenterVO.RECORD_CAN;

        // 认证状态
        Integer status = doctor.getStatus();
        if (status == null) {
            status = Doctor.AUTH_STATUS_UNCOMMITTED;
        }

        // 是否显示"我的积分"入口
        Integer showPoint = UserCenterVO.SHOW_POINT_NO;
        // 头像
        String headerImageUrl = "";
        if (status == Doctor.AUTH_STATUS_SUCCESS) {
            headerImageUrl = ImageUrlUtil.genFilePath(doctor.getHeadUrl());
            showPoint = UserCenterVO.SHOW_POINT_YES;
        }

        // v2.2暂时取消账户相关内容,by gyx
        Integer recordStatus = doctor.getRecordStatus();
        UserCenterVO userCenterVO = new UserCenterVO(doctor.getName(), headerImageUrl, title, doctor.getStatus(), recordStatus);
        userCenterVO.setTitleRecord(titleRecord);
        // 提交过认证资料的医生可以申请备案
        userCenterVO.setRecordable(status == Doctor.AUTH_STATUS_UNCOMMITTED ? UserCenterVO.RECORD_CAN_NOT : UserCenterVO.RECORD_CAN);
        userCenterVO.setIsPublic(doctor.validateLabel(Doctor.DOCTOR_LABEL_PUBLIC) ? Doctor.PUBLIC_STATUS_YES : Doctor.PUBLIC_STATUS_NO);// 阳光化标示
        userCenterVO.setShowPoint(showPoint);
        userCenterVO.setTotalPoint(0);
        if (titleId != null) {
            title = TitleUtil.getTitle(titleId);
            userCenterVO.setTitle(title);
        }
        //职业名称
        userCenterVO.setCareerType(doctor.getCareerType());
        userCenterVO.setCareerName(getCareer(doctor.getCareerType()));
        //userCenterVO.setDoctorTitle(Doctor.AUTH_STATUS_SUCCESS == doctor.getStatus() ? doctor.getName() + "医生云工作室" : "医生云工作室");
        userCenterVO.setDoctorTitle(doctor.getName() + "医生云工作室");
        //医生资料状态
        userCenterVO.setAuthDataStatus(doctor.getAuthDataStatus());
        userCenterVO.setRecordDataStatus(doctor.getRecordDataStatus());

        // =================================end========================

        this.setTaxAuditStatus(doctorId, userCenterVO);

        //科室
        if (null != doctor.getDepartmentId()) {
            Integer departmentId = doctor.getDepartmentId();
            Department department = departmentDao.get(departmentId);
            userCenterVO.setDepartmentName(department.getName());
            userCenterVO.setDepartmentId(department.getId());
        }

        //医院
        if (null != doctor.getHospitalId()) {
            Integer hospitalId = doctor.getHospitalId();
            Hospital hospital = hospitalDao.getHospitalById(hospitalId);
            userCenterVO.setHospitalName(hospital.getName());
            userCenterVO.setHospitalId(hospitalId);
            userCenterVO.setTitleId(doctor.getTitleId());
        }
        //新增返回是否是合作医院字段
        Boolean isCooperationHospital = cooperationHospitalRemoteService.checkIsCooperationHospital(userCenterVO.getHospitalId(), userCenterVO.getDepartmentId());
        userCenterVO.setCooperativeHospitalMark(isCooperationHospital);

        // 新增返回pracType字段
        userCenterVO.setPracType(doctor.getPracType());

        //设置出诊时间
        userCenterVO.setConsultationTime(DoctorUtil.getConsultationTimeByFlag(doctor.getRegisterFlag(), doctor.getConsultationTime()));

        //锦旗开关  满意度评价开关  key: pennant  evaluation
        Map<String, Integer> switchStatus = drBusinessSwitchService.getEvaluationAndPennantSwitchStatus(doctor.getUcUserId());
        userCenterVO.setEvaluationFlag(switchStatus.get("evaluation"));
        userCenterVO.setPennantFlag(switchStatus.get("pennant"));

        // 如果开关为打开时 需要统计锦旗总数
        if (DoctorConstants.DR_BUSINESS_PENNANT_DEFAULT == userCenterVO.getPennantFlag()) {
            CommonResponse<Integer> response = evaluationServiceApi.getDoctorTotalPennantRewardRecord(doctor.getUcUserId());
            if (response.isSuccess()) {
                userCenterVO.setPennantTotalNum(response.getData());
            }
        }
        // 处理医生医院名称的显示
        Pair<Integer, String> typeNamePair = doctorConfigService.buildDoctorHospitalName(doctor.getCommonConfigItem(), doctor.getId(), userCenterVO.getHospitalName());
        userCenterVO.setHospitalDisplayType(typeNamePair.getKey());
        userCenterVO.setHospitalDisplayName(typeNamePair.getValue());
        if (Objects.nonNull(doctor.getCareerType()) && !doctor.getCareerType().equals(DoctorCareerTypeEnum.DOCTOR.getValue())) {
            userCenterVO.setHospitalDisplayType(1);
        }
        return userCenterVO;
    }

    /**
     * 设置缴税实名认证相关状态
     */
    private void setTaxAuditStatus(Long doctorId, UserCenterVO userCenterVO) throws BusinessException {
        TaxCertificationAudit taxAudit = taxAuditDao.getTaxAudit(doctorId);

        Integer consentShow = UserCenterVO.SHOW_CONSENT_YES;
        // 审核状态
        if (taxAudit != null) {
            userCenterVO.setTaxStatus(taxAudit.getAuditStatus());
            // 是否已同意
            if (taxAudit.getInformedConsent() == UserCenterVO.SHOW_CONSENT_YES) {
                consentShow = UserCenterVO.SHOW_CONSENT_NO;
            }
        } else {
            userCenterVO.setTaxStatus(TaxCertificationAudit.NOT_APPLY);
        }

        // 银川已备案医生
        if (consentShow == UserCenterVO.SHOW_CONSENT_YES) {
            RecordHospitalVO doctorRecordHospital = doctorRecordService.getDoctorRecordHospital(doctorId);
            if (!PCNews.HOSPITAL_TYPE_YINCHUAN.equals(doctorRecordHospital.getId())) {
                consentShow = UserCenterVO.SHOW_CONSENT_NO;
            }
        }
        userCenterVO.setIsConsentShow(consentShow);

        // 身份证信息是否缺失
        Licence licence = licenceService.getLicenceByType(doctorId, Licence.DOCTOR_LICENCE_TYPE_IDCARD);
        if (licence == null || licence.getNumber() == null || licence.getUrl() == null || !licence.getUrl().contains(",")) {
            userCenterVO.setIdCardStatus(UserCenterVO.ID_CARD_NOT);
        } else {
            userCenterVO.setIdCardStatus(UserCenterVO.ID_CARD_YES);
        }

    }

    @Override
    public DoctorVO getDoctor(Long doctorId, boolean stagingFlag) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            LOGGER.warn("医生ID不存在 id=" + doctorId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        //是否存在暂存中数据
        if (stagingFlag && AuthDataStatusEnum.TO_BE_REVIEWED.getValue().equals(doctor.getAuthDataStatus())) {
            UserInformationStaging staging = userInformationStagingMapper.selectByUserIdAndUserTypeAndStagingStatus(doctor.getUcUserId(), UserTypeEnum.DOCTOR.getCode(), StagingSourceConstant.SOURCE_DOCTOR_AUTH, StagingStatusEnum.STAGING.getValue());
            if (staging != null) {
                AuditRecordStagingVO auditRecordStagingVO = JSONUtil.toBean(staging.getStagingContent(), AuditRecordStagingVO.class);
                return auditRecordStagingVO.getDoctorVO();
            }
        }

        DoctorVO doctorVO = new DoctorVO();
        doctorVO.setDoctorId(doctorId);
        doctorVO.setName(doctor.getName());
        doctorVO.setPhone(doctor.getEncryptMobile());
        doctorVO.setAccountStatus(doctor.getAccountStatus());
        doctorVO.setHeadUrl(prefixUrl + doctor.getHeadUrl());
        List<DoctorRemarkVO> remarkVOS = remarkInfoFacade.getDoctorRemarkInfoList(Lists.newArrayList(doctor.getUcUserId())).getData();
        if (CollectionUtil.isNotEmpty(remarkVOS)) {
            doctorVO.setSynergyRemark(remarkVOS.iterator().next().getBeRemarkContent());
        }
        //设置职业
        doctorVO.setCareerType(doctor.getCareerType());
        doctorVO.setCareerName(getCareer(doctor.getCareerType()));

        // 设置职称.
        if (doctor.getTitleId() != null) {
            String title = TitleUtil.getTitle(doctor.getTitleId());
            doctorVO.setTitle(title);
            doctorVO.setTitleId(doctor.getTitleId());
        }

        // 设置性别
        if (doctor.getGender() != null) {
            String gender = CommonConstantEnum.GENDER_FEMALE.getId().equals(doctor.getGender()) ? CommonConstantEnum.GENDER_FEMALE.getName()
                    : CommonConstantEnum.GENDER_MALE.getName();
            doctorVO.setGender(gender);
        }

        // 设置科室
        if (doctor.getDepartmentId() != null) {
            String department = "";
            if (doctor.getDepartmentId() == 0) {
                department = doctor.getCustomDepartment();
            } else {
                Department departmentObj = departmentDao.get(doctor.getDepartmentId());
                if (departmentObj != null) {
                    department = departmentObj.getName();
                }
            }
            doctorVO.setDepartment(department);
            doctorVO.setDepartmentId(doctor.getDepartmentId());
        }

        // 设置医院
        if (doctor.getHospitalId() != null) {
            String hospital = null;
            // 自定义医院
            if (doctor.getHospitalId().equals(0)) {
                hospital = doctor.getHospitalName();
            } else {
                Hospital hospitalObj = hospitalDao.get(doctor.getHospitalId());
                if (hospitalObj != null) {
                    hospital = hospitalObj.getName();
                }
            }
            doctorVO.setHospitalId(doctor.getHospitalId());
            doctorVO.setHospital(hospital);
        }

        doctorVO.setCityId(doctor.getCityId());
        doctorVO.setExpertise(doctor.getExpertise());
        doctorVO.setIntroduction(doctor.getIntroduction());
        doctorVO.setNotice(doctor.getNotice());
        doctorVO.setConsultationTime(doctor.getConsultationTime());

        Integer status = doctor.getStatus();
        doctorVO.setStatus(status);
        doctorVO.setRecordStatus(doctor.getRecordStatus());

        // 医生 个人信息查询 添加认证不通过原因 、审核中描述 change by Gaoll 2016年2月29日
        String authDesc = "";
        if (Doctor.AUTH_STATUS_REJECTED == status) {
            DrAccountOperateLog lastRejected = drAccountOperateLogDao.getLastRejected(doctorId);
            if (null != lastRejected) {
                authDesc = ConfigUtil.getString("doctor.auth.fail.content") + lastRejected.getReason();
            }
        } else if (Doctor.AUTH_STATUS_AGAIN == doctor.getStatus() || Doctor.AUTH_STATUS_AUDITING == doctor.getStatus()) {
            authDesc = ConfigUtil.getString("doctor.auth.content");
        }
        doctorVO.setFailReason(authDesc);
        if (status == Doctor.AUTH_STATUS_SUCCESS) {
            doctorVO.setUploadStatus(DoctorVO.DOCTOR_LICENCE_STATUS_EXIST);
        } else {
            Map<Integer, LicenceVO> licences = licenceService.getLicencesByType(doctorId, Licence.DOCTOR_LICENCE_TYPE_AVATAR,
                    Licence.DOCTOR_LICENCE_TYPE_EMCARD,
                    Licence.DOCTOR_LICENCE_TYPE_MEDICAL);

            // 个人照片
            LicenceVO avatar = licences.get(Licence.DOCTOR_LICENCE_TYPE_AVATAR);
            String avatarUrl = avatar != null && !avatar.getUrls().isEmpty() ? avatar.getUrls().get(0) : null;

            // 工作证
            LicenceVO emCard = licences.get(Licence.DOCTOR_LICENCE_TYPE_EMCARD);
            String emCardUrl = null;
            if (emCard != null && (emCard.getUrls() != null)) {
                emCardUrl = emCard.getUrls().get(0);
            }

            // 职业资格证
            MedicalLicenseVO medicalLicense = (MedicalLicenseVO) licences.get(Licence.DOCTOR_LICENCE_TYPE_MEDICAL);
            if (StringUtils.isNoneBlank(avatarUrl, emCardUrl) && medicalLicense != null && medicalLicense.validateFileNum()) {
                doctorVO.setUploadStatus(DoctorVO.DOCTOR_LICENCE_STATUS_EXIST);
            } else {
                doctorVO.setUploadStatus(DoctorVO.DOCTOR_LICENCE_STATUS_NOTEXIST);
            }
        }

        // 处理医生医院名称的显示
        Pair<Integer, String> typeNamePair = doctorConfigService.buildDoctorHospitalName(doctor.getCommonConfigItem(), doctor.getId(), doctorVO.getHospital());
        doctorVO.setHospitalDisplayType(typeNamePair.getKey());
        doctorVO.setHospitalDisplayName(typeNamePair.getValue());
        if (Objects.nonNull(doctor.getCareerType()) && !doctor.getCareerType().equals(DoctorCareerTypeEnum.DOCTOR.getValue())) {
            doctorVO.setHospitalDisplayType(1);
        }
        return doctorVO;
    }

    @Override
    public void saveDoctor(DoctorParaRequestVO doctorParaRequestVO, String verifyCode, String password,
                           Integer delType) throws BusinessException {

        Long doctorId = doctorParaRequestVO.getDoctorId();
        Doctor doctorDB = doctorMapper.selectById(doctorId);
//        Doctor doctorDB = doctorDao.get(doctorId);
        if (doctorDB == null) {
            LOGGER.warn("医生ID不存在 id:{}", doctorId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        if (null == doctorDB.getUcUserId()) {
            LOGGER.warn("医生用户中心ID不存在 id:{}", doctorId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        // 手机号
        if (!StringUtils.isEmpty(doctorParaRequestVO.getPhone())) {
            if (StringUtils.isEmpty(verifyCode)) {
                LOGGER.warn("短信验证码不能为空");
                throw new BusinessException(ExceptionCodes.SMS_PHONE_NULL);
            }

            String phoneNum = doctorParaRequestVO.getPhone();
            String redisKey = PropertyValueConstants.PHONE_MODIFY_PHONE_KEY + phoneNum;
            try {
                String cacheVerifyCode = (String) RedisUtils.get(redisKey);
                if (!verifyCode.trim().equalsIgnoreCase(cacheVerifyCode)) {
                    if (loginService.validUserOperator(redisKey)) {
                        throw new BusinessException(ExceptionCodes.SMS_PHONE_VALID_ERROR);
                    }
                    LOGGER.error("医生修改手机号时验证码错误,phoneNum=" + phoneNum + ",输入验证码为:" + verifyCode + ",缓存中验证码为:" + cacheVerifyCode);
                    throw new BusinessException(ExceptionCodes.SMS_PHONE_VALID_ERROR);
                }
            } catch (Exception e) {
                LOGGER.error("从redis获取注册医生验证码失败,phoneNum={}", phoneNum, e);
                throw new BusinessException(ExceptionCodes.SMS_PHONE_VALID_ERROR);
            }

            Login login = loginDao.get(doctorDB.getUserId());
            if (login == null) {
                LOGGER.warn("医生ID不存在 id={}", doctorId);
                throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
            }

            if (!MD5.md5(password.trim() + login.getSalt()).equals(login.getPassword())) {
                LOGGER.warn("密码不正确 doctorId:{}", doctorId);
                throw new BusinessException(ExceptionCodes.LOGIN_MODIFY_PWD_FAIL);
            }

            String phone = doctorParaRequestVO.getPhone();

            boolean exist = LoginMybatisService.findCountByPhoneNum(phoneNum);
//            boolean exist = loginDao.findCountByPhoneNum(phoneNum);
            if (exist) {
                throw new BusinessException(ExceptionCodes.REGIST_EXSIT);
            }

            Result<Void> result = ucUserFacade.handleChangeMobile(doctorDB.getUcUserId(), phone, false);
            if (Boolean.FALSE.equals(result.isSuccess())) {
                throw new BusinessException(Integer.parseInt(result.getCode()), result.getMsg());
            }

            // 修改电子签名预留手机号
            if (!doctorDB.getPhone().equals(phone) && Doctor.RECORD_STATUS_SUCCESS == doctorDB.getRecordStatus()) {
                recomFeginClient.esignPhoneModify(doctorId, phone);
            }

            doctorDB.setPhone(phone);
            login.setPhoneNum(phone);
            login.setToken(null);
            login.setChangedAt(new Date());
            LoginMybatisService.updateById(login);
//            loginDao.update(login);
            RedisUtils.delete(redisKey);
        }

        // 处理医生必填信息
        handleBaseInfo(doctorParaRequestVO, doctorDB, delType);

        // 添加变更时间
        doctorDB.setChangedAt(new Date());

        // 修改公告时间（只有公告修改了才新增时间）
        if (doctorParaRequestVO.getNoticeModifyFlag() > 0) {
            doctorDB.setNoticeChangedTime(new Date());
            // 发生mq 生成患者通知
            patientNoticeRecordHandler.patientNoticeRecordDoctorNotice(doctorDB);
        }

        doctorMapper.updateById(doctorDB);
//        doctorDao.update(doctorDB);
        // JIRA 5148 注册修改医院信息时 修改缓存
        if (null != doctorDB.getHospitalId()) {
            // 将医生所在城市修改后加入到缓存
            // 根据医生id 去拿key的名字
            String doctorAreaKey = PropertyValueConstants.getDoctorAreaCache(doctorId);
            Integer cityId = this.getDoctorAreaId(doctorDB);
            // 修改医生所在区域缓存
            RedisUtils.set(doctorAreaKey, cityId, PropertyValueConstants.DOCTOR_AREA_EXPIRE);
        }

    }

    /**
     * 处理医生必填信息
     * DoctorServiceImpl.handleBaseInfo()
     *
     * @param doctorParaRequestVO 参数实体对象
     * @param doctorDB            待存储对象
     * @param delType
     * @throws BusinessException
     * @Date 2016年3月6日
     * @since 2.2.0
     */
    private void handleBaseInfo(DoctorParaRequestVO doctorParaRequestVO, Doctor doctorDB, Integer delType) throws BusinessException {

        // 姓名
        if (!StringUtils.isEmpty(doctorParaRequestVO.getName())) {
            if (doctorDB.getStatus() != null && Doctor.AUTH_STATUS_SUCCESS == doctorDB.getStatus()) {
                LOGGER.warn("用户已认证，不允许修改姓名doctorId=" + doctorParaRequestVO.getDoctorId());
                throw new BusinessException(ExceptionCodes.DOCTOR_INFO_MODIFY_DENIED);
            }
            // 2.2.0需求：医生姓名只允许 中文、英文大小写、数字、英文句号(.)
            boolean nameVerify = LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_REALNAME, doctorParaRequestVO.getName());
            if (!nameVerify) {
                LOGGER.error("doctor login regist ERROR ; name length not allowed : name {}", doctorParaRequestVO.getName());
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }
            if (!doctorParaRequestVO.getName().trim().matches(NameUtils.VALIDATE_REGEX_NAME)) {
                LOGGER.error("handleBaseInfo ERROR ; name format not allowed : name {}", doctorParaRequestVO.getName());
                throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
            }
            doctorDB.setName(doctorParaRequestVO.getName().trim());
        }
        // 性别
        if (null != doctorParaRequestVO.getGender()) {
            doctorDB.setGender(doctorParaRequestVO.getGender());
        }
        // 职称
        if (null != doctorParaRequestVO.getTitleId()) {
            doctorDB.setTitleId(doctorParaRequestVO.getTitleId());
        }
        // 科室
        if (null != doctorParaRequestVO.getDepartmentId()) {
            doctorDB.setDepartmentId(doctorParaRequestVO.getDepartmentId());
            if (doctorParaRequestVO.getDepartmentId() == 0) {
                // 2.2.0需求：自定义科室，中英文，常用符号，长度20
                if (!doctorParaRequestVO.getCustomDepartment().trim().matches(NameUtils.VALIDATE_REGEX_DEPARTMENT)) {
                    LOGGER.error(" handleBaseInfo ERROR ; customDepartment format not allowed : customDepartment {}",
                            doctorParaRequestVO.getCustomDepartment());
                    throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
                }
                doctorDB.setCustomDepartment(doctorParaRequestVO.getCustomDepartment());
            }
        }
        // 医院
        if (null != doctorParaRequestVO.getHospitalId()) {
            if (doctorParaRequestVO.getHospitalId().equals(0)) {
                if (null == doctorParaRequestVO.getCityId() || doctorParaRequestVO.getCityId() == 0
                        || StringUtils.isBlank(doctorParaRequestVO.getHospitalName())) {
                    LOGGER.warn("城市ID或医院名称为空 doctoId=" + doctorParaRequestVO.getDoctorId() + ",cityId=" + doctorParaRequestVO.getCityId()
                            + ",hospitalName=" + doctorParaRequestVO.getHospitalName());
                    throw new BusinessException(ExceptionCodes.PARAM_ERROR);
                }
                // 2.2.0需求：自定义医院，中英文，常用符号，长度40
                if (!doctorParaRequestVO.getHospitalName().trim().matches(NameUtils.VALIDATE_REGEX_HOSIPITAL)) {
                    LOGGER.error(" handleBaseInfo ERROR ; hospitalName format not allowed : hospitalName {}", doctorParaRequestVO.getHospitalName());
                    throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
                }
                doctorDB.sethospitalName(doctorParaRequestVO.getHospitalName());
                doctorDB.setCityId(doctorParaRequestVO.getCityId());
                doctorDB.setHospitalId(doctorParaRequestVO.getHospitalId());
            } else {
                Hospital hospital = hospitalDao.get(doctorParaRequestVO.getHospitalId());
                if (hospital != null) {

                    // 城市信息编辑保存，联动业务区域调整 change by Gaoll 2016-06-02
                    City hospitalCity = cityDao.get(hospital.getCityId());
                    if (null != hospitalCity) {

                        // 县级城市处理使用其上级ID，非县级城市使用该城市ID
                        Integer targetCityId = City.TYPE_REGI0N == hospitalCity.getType() ? hospitalCity.getParentId() : hospitalCity.getId();

                        doctorDB.setCityId(targetCityId);
                    }
                }
                doctorDB.setHospitalId(doctorParaRequestVO.getHospitalId());
            }
        }

        // 专长
        if (StringUtils.isNotBlank(doctorParaRequestVO.getExpertise())) {
            String expertise = this.handleBlank(doctorParaRequestVO.getExpertise());
            if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_EXPERTISE, expertise)) {
                LOGGER.error("saveDoctor ERROR ; expertise length not allowed : expertise {}", expertise);
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }
            doctorDB.setExpertise(expertise);
        }

        // 简介
        if (StringUtils.isNotBlank(doctorParaRequestVO.getIntroduction())) {
            String dntroduction = this.handleBlank(doctorParaRequestVO.getIntroduction());
            if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_INTRODUCTION, dntroduction)) {
                LOGGER.error("saveDoctor ERROR ; dntroduction length not allowed : dntroduction {}", dntroduction);
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }
            doctorDB.setIntroduction(dntroduction);
        }
        // 个人公告
        if (StringUtils.isNotBlank(doctorParaRequestVO.getNotice())) {
            String notice = this.handleBlank(doctorParaRequestVO.getNotice());
            if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_INTRODUCTION, notice)) {
                LOGGER.error("saveDoctor ERROR ; notice length not allowed : notice {}", notice);
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }
            if (!Objects.equals(notice, doctorDB.getNotice())) {
                // 公告有修改  不一致时  才设置值更新
                doctorDB.setNotice(notice);
                doctorParaRequestVO.setNoticeModifyFlag(YesNoEnum.YES.getValue());
            }
        }

        //出诊时间
        if (StringUtils.isNotBlank(doctorParaRequestVO.getConsultationTime())) {
            doctorDB.setConsultationTime(doctorParaRequestVO.getConsultationTime());
        }

        //医生排班或者公告发生改变的话通知患者
        if (StringUtils.isNotBlank(doctorParaRequestVO.getNotice()) || StringUtils.isNotBlank(doctorParaRequestVO.getConsultationTime())) {
            //批量查询患者id
            List<Integer> patientIdInt = patientPersonDao.getPatientId(doctorDB.getId());
            List<Long> patientIds = JSONArray.parseArray(patientIdInt.toString(), Long.class);
            //查询医院
            if (doctorDB.getHospitalId() != null) {
                Hospital hospital = hospitalDao.get(doctorDB.getHospitalId());
                doctorDB.sethospitalName(hospital.getName());
            }
            if (!CollectionUtils.isEmpty(patientIds)) {
                List<Patient> allPatientByIds = patientMybatisService.selectList(patientIds);
//                List<Patient> allPatientByIds = patientDao.findAllPatientByIds(patientIds);
                Map<Long, String> collect = new HashMap<>(allPatientByIds.size());
                allPatientByIds.forEach(e -> {
                    String name = e.getName() != null ? e.getName() : e.getNickName();
                    name = name != null ? name : "患者";
                    collect.put(e.getId(), name);
                });
                for (Long patientId : patientIds) {
                    //通知患者
                    sendMes(patientId, doctorDB, collect);
                }
            }
            ;
        }
        // 根据删除类型,清除擅长或者个人简介或个人公告或出诊时间
        if (delType != null) {
            if (delType == PropertyValueConstants.DOCTOR_DEL_TYPE_EXPERTISE) {
                doctorDB.setExpertise("");
            } else if (delType == PropertyValueConstants.DOCTOR_DEL_TYPE_INTRODUCTION) {
                doctorDB.setIntroduction("");
            } else if (delType == PropertyValueConstants.DOCTOR_DEL_TYPE_NOTICE) {
                doctorDB.setNotice("");
            } else if (delType == PropertyValueConstants.DOCTOR_DEL_TYPE_CONSULATION_TIME) {
                doctorDB.setConsultationTime("");
            }
        }
    }

    /**
     * 发送医生消息到患者端
     *
     * @param patientId
     * @param doctorDB
     * @param allPatientByIds
     */
    private void sendMes(Long patientId, Doctor doctorDB, Map<Long, String> allPatientByIds) {
        Map<String, Object> paramMap = new HashMap<>(16);
        //患者Id
        paramMap.put("patientId", patientId);
        //医生id
        paramMap.put("doctorId", doctorDB.getId());
        paramMap.put("doctorUserId", doctorDB.getUcUserId());
        paramMap.put("userName", allPatientByIds.get(patientId));
        paramMap.put("hospitalName", doctorDB.getHospitalName());
        try {
            patientFeignClient.patientPush(PatientFeignClient.PATIENT_PUSH_PLATFORMID, PatientFeignClient.DOCTOR_DETAIL,
                    JSON.toJSONString(paramMap));
            log.info("医生消息变更成功，医生信息{}", doctorDB);
        } catch (Exception e) {
            log.error("医生消息变更失败，医生信息{}", doctorDB);
        }

    }

    @Override
    public DoctorAuthVO getDoctorAuthByDoctorId(Long doctorId, boolean stagingFlag) throws BusinessException {

        DoctorAuthVO auth = new DoctorAuthVO();
        auth.setDoctorId(doctorId);
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            LOGGER.warn("医生ID不存在 id=" + doctorId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        //是否存在暂存中数据
        if (stagingFlag && AuthDataStatusEnum.TO_BE_REVIEWED.getValue().equals(doctor.getAuthDataStatus())) {
            UserInformationStaging staging = userInformationStagingMapper.selectByUserIdAndUserTypeAndStagingStatus(doctor.getUcUserId(), UserTypeEnum.DOCTOR.getCode(), StagingSourceConstant.SOURCE_DOCTOR_AUTH, StagingStatusEnum.STAGING.getValue());
            if (staging != null) {
                AuditRecordStagingVO auditRecordStagingVO = JSONUtil.toBean(staging.getStagingContent(), AuditRecordStagingVO.class);
                if (auditRecordStagingVO.getDoctorAuthVO() != null) {
                    return auditRecordStagingVO.getDoctorAuthVO();
                }
            }
        }

        // 姓名
        auth.setName(doctor.getName());

        // 设置职称
        if (doctor.getTitleId() != null) {
            String title = TitleUtil.getTitle(doctor.getTitleId());
            auth.setTitle(title);
        }

        // 设置科室
        if (doctor.getDepartmentId() != null) {
            String department = "";
            if (doctor.getDepartmentId() == 0) {
                department = doctor.getCustomDepartment();
            } else {
                Department departmentObj = departmentDao.get(doctor.getDepartmentId());
                if (departmentObj != null) {
                    department = departmentObj.getName();
                }
            }
            auth.setDepartment(department);
        }

        auth.setStatus(doctor.getStatus());
        auth.setRecordStatus(doctor.getRecordStatus());

        Map<Integer, LicenceVO> licences = licenceService.getLicencesByType(doctorId, Licence.DOCTOR_LICENCE_TYPE_AVATAR,
                Licence.DOCTOR_LICENCE_TYPE_EMCARD,
                Licence.DOCTOR_LICENCE_TYPE_MEDICAL, Licence.DOCTOR_LICENCE_TYPE_IDCARD);

        // 个人照片
        LicenceVO avatar = licences.get(Licence.DOCTOR_LICENCE_TYPE_AVATAR);
        auth.setAvatar(avatar != null && !avatar.getUrls().isEmpty() ? avatar.getUrls().get(0) : null);

        // 工作证
        LicenceVO emCard = licences.get(Licence.DOCTOR_LICENCE_TYPE_EMCARD);
        String emCardUrl = null;
        if (emCard != null && (emCard.getUrls() != null)) {
            emCardUrl = emCard.getUrls().get(0);
        }
        auth.setEmcard(emCardUrl);

        // 职业资格证
        MedicalLicenseVO medicalLicense = (MedicalLicenseVO) licences.get(Licence.DOCTOR_LICENCE_TYPE_MEDICAL);
        auth.setMedicalLicense(medicalLicense);

        //身份证信息
        LicenceVO idCardVO = licences.get(DOCTOR_LICENCE_TYPE_IDCARD);
        if (idCardVO != null) {
            auth.setIdCard((IdCardVO) idCardVO);
        }

        // 资质图片上传状态(0:未上传,1:已上传)
        // http://jira.dev.naiterui.com/browse/DBYZ-2512 要求只有上传了3张才显示已上传
        // V2.9.0,改版后，图片、工作证、职业资格证图片资料完全上传才为已上传。（职业资格证，新版一张图，旧版两张图） Amber 2017-08-01

        Integer status = doctor.getStatus();
        // 认证失败，需要添加失败原因
        if (status == Doctor.AUTH_STATUS_REJECTED) {
            DrAccountOperateLog lastRejected = drAccountOperateLogDao.getLastRejected(doctorId);
            if (lastRejected != null) {
                auth.setFailReason(lastRejected.getReason());
            }
        }

        // 如果已经认证通过，那么就任务资料已经全部上传
        if (status == Doctor.AUTH_STATUS_SUCCESS) {

            auth.setUploadStatus(DoctorVO.DOCTOR_LICENCE_STATUS_EXIST);

        } else if (StringUtils.isNotBlank(auth.getAvatar()) && StringUtils.isNotBlank(auth.getEmcard())
                && medicalLicense != null && medicalLicense.validateFileNum()) {

            auth.setUploadStatus(DoctorVO.DOCTOR_LICENCE_STATUS_EXIST);

        } else {

            auth.setUploadStatus(DoctorVO.DOCTOR_LICENCE_STATUS_NOTEXIST);
        }

        return auth;
    }

    @Override
    public Doctor getDoctorById(Long doctorId) {
        return doctorMapper.selectById(doctorId);
//        return doctorDao.get(doctorId);
    }

    @Override
    public Doctor findDoctorByUserId(Long userId) {
        return doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUserId, userId));
//        return doctorDao.getDoctorByUserId(userId);
    }

    @Override
    public Doctor getDoctorByPhone(String phoneNum) {
        return doctorMapper.getDoctorByPhone(phoneNum);
//        return doctorDao.getDoctorByPhone(phoneNum);
    }


    /*
     * 医生端2.0,新注册用户、老用户新版本首登，初始化公告信息
     * IDoctorService.getNewDoctorNotice()
     */
    @Override
    @Transactional
    public void getNewDoctorNotice(Long doctorId, Integer initType) throws Exception {

        if (initType == 1) {
            // 初始化注册成功提示语，出发时机调整为首次登陆大白
            paService.savePaWithNotice(doctorId, null, PropertyValueConstants.TEMPLATE_TYPE_REGIST, null);
        }
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        Date beginTime = doctor.getCreatedAt();
        List<NoticeInfo> noticeList = noticeInfoDao.getUserNotice(beginTime);
        // 2.13新增
        // 发送消息中间实体
        List<NoticeInfo> nList = new ArrayList<>();
        if (noticeList.size() > 0) {
            for (NoticeInfo noticeInfo : noticeList) {
                if (!noticeInfo.getIsLabel()) {
                    NoticeInfo info = new NoticeInfo();
                    BeanUtils.copyProperties(noticeInfo, info);
                    nList.add(info);
                } else {
                    // 判断该医生是否符合该标签
                    List<Long> ids = noticeLabelDao.getLabelIds(noticeInfo.getId());
                    if (ids.size() > 0) {
                        NoticeInfo info = new NoticeInfo();
                        // 根据医生id及bannerI判断 该医生是否包含此标签
                        Boolean result = CmsServiceUtil.drContainLabelId(doctorId, ids);
                        if (result) {
                            BeanUtils.copyProperties(noticeInfo, info);
                            nList.add(info);
                        }

                    }

                }
            }
        }
        Map<Long, NoticeTopic> topicMap = noticeTopicDao.getTopicMap();
        // 系统公告-单人-推送
        if (null != nList && !nList.isEmpty()) {
            for (NoticeInfo noticeInfo : nList) {
                IMnoticeUtil.singleTopicNotice(doctorId, topicMap.get(noticeInfo.getTopicId()), noticeInfo.getTitle());
            }
        }
    }

    @Override
    public void saveDoctorBase(DoctorParaRequestVO doctorParaRequestVO) throws BusinessException {
        Long doctorId = doctorParaRequestVO.getDoctorId();
        Doctor doctorDB = doctorMapper.selectById(doctorId);
        if (!doctorDB.getCareerType().equals(doctorParaRequestVO.getCareerType())) {
            //更改职业类型
            doctorDB.setCareerType(doctorParaRequestVO.getCareerType());
            //重置审核状态
            doctorDB.setRecordStatus(0);
            doctorDB.setRecordStatus(0);
        }
        if (doctorDB == null) {
            LOGGER.error("saveDoctorBase 医生ID不存在 id={}", doctorId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        //操作留痕
        AuditRecordLogs auditRecordLogs = new AuditRecordLogs();
        auditRecordLogs.setDoctorId(doctorDB.getId());
        auditRecordLogs.setAuditType(AuditTypeEnum.AUTH.getCode());
        auditRecordLogs.setCreatedBy(doctorDB.getId().toString());
        auditRecordLogs.setChangedBy(doctorDB.getId().toString());

        // 判断是否认证和备案均通过
        if (Doctor.AUTH_STATUS_SUCCESS == doctorDB.getStatus() && Doctor.RECORD_STATUS_SUCCESS == doctorDB.getRecordStatus()) {
            DoctorVO doctorVO = this.getDoctor(doctorParaRequestVO.getDoctorId(), false);
            //处理性别
            Integer gender = CommonConstantEnum.GENDER_FEMALE.getId().equals(doctorParaRequestVO.getGender()) ? CommonConstantEnum.GENDER_FEMALE.getId() : CommonConstantEnum.GENDER_MALE.getId();
            doctorVO.setGender(gender.toString());

            //信息变更获取
            CompareResult compareResult = compareUtil.compareObject(doctorParaRequestVO, doctorVO, DoctorVO.class);

            //处理科室名称
            DoctorVO data = (DoctorVO) compareResult.getData();
            Department departmentObj = departmentDao.get(data.getDepartmentId());
            data.setDepartment(departmentObj.getName());
            //处理医院名称
            Hospital hospitalObj = hospitalDao.get(data.getHospitalId());
            data.setHospital(hospitalObj.getName());
            //处理职称名称
            data.setTitle(TitleUtil.getTitle(data.getTitleId()));
            //处理性别
            data.setGender(CommonConstantEnum.GENDER_FEMALE.getId().equals(data.getGender()) ? CommonConstantEnum.GENDER_FEMALE.getName() : CommonConstantEnum.GENDER_MALE.getName());

            //暂存信息
            AuditRecordStagingVO auditRecordStagingVO = new AuditRecordStagingVO();
            auditRecordStagingVO.setDoctorVO(data);
            auditRecordStagingVO.setDataList(compareResult.getDataList());

            UserInformationStaging staging = userInformationStagingMapper.selectByUserIdAndUserTypeAndStagingStatus(doctorDB.getUcUserId(), UserTypeEnum.DOCTOR.getCode(), StagingSourceConstant.SOURCE_DOCTOR_AUTH, StagingStatusEnum.STAGING.getValue());
            if (staging != null) {
                AuditRecordStagingVO auditRecordStaging = JSONUtil.toBean(staging.getStagingContent(), AuditRecordStagingVO.class);
                auditRecordStaging.setDoctorVO(data);
                auditRecordStaging.setDataList(compareResult.getDataList());
                staging.setStagingContent(JSONUtil.toJsonStr(auditRecordStaging));
                staging.setChangedAt(LocalDateTimeUtil.now());
                userInformationStagingMapper.updateById(staging);
            } else {
                UserInformationStaging informationStaging = UserInformationStaging.builder()
                        .ucUserId(doctorDB.getUcUserId())
                        .userType(UserTypeEnum.DOCTOR.getCode())
                        .source(StagingSourceConstant.SOURCE_DOCTOR_AUTH)
                        .stagingContent(JSONUtil.toJsonStr(auditRecordStagingVO))
                        .stagingStatus(StagingStatusEnum.STAGING.getValue())
                        .createdBy(doctorDB.getId().toString())
                        .changedBy(doctorDB.getId().toString())
                        .build();
                userInformationStagingMapper.insert(informationStaging);
            }

            //更新资料状态
            doctorDB.setAuthDataStatus(AuthDataStatusEnum.TO_BE_REVIEWED.getValue());
            doctorMapper.updateById(doctorDB);
            //操作留痕
            auditRecordLogs.setAuditStatus(AuditStatusEnum.DATA_SUBMIT.getCode());
            auditLogUtil.sendAuditLog(auditRecordLogs, doctorDB);
            return;
        }

        int authStatus = doctorDB.getStatus();

        // 资料未提交、审核不通过（可编辑）
        if (Doctor.AUTH_STATUS_UNCOMMITTED != authStatus && Doctor.AUTH_STATUS_REJECTED != authStatus) {
            LOGGER.error("saveDoctorBase ERROR ; doctor audit status not allowed : doctorId {}", doctorId);
            throw new BusinessException(ExceptionCodes.FAILED, "未备案前，暂不能修改认证信息");
        }

        handleBaseInfo(doctorParaRequestVO, doctorDB, null);

        doctorDB.setSubmitAuditTime(new Date());
        doctorDB.setChangedAt(new Date());
        doctorMapper.updateById(doctorDB);
        // JIRA 5148 注册修改医院信息时 修改缓存 将医生所在城市修改后加入到缓存 根据医生id 去拿key的名字
        if (null != doctorDB.getHospitalId()) {
            String doctorAreaKey = PropertyValueConstants.getDoctorAreaCache(doctorId);
            Integer cityId = this.getDoctorAreaId(doctorDB);
            // 修改医生所在区域缓存
            RedisUtils.set(doctorAreaKey, cityId, PropertyValueConstants.DOCTOR_AREA_EXPIRE);
        }
    }

    @Override
    public Map<Long, Doctor> getDoctorMap(Set<Long> doctorIds) {
        return doctorMybatisService.selectMap(doctorIds);
    }

    @Override
    public Doctor get(Long doctorId) throws BusinessException {
        // 获取医生
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);

        // 医生不存在
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        // 账户是否被禁用
        if (doctor.getAccountStatus() == 1) {
            throw new BusinessException(ExceptionCodes.DOCTOR_ACCOUNT_NOT_NOMAL);
        }
        return doctor;
    }

    @Override
    public void update(Doctor doctor) {
        doctorMapper.updateById(doctor);
//        doctorDao.saveOrUpdate(doctor);
    }

    @Override
    public RecomDoctorBO getInnerDoctor(Long doctorId) throws BusinessException {

        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = this.get(doctorId);

        RecomDoctorBO doctorVO = new RecomDoctorBO();
        doctorVO.setHeadUrl(ImageUrlUtil.genFilePath(doctor.getHeadUrl()));
        doctorVO.setId(doctorId);// 医生ID
        doctorVO.setName(doctor.getName());// 医生姓名
        doctorVO.setPhone(doctor.getEncryptMobile());// 手机号
        // 职称
        if (doctor.getTitleId() != null) {
            doctorVO.setTitle(TitleUtil.getTitle(doctor.getTitleId()));
        }
        // 科室
        Integer departmentId = doctor.getDepartmentId();
        doctorVO.setDepartmentId(departmentId);

        int parentId = 0;
        if (departmentId != null) {
            if (departmentId == 0) {
                doctorVO.setDepartmentName(doctor.getCustomDepartment());// 自定义可是名
            } else {
                // 科室名称
                Department department = departmentDao.get(departmentId);
                doctorVO.setDepartmentName(department.getName());
                parentId = department.getParentId();
            }
        }

        //父级科室
        if (parentId != 0) {
            Department parentDepartment = departmentDao.get(parentId);
            if (parentDepartment != null) {
                doctorVO.setParentDepartmentId(parentId);
                doctorVO.setParentDepartmentName(parentDepartment.getName());
            }
        }

        Integer hospitalId = doctor.getHospitalId();
        if (hospitalId != null) {
            if (hospitalId == 0) {
                doctorVO.setHospitalName(doctor.getHospitalName());
            } else {
                Hospital hospital = hospitalDao.getHospitalById(hospitalId);
                doctorVO.setHospitalName(hospital.getName());
            }
        }

        RecordHospitalVO doctorRecordHospital = doctorRecordService.getDoctorRecordHospital(doctorId);
        doctorVO.setRecordHospitalId(doctorRecordHospital.getId());// 备案医院

        // 区域价格涉及城市id
        Integer priceCityId = this.getDoctorPriceCityId(doctorId, doctor);

        // 医生区域id
        Integer cityId = this.getDoctorAreaCityId(doctorId, doctor);

        doctorVO.setPriceCityId(priceCityId);
        doctorVO.setDoctorStatus(doctor.getStatus());// 医生认证状态
        doctorVO.setRecordStatus(doctor.getRecordStatus());// 医生备案状态
        doctorVO.setCityId(doctor.getCityId());// 城市ID

        //医生标签
        DoctorLabel label = new DoctorLabel(doctor.getLabelType());
        doctorVO.setLabel(DoctorLabelUtil.fromDoctorLabel(label));

        doctorVO.setPublic(label.getKeepRule());

        doctorVO.setExamine(false);// 健康检查标识
        doctorVO.setClinic(label.getClinic() ? 1 : 0);
        // 医嘱处方医生标识
        doctorVO.setRecordRecom(label.getRecordRecom());
        doctorVO.setAuthorizeSign(drAuthorizeSignService.getAuthorizeSign(doctorId));
        return doctorVO;
    }

    /**
     * 将字符串中的回车换行替换成空字符串
     * DoctorServiceImpl.handleBlank()
     *
     * @param sourceStr 需要替换的字符串
     * @return 替换后的字符串
     * @Date 2016年7月4日
     * @since 2.5.0
     */
    private String handleBlank(String sourceStr) {

        if (null != sourceStr) {
            sourceStr = sourceStr.trim().replaceAll("[\t ]+", " ").replaceAll("[\r\n]+", "\r\n");
        }
        return sourceStr;
    }

    /**
     * 根据医生id获取医生所在区域Id 如果没有返回全国
     *
     * @param doctorId
     * @return
     * @throws BusinessException
     * @Author fanjd
     * @Date 2017年9月11日
     * @see IDoctorService#getDoctorCityIdById(java.lang.Long)
     * @since 2.9.2
     */
    @Override
    public Integer getDoctorCityIdById(Long doctorId) throws BusinessException {

        return this.getDoctorPriceCityId(doctorId, null);
    }

    /**
     * 根据医生id获取医生所在区域Id 如果没有返回全国
     * 此方法仅供用于价格计算相关业务逻辑点使用，非此业务逻辑请自行编写新的方法
     * 原因：此方法包含澳门特殊乡医价格相关医生业务逻辑
     * DoctorServiceImpl.getDoctorCityId()
     *
     * @param doctorId
     * @param doctor   是否需要校验医生: checkDoctor==false doctor不能为空
     * @return
     * @throws BusinessException
     * @Author fanjd
     * @Date 2017年9月11日
     * @since 1.0.0
     */
    private Integer getDoctorPriceCityId(Long doctorId, Doctor doctor) throws BusinessException {
        Integer specialCityId = this.getDrSpecialCity(doctorId);
        if (null != specialCityId) {// 乡医
            return specialCityId;
        } else {// 医生或医生医院的城市id
            Integer cityId = this.getDoctorAreaCityId(doctorId, doctor);
            return cityId;
        }
    }

    /**
     * 查询乡医的区域id()
     * DoctorServiceImpl.getDrSpecialCity()
     *
     * @param doctorId
     * @return
     * @Author lichaopi
     * @Date 2018年2月26日
     * @since 1.0.0
     */
    public Integer getDrSpecialCity(Long doctorId) {
        Map<Long, Integer> drSpecialCityInfo = doctorDao.getDrSpecialCity(doctorId.toString());
        Integer specialCityId = drSpecialCityInfo.get(doctorId);
        return specialCityId;
    }

    @Override
    public Integer getDoctorAreaCityId(Long doctorId, Doctor doctor) throws BusinessException {
        String doctorAreaKey = PropertyValueConstants.getDoctorAreaCache(doctorId);
        Integer cityId = (Integer) RedisUtils.get(doctorAreaKey);// 根据缓存key 拿到医生患者上级医生所在区域
        if (null == cityId) {
            // 缓存里为空 从数据库里获取
            // 根据医生id 查出医生信息
            // 如果医生对象为空需要校验医生的合法性
            if (doctor == null) {
                Doctor doctorDB = doctorMapper.selectById(doctorId);
//                Doctor doctorDB = doctorDao.get(doctorId);
                if (doctorDB == null) {// 医生为空 返回异常
                    LOGGER.error("-医生不存在, doctorId={}", doctorId);
                    throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
                } else {
                    cityId = this.getDoctorAreaId(doctorDB);
                }
            } else {
                cityId = this.getDoctorAreaId(doctor);
            }

        }
        return cityId;
    }


    /**
     * 获取医生的区域信息
     * 如果医生的hospital_id 为0 取医生的city_id 否则拿hospital的city_id
     *
     * @param doctor
     * @return
     * @throws BusinessException
     * @Author fanjd
     * @Date 2017年9月11日
     * @since 2.9.2
     */
    private Integer getDoctorAreaId(Doctor doctor) {
        Integer cityId = PropertyValueConstants.WHOLE_COUNTRY_AREA;// 城市id默认为全国
        // 如果医生的hospital_id 为0 取医生的city_id 否则拿hospital的city_id
        if (doctor.getHospitalId() != null && doctor.getHospitalId() != 0) {
            Hospital hospital = hospitalDao.getHospitalById(doctor.getHospitalId());
            if (hospital != null) {
                cityId = hospital.getCityId();
            }

        } else {
            if (doctor.getCityId() != null && doctor.getCityId() != 0) {
                // 医生的城市id不为空取医生的城市id否则取默认值
                cityId = doctor.getCityId();
            }
        }
        // 针对历史遗留数据 如果城市id为广东省 、河南省、山西省 传对应省会id
        // 区域id必须传到市这一级 除了市 对方不认
        cityId = cityService.getSecondCityId(cityId, 1);
        // 将医生所在区域加入缓存
        RedisUtils.set(PropertyValueConstants.getDoctorAreaCache(doctor.getId()), cityId, PropertyValueConstants.DOCTOR_AREA_EXPIRE);
        return cityId;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAccountStatus(Long doctorId, Integer status, String operator) {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        doctor.setAccountStatus(status);
        doctor.setChangedAt(new Date());
        doctorMapper.updateById(doctor);
//        doctorDao.update(doctor);
    }

    @Override
    public Map<Long, DoctorBO> getDoctorsByIds(List<Long> doctorIds) throws BusinessException {
        List<Doctor> list = doctorMybatisService.selectList(doctorIds);
//        List<Doctor> list = doctorDao.getDoctors(doctorIds.stream().collect(Collectors.toSet()));
        return Optional.ofNullable(list).orElse(Lists.newArrayList()).stream().map(s -> {
            DoctorBO doctorBO = new DoctorBO();
            doctorBO.setId(s.getId());
            doctorBO.setName(s.getName());
            return doctorBO;
        }).collect(toMap(DoctorBO::getId, s -> s));
    }

    @Override
    public void sendPatientSendCondition(Long doctorId, Long patientId) {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        patientFeignClient.sendPatientSendCondition(patientId, doctor.getId(), doctor.getName());
    }

    @Override
    public Boolean authorizeAssistent(AuthorizeAssistentBO authorizeAssistentBO) {
        Doctor doctor = doctorMapper.selectById(authorizeAssistentBO.getDoctorId());
//        Doctor doctor = doctorDao.get(authorizeAssistentBO.getDoctorId());
        //当前是否授权
        Boolean isAuth = doctor.getAuthorizeStatus() == 1;
        if (doctor != null && isAuth != authorizeAssistentBO.getIsAuthorize()) {
            doctorDao.updateDoctorAuthorizeAssistent(authorizeAssistentBO);
            return true;
        }
        return false;
    }

    @Override
    public Boolean whetherAuthorizeAssistent(Long doctorId) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            LOGGER.warn("医生ID不存在 doctorId:{}", doctorId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        return doctor.getAuthorizeStatus() == PropertyValueConstants.DOCTOR_AUTHORIZED ? true : false;
    }

    @Override
    public void invitePatientAuthorizeAssistant(Long doctorId, Long patientId) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            LOGGER.warn("医生ID不存在 doctorId:{}", doctorId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        if (doctor.getAuthorizeStatus() == PropertyValueConstants.DOCTOR_AUTHORIZED) {
            Boolean sendResult = patientFeignClient.invitePatientAuthorizeAssistant(doctorId, patientId);
            if (!sendResult) {
                throw new BusinessException(ExceptionCodes.PATIENT_ALREADY_AUTHORIZED);
            }
        } else {
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_AUTHORIZED);
        }
    }

    @Override
    public List<Long> getDoctorPatient(Long doctorId) {
        // 根据医生患者关系表，查询医生所有的患者id
        return patientDao.findPatientListByDoctorId(doctorId);
    }


    /**
     * 获取医生工作相关信息，累计患者，诊疗，审核通过处方数
     *
     * @param doctorId
     * @return
     */
    @Override
    public DoctorWorkDetailBO workDetail(Long doctorId) throws BusinessException {
        //获取累计患者数量
        Long countPatientByDoctorId = patientPersonDao.getCount("FROM PatientPersonDoctor WHERE relation_flag=0 and doctor_id = ? ", doctorId);
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        QueryWrapper<CureConsult> cureConsultQueryWrapper = new QueryWrapper<>();
        //获取累计问诊数
        cureConsultQueryWrapper.eq("doctor_id", doctor.getUcUserId());
        cureConsultQueryWrapper.in("consult_status", 1, 2, 21, 22, 23);
        Long consultSessionCount = Long.valueOf(cureConsultMapper.selectCount(cureConsultQueryWrapper));
        //Long consultSessionCount = consultSessionDao.getCount("FROM ConsultSession WHERE doctor_id = ?", doctorId);
        //获取当月开出审核通过的处方数
        /*DoctorWorkDetailBO doctorWorkDetailBO = null;
        try {
            doctorWorkDetailBO = recomFeginClient.getRecomCount(doctorId);
        } catch (BusinessException e) {
            throw new BusinessException(ExceptionCodes.PRESCRIPTION_GETORIG_FAIL);
        }*/
        String monthFirstDay = DateUtil.getMonthFirstDay();
        Integer recommendCount = dataAnalyMapper.getRecommendCount(monthFirstDay, doctorId);
        DoctorWorkDetailBO workDetailVO = DoctorWorkDetailBO.builder().patientCount(countPatientByDoctorId).
                consultSessionCount(consultSessionCount).recommendCount(recommendCount == null ? 0 : recommendCount).build();
        return workDetailVO;

    }

    @Override
    public Doctor getDoctorByUcId(Long doctorUcId) {
        return doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, doctorUcId));
//        return doctorDao.getDoctorByUcId(doctorUcId);
    }

    @Override
    public List<Doctor> getDoctorByUcIds(List<Long> ucDoctorIds) {
        return doctorMapper.selectList(Wrappers.<Doctor>lambdaQuery().in(Doctor::getUcUserId, ucDoctorIds));
//        return doctorDao.getDoctorByUcIds(ucDoctorIds);
    }

    @Override
    public Long bindingCount(Long doctorId) {
        return reDoctorDao.selectDoctorBindingCount(doctorId);
    }

    @Override
    public Map<Long, Long> queryUcUserInfoId(List<Long> doctorIdList) {
        if (CollectionUtils.isEmpty(doctorIdList)) {
            return new HashMap<>();
        }
        List<BsUserDoctorBo> bsUserInfoList = reDoctorDao.queryUcUserInfoId(doctorIdList);
        if (CollectionUtils.isEmpty(bsUserInfoList)) {
            return new HashMap<>();
        }
        return bsUserInfoList.stream().collect(Collectors.toMap(BsUserDoctorBo::getDoctorId, BsUserDoctorBo::getUcUserId));
    }

    @Override
    public Integer getDoctorAgencyId(Long doctorId) {
        DrRecordRelation relation = recordRelationDao.getRecordRelationByDoctorId(doctorId);
        log.info("查询医生互联网医院信息结果：doctorId={}, relation={}", doctorId, relation);
        if (relation != null) {
            return relation.getAgencyId();
        }
        return null;
    }

    @Override
    public Integer getDoctorAgencyIdByUcUserId(Long ucUserId) {
        Doctor doctor = getDoctorByUcId(ucUserId);
        return null != doctor ? getDoctorAgencyId(doctor.getId()) : null;
    }

    @Override
    public List<CooperativeHospitalDoctorVo> getDoctorByHospitalIdOrDepartmentId(List<Integer> departmentIdList, Integer hospitalId) {
        List<CooperativeHospitalDoctorVo> hospitalDoctorVoList = doctorMapper.getDoctorByHospitalIdOrDepartmentId(departmentIdList, hospitalId);
        HospitalVO hospitalVo = hospitalService.getHospitalById(hospitalId);
        // 获取医生 id
        Set<Long> doctorIds = hospitalDoctorVoList.stream().map(CooperativeHospitalDoctorVo::getDoctorId).collect(Collectors.toSet());

        Map<Long, Integer> doctorIdAgencyIdMap = Optional.ofNullable(doctorRecordRelationDao.getRecordRelationByDoctorIds(doctorIds)).orElse(Lists.newArrayList()).stream()
                .collect(toMap(DrRecordRelation::getDoctorId, DrRecordRelation::getAgencyId, (v1, v2) -> v1));

        //将公众号类型是存入医生里面
        hospitalDoctorVoList.forEach(cooperativeHospitalDoctorVo -> {
            cooperativeHospitalDoctorVo.setHospitalName(hospitalVo.getName());
            cooperativeHospitalDoctorVo.setAgencyId(doctorIdAgencyIdMap.get(cooperativeHospitalDoctorVo.getDoctorId()));
            cooperativeHospitalDoctorVo.setHeadUrl(ImageUrlUtil.genFilePath(cooperativeHospitalDoctorVo.getHeadUrl()));
        });

        return hospitalDoctorVoList;
    }

    @Override
    public Page<CooperativeHospitalDoctorVo> getDoctorByAppletsDoctorQueryRequest(AppletsDoctorQueryRequest appletsDoctorQueryRequest) {
        //患者 id
        Long patientId = appletsDoctorQueryRequest.getPatientId();
        //医院 id
        Integer hospitalId = appletsDoctorQueryRequest.getHospitalId();
        //部门 id
        List<Integer> secondDepartment = appletsDoctorQueryRequest.getSecondDepartmentList();
        //医生姓名
        String doctorName = appletsDoctorQueryRequest.getDoctorName();
        //医生职称
        Integer titleId = appletsDoctorQueryRequest.getTitleId();
        //排序方式
        Integer sortType = appletsDoctorQueryRequest.getSortType();
        //排序规则
        List<Long> doctorIdsList = appletsDoctorQueryRequest.getDoctorIdsList();

        //当前页数
        Integer pageNo = appletsDoctorQueryRequest.getPageNo();
        //分页数
        Integer pageSize = appletsDoctorQueryRequest.getPageSize();
        List<Long> doctorIds = null;
        // 如果仅查询用户绑定的医生
        if (Objects.equals(appletsDoctorQueryRequest.getCheckDoctorBindFlag(), 1)) {
            doctorIds = getPatientBindDoctorIdByHospitalId(appletsDoctorQueryRequest.getPatientId(), Long.valueOf(hospitalId));
        }
        //获取所有查询的满足条件的所有医生,以及满足条件的所有医生的医生id
        List<CooperativeHospitalDoctorVo> doctorVoList = doctorMapper.getDoctorByAppletsDoctorQueryRequestComprehensiveSorting(secondDepartment, hospitalId, doctorName, titleId, doctorIds);

        if (CollectionUtils.isEmpty(doctorVoList)) {
            return null;
        }

        //将医院名称存入医生对象中
        HospitalVO hospitalVo = hospitalService.getHospitalById(hospitalId);
        doctorVoList.forEach(cooperativeHospitalDoctorVo -> cooperativeHospitalDoctorVo.setHospitalName(hospitalVo.getName()));

        //设定总医生列表数组
        List<CooperativeHospitalDoctorVo> cooperativeHospitalDoctorVoList = new ArrayList<>(doctorVoList.size());

        //将图文问诊，存入医生对象中
        Set<Long> allDoctorIdSet = doctorVoList.stream().map(CooperativeHospitalDoctorVo::getDoctorId).collect(Collectors.toSet());

        //获取搜索的医生所有诊费，将诊费存入doctorByAppletsDoctorQueryRequestComprehensiveSorting里面
        List<MessageConsultChargeVO> messageConsultChargeInfo = iDrMessageConsultChargeService.getMessageConsultChargeInfo(allDoctorIdSet, patientId);
        Map<Long, Integer> chargeMap = messageConsultChargeInfo.stream().collect(toMap(MessageConsultChargeVO::getDoctorId, MessageConsultChargeVO::getPrice, (x, y) -> x));
        doctorVoList.forEach(cooperativeHospitalDoctorVo -> cooperativeHospitalDoctorVo.setOriginalCharge(chargeMap.getOrDefault(cooperativeHospitalDoctorVo.getDoctorId(), 0)));


        //若为综合排序，则先取出设置好的医生的医生列表，再按问诊量取出除设置好的医生的医生列表
        if (sortType == 0) {
            compositeSort(doctorIdsList, doctorVoList, cooperativeHospitalDoctorVoList);
        } else {
            //非综合排序则就是按诊费排序
            if (sortType == 1) {
                //按诊费从高到低
                doctorVoList.sort(Comparator.comparing(CooperativeHospitalDoctorVo::getOriginalCharge).reversed());
            } else {
                //诊费从低到高
                doctorVoList.sort(Comparator.comparing(CooperativeHospitalDoctorVo::getOriginalCharge));
            }
            // 按顺序存入总医生列表数组中
            cooperativeHospitalDoctorVoList.addAll(doctorVoList);
        }

        // 设置公众号类型
        Map<Long, Integer> doctorIdAgencyIdMap = Optional.ofNullable(doctorRecordRelationDao.getRecordRelationByDoctorIds(allDoctorIdSet)).orElse(Lists.newArrayList()).stream()
                .collect(toMap(DrRecordRelation::getDoctorId, DrRecordRelation::getAgencyId, (v1, v2) -> v1));

        cooperativeHospitalDoctorVoList.forEach(cooperativeHospitalDoctorVo -> {
            cooperativeHospitalDoctorVo.setAgencyId(doctorIdAgencyIdMap.get(cooperativeHospitalDoctorVo.getDoctorId()));
            cooperativeHospitalDoctorVo.setHeadUrl(ImageUrlUtil.genFilePath(cooperativeHospitalDoctorVo.getHeadUrl()));
        });

        //逻辑分页
        return LogicalPagingUtil.rowBounds(cooperativeHospitalDoctorVoList, pageNo, pageSize);
    }

    private void compositeSort(List<Long> doctorIdsList, List<CooperativeHospitalDoctorVo> doctorVoList, List<CooperativeHospitalDoctorVo> cooperativeHospitalDoctorVoList) {
        Map<Boolean, List<CooperativeHospitalDoctorVo>> doctorByAppletsDoctorQueryRequestComprehensiveSortingMap = doctorVoList.stream().collect(Collectors.groupingBy(cooperativeHospitalDoctorVo -> {
            if (doctorIdsList == null) {
                return false;
            } else {
                return doctorIdsList.contains(cooperativeHospitalDoctorVo.getDoctorId());
            }
        }));

        List<CooperativeHospitalDoctorVo> selectedDoctor = doctorByAppletsDoctorQueryRequestComprehensiveSortingMap.get(true);
        if (!CollectionUtils.isEmpty(selectedDoctor)) {
            cooperativeHospitalDoctorVoList.addAll(selectedDoctor);
        }
        //取出除设置好的医生以外的医生
        List<CooperativeHospitalDoctorVo> noSelectedDoctorList = doctorByAppletsDoctorQueryRequestComprehensiveSortingMap.get(false);
        if (!CollectionUtils.isEmpty(noSelectedDoctorList)) {
            List<Long> noSelectedDoctorId = noSelectedDoctorList.stream().map(CooperativeHospitalDoctorVo::getDoctorId).collect(Collectors.toList());
            //获取问诊量,并排序
            Map<Long, Long> doctorOfConsultationMap = consultStatusMapper.getDoctorNumberOfConsultations(noSelectedDoctorId, "1,2,5,21").stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
            // 获取没有问诊量的医生,需要按照职称排序,在兴然之前的方法上修改
            List<CooperativeHospitalDoctorVo> noConsultationDoctorList = Lists.newArrayListWithCapacity(noSelectedDoctorList.size());
            Iterator<CooperativeHospitalDoctorVo> iterator = noSelectedDoctorList.iterator();
            while (iterator.hasNext()) {
                CooperativeHospitalDoctorVo doctorVo = iterator.next();
                Long consultations = doctorOfConsultationMap.get(doctorVo.getDoctorId());
                if (Objects.isNull(consultations)) {
                    doctorVo.setConsultations(0L);
                    noConsultationDoctorList.add(doctorVo);
                    iterator.remove();
                } else {
                    doctorVo.setConsultations(consultations);
                }
            }
            //按问诊量排序
            if (CollectionUtils.isNotEmpty(noSelectedDoctorList)) {
                noSelectedDoctorList.sort(Comparator.comparing(CooperativeHospitalDoctorVo::getConsultations).reversed());
                cooperativeHospitalDoctorVoList.addAll(noSelectedDoctorList);
            }
            // 没有问诊量的,按照职称排序
            if (CollectionUtils.isNotEmpty(noConsultationDoctorList)) {
                noConsultationDoctorList.sort(Comparator.comparing(CooperativeHospitalDoctorVo::getTitleId).reversed());
                cooperativeHospitalDoctorVoList.addAll(noConsultationDoctorList);
            }
        }
    }

    @Override
    public PageVO<DoctorListResponse> doctorPage(DoctorListRequest request) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<DoctorListResponse> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<DoctorListResponse>(request.getPageNo(), request.getPageSize());
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<DoctorListResponse> r = doctorMapper.doctorPage(request, page);
        r.getRecords().forEach(i -> {
            if (!StringUtils.isBlank(i.getHeadUrl())) {
                i.setHeadUrl(ImageUrlUtil.genFilePath(i.getHeadUrl()));
            }
        });
        return PageUtil.newPageVo(r);
    }

    @Override
    public List<CooperativeHospitalDoctorInformationVO> getDocByIds(List<Long> ids) {
        QueryWrapper<Doctor> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", ids);
        List<Doctor> doctorList = doctorMapper.selectList(queryWrapper);
        List<Doctor> collect = doctorList.stream().filter(d -> Objects.nonNull(d.getHospitalId()) && Objects.nonNull(d.getDepartmentId())).collect(Collectors.toList());
        if (org.springframework.util.CollectionUtils.isEmpty(collect)) {
            return new ArrayList<>();
        } else {
            Set<Long> drIds = collect.stream().map(Doctor::getId).collect(Collectors.toSet());
            Map<Long, Integer> drAgMap = doctorRecordRelationDao.getRecordRelationByDoctorIds(drIds).stream().collect(Collectors.toMap(DrRecordRelation::getDoctorId, DrRecordRelation::getAgencyId));
            return collect.stream().map(i -> {
                CooperativeHospitalDoctorInformationVO dto = new CooperativeHospitalDoctorInformationVO();
                BeanUtils.copyProperties(i, dto);
                dto.setDoctorId(i.getId());
                dto.setDoctorName(i.getName());
                dto.setTitleName(DrTitleEnum.getDrTitleName(dto.getTitleId()));
                dto.setHeadUrl(ImageUrlUtil.genFilePath(dto.getHeadUrl()));
                dto.setAgencyId(drAgMap.get(i.getId()));
                return dto;
            }).collect(Collectors.toList());
        }
    }

    @Override
    public List<DoctorHosDepResponse> getByPatientId(Long patientId) {
        List<Doctor> personalDoctors = doctorDao.getPersonalDoctors(patientId, 0);
        if (CollectionUtil.isNotEmpty(personalDoctors)) {
            List<Doctor> collect = personalDoctors.stream().filter(p -> Objects.nonNull(p.getHospitalId()) && Objects.nonNull(p.getDepartmentId())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(collect)) {
                return collect.stream().map(d -> {
                    DoctorHosDepResponse doctorHosDepResponse = new DoctorHosDepResponse();
                    doctorHosDepResponse.setDoctorId(d.getId());
                    doctorHosDepResponse.setDepartmentId(d.getDepartmentId().longValue());
                    doctorHosDepResponse.setHospitalId(d.getHospitalId().longValue());
                    return doctorHosDepResponse;
                }).collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

    /**
     * 获取患者在某个医院绑定的医生 id 集合
     *
     * @param hospitalId 医院 id
     * @param patientId  患者 id (注意是客户中心的 id)
     * @return 医生 id 集合
     * @author liuqiuyi
     * @date 2022/4/12 21:05
     */
    @Override
    public List<Long> getPatientBindDoctorIdByHospitalId(Long patientId, Long hospitalId) {
        if (Objects.isNull(patientId) || Objects.isNull(hospitalId)) {
            LOGGER.error("invoke getPatientBindDoctorIdByHospitalId() param is null !!");
            return Lists.newArrayList();
        }
        return getByPatientId(patientId).stream()
                .filter(doctorHosDepResponse -> Objects.equals(doctorHosDepResponse.getHospitalId(), hospitalId))
                .map(DoctorHosDepResponse::getDoctorId)
                .collect(Collectors.toList());
    }

    @Override
    public BsUserInfo getDoctorBindBd(Long ucDoctorId) throws BusinessException {
        Doctor doctor = doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, ucDoctorId));
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        BsUserInfo bsUserInfo = null;
        BsUserDoctor bsUserDoctor = bsUserDoctorMapper.getByDoctorId(doctor.getId());
        if (null != bsUserDoctor) {
            bsUserInfo = bsUserInfoDao.get(bsUserDoctor.getBusiness_id());
        }
        return bsUserInfo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRegisterLimit(Long doctorId, Integer registerLimit) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(registerLimit).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (registerLimit < DoctorConstants.REGISTER_LIMIT_MIN || registerLimit > DoctorConstants.REGISTER_LIMIT_MAX) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        doctor.setRegisterLimit(registerLimit);
        doctor.setChangedAt(new Date());
        doctorMapper.updateById(doctor);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRegisterFlag(Long doctorId, Integer registerFlag) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(registerFlag).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        if (Boolean.TRUE.equals(cooperationHospitalRemoteService.checkIsCooperationHospital(doctor.getHospitalId(), doctor.getDepartmentId()))) {
            if (Boolean.TRUE.equals(cooperationHospitalRemoteService.checkIsStartReserve(doctor.getHospitalId(), doctor.getDepartmentId()))) {
                throw new BusinessException(ExceptionCodes.HOSPITAL_ALREADY_START);
            }
        } else {
            doctor.setRegisterFlag(registerFlag);
            doctor.setChangedAt(new Date());
            doctorMapper.updateById(doctor);
            checkAndSendOpenReservationCompleteEvent(Boolean.FALSE, doctor);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConsultationTime(DoctorUpdateConsultationTimeRequest request) {
        Ensure.that(request.getDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getConsultationTime()).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (request.getConsultationTime().length() < 10) {
            throw new com.drstrong.health.common.exception.BusinessException(ResultStatus.PARAM_ERROR);
        }
        Doctor doctor = doctorMapper.selectById(request.getDoctorId());
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        doctor.setConsultationTime(request.getConsultationTime());
        doctor.setChangedAt(new Date());
        doctorMapper.updateById(doctor);
        checkAndSendOpenReservationCompleteEvent(Boolean.TRUE, doctor);
        //推送公众号
        if (pushSchedulingChange) {
            sendWX(doctor);
        }
    }

    @Override
    public void saveReserveSetting(DoctorReserveSettingRequest request) {
        log.info("保存医生复诊预约设置:{}", request);
        Ensure.that(request.getDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getConsultationTime()).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getRegisterFlag()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getRegisterLimit()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (request.getConsultationTime().length() < 10) {
            throw new com.drstrong.health.common.exception.BusinessException(ResultStatus.PARAM_ERROR);
        }

        Long ucUserId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();

        Doctor doctor = doctorMapper.selectById(request.getDoctorId());
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        if (!checkHaveNoSettingChange(doctor, request)) {
            log.info("本次保存未修改信息：{}，{}", doctor, request);
            return;
        }

        doctor.setRegisterFlag(request.getRegisterFlag());
        doctor.setRegisterLimit(request.getRegisterLimit());

        String sourceConsultationTime = doctor.getConsultationTime();
        if (request.isConsultationTimeChangeFlag()) {
            doctor.setConsultationTime(request.getConsultationTime());
            //推送公众号
            if (pushSchedulingChange) {
                sendWX(doctor);
            }
            ConsultationTimeChangeDTO timeChangeDTO = ConsultationTimeChangeDTO.builder()
                    .afterChangeTime(request.getConsultationTime())
                    .beforeChangeTime(sourceConsultationTime)
                    .ucDoctorId(doctor.getUcUserId())
                    .operatorRole(role)
                    .operatorUcId(ucUserId).build();
            logService.pushConsultationTimeChangeLog(timeChangeDTO);
        }
        doctor.setChangedAt(new Date());
        log.info("保存医生信息:{}", doctor);
        doctorMapper.updateById(doctor);

        if (Objects.equals(doctor.getRegisterFlag(), DoctorUtil.DR_REGISTER_SWITCH_OPEN) && !Objects.equals(doctor.getConsultationTime(), noConsultationTime)) {
            // 医生打开预约开关/设置出诊时间后校验发送完成开通预约工单事件
            sendOpenReservationCompleteEvent(doctor.getUcUserId());
        }
    }

    private boolean checkHaveNoSettingChange(Doctor doctor, DoctorReserveSettingRequest request) {
        if (!Objects.equals(doctor.getConsultationTime(), request.getConsultationTime())) {
            request.setConsultationTimeChangeFlag(true);
        }
        if (!Objects.equals(doctor.getRegisterFlag(), request.getRegisterFlag())) {
            request.setConsultationTimeChangeFlag(true);
        }
        if (!Objects.equals(doctor.getRegisterLimit(), request.getRegisterLimit())) {
            request.setConsultationTimeChangeFlag(true);
        }
        return request.isConsultationTimeChangeFlag() || request.isRegisterFlagChangeFlag() || request.isRegisterLimitChangeFlag();
    }

    /**
     * @title 复诊预约优化迭代
     * @description 校验发送完成开通预约工单MQ
     * @author liping
     * @create 2023/9/7
     * @version 1.0
     * @param[1] checkCooperationHospital 是否需要校验合作医院
     * @param[2] doctor 医生信息
     */
    private void checkAndSendOpenReservationCompleteEvent(Boolean checkCooperationHospital, Doctor doctor) {
        if (Boolean.TRUE.equals(checkCooperationHospital) && Boolean.TRUE.equals(cooperationHospitalRemoteService.checkIsCooperationHospital(doctor.getHospitalId(), doctor.getDepartmentId()))) {
            log.info("合作医院医生：{}，修改出诊时间", doctor);
            // 如果合作医院打开预约开关，校验出诊时间是否设置
            if (Boolean.TRUE.equals(cooperationHospitalRemoteService.checkIsStartReserve(doctor.getHospitalId(), doctor.getDepartmentId())) && !Objects.equals(doctor.getConsultationTime(), noConsultationTime)) {
                // 医生打开预约开关/设置出诊时间后校验发送完成开通预约工单事件
                sendOpenReservationCompleteEvent(doctor.getUcUserId());
            }
        } else {
            log.info("非合作医院医生：{}，修改预约开关", doctor);
            // 非合作医院的医生直接校验预约开关和出诊时间
            if (Objects.equals(doctor.getRegisterFlag(), DoctorUtil.DR_REGISTER_SWITCH_OPEN) && !Objects.equals(doctor.getConsultationTime(), noConsultationTime)) {
                // 医生打开预约开关/设置出诊时间后校验发送完成开通预约工单事件
                sendOpenReservationCompleteEvent(doctor.getUcUserId());
            }
        }
    }

    /**
     * @title 复诊预约优化迭代
     * @description 医生打开预约开关/设置出诊时间后校验发送完成开通预约工单事件
     * @author liping
     * @create 2023/9/7
     * @version 1.0
     * @param[1] ucDoctorId
     */
    private void sendOpenReservationCompleteEvent(Long ucDoctorId) {
        BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new BizCompleteWorkOrderMqMsg();
        bizCompleteWorkOrderMqMsg.setEventName(WorkOrderConstant.BIZ_COMPLETE_EVENT);
        bizCompleteWorkOrderMqMsg.setWorkOrderBusinessType(WorkOrderConstant.WORK_ORDER_TYPE_OPEN_RESERVATION);
        bizCompleteWorkOrderMqMsg.setWorkOrderType(WorkOrderConstant.BD_REPLY);
        bizCompleteWorkOrderMqMsg.setCompleteType(WorkOrderConstant.COMPLETE_TYPE_A);
        bizCompleteWorkOrderMqMsg.setUcDoctorId(ucDoctorId);
        mqMessageHandler.sendMsg(workOrderEventTopic, bizCompleteEventTag, bizCompleteWorkOrderMqMsg);
        log.info("发送mq处理开通预约工单，{}", bizCompleteWorkOrderMqMsg);
    }

    /**
     * 排班变更推送公众号
     *
     * @param doctor
     */
    private void sendWX(Doctor doctor) {
        //批量查询患者id
        List<Integer> patientIdInt = patientPersonDao.getPatientId(doctor.getId());
        List<Long> patientIds = JSONArray.parseArray(patientIdInt.toString(), Long.class);
        //查询医院
        if (doctor.getHospitalId() != null) {
            Hospital hospital = hospitalDao.get(doctor.getHospitalId());
            doctor.sethospitalName(hospital.getName());
        }
        if (!CollectionUtils.isEmpty(patientIds)) {
            List<Patient> allPatientByIds = patientMybatisService.selectList(patientIds);
//                List<Patient> allPatientByIds = patientDao.findAllPatientByIds(patientIds);
            Map<Long, String> collect = new HashMap<>(allPatientByIds.size());
            allPatientByIds.forEach(e -> {
                String name = e.getName() != null ? e.getName() : e.getNickName();
                name = name != null ? name : "患者";
                collect.put(e.getId(), name);
            });
            for (Long patientId : patientIds) {
                //通知患者
                sendMes(patientId, doctor, collect);
            }
        }
    }

    @Override
    public ReserveFlagAndNumVO getReserveFlagAndNum(Long doctorId, Integer multiHandleType) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Doctor doctor = doctorMapper.selectById(doctorId);
        ReserveFlagAndNumVO vo = new ReserveFlagAndNumVO();
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        //判断是否是合作医院医生
        Boolean isCooperationHospital = cooperationHospitalRemoteService.checkIsCooperationHospital(doctor.getHospitalId(), doctor.getDepartmentId());
        vo.setIsCooperationHospital(isCooperationHospital);
        if (Boolean.TRUE.equals(isCooperationHospital)) {
            //根据医院id，科室id查看是否开启预约挂号
            Result<Boolean> result = cooperationHospitalRemoteApi.checkIsStartReserve(doctor.getHospitalId().longValue(), doctor.getDepartmentId().longValue());
            if (result.isSuccess() && result.getData() != null) {
                vo.setReserveFlag(result.getData());
            } else {
                throw new BusinessException(ExceptionCodes.FAILED);
            }
        } else {
            vo.setReserveFlag(Objects.equals(doctor.getRegisterFlag(), DoctorUtil.DR_REGISTER_SWITCH_OPEN));
        }
        vo.setReserveNum(0);
        vo.setConsultationTime(doctor.getConsultationTime());

        // 处理多个坐诊机构
        multiHandleConsultationTime(doctor.getUcUserId(), multiHandleType, vo);
        return vo;
    }

    private void multiHandleConsultationTime(Long ucDoctorId, Integer multiHandleType, ReserveFlagAndNumVO vo) {
        // 入参不需要处理时  不处理
        if (multiHandleType == null || multiHandleType <= 0) {
            return;
        }
        if (Objects.equals(vo.getReserveFlag(), Boolean.TRUE) && !Objects.equals(vo.getConsultationTime(), DoctorUtil.NOT_SET_CONSULTATIONTIME)) {
            // 如果已经是返回true 开通了预约挂号时  不处理
            return;
        }
        // 查询坐诊机构  筛选有预约挂号的
        List<DrOutpatientInfoVO> infoVOS = drOutpatientInfoService.commonListOutpatientInfo(new DrOutpatientInfoListDTO().setUcDoctorId(ucDoctorId));
        List<DrOutpatientInfoVO> effectInfoVOS = infoVOS.stream().filter(e -> Objects.equals(e.getRegisterFlag(), DoctorUtil.DR_REGISTER_SWITCH_OPEN)
                && !Objects.equals(e.getConsultationTime(), DoctorUtil.NOT_SET_CONSULTATIONTIME)).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(effectInfoVOS)) {
            return;
        }
        vo.setReserveFlag(Boolean.TRUE);
        vo.setConsultationTime(effectInfoVOS.get(0).getConsultationTime());
    }

    @Override
    public void checkReserve(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        ReserveFlagAndNumVO reserveFlagAndNum = getReserveFlagAndNum(doctorId, 1);
        if (Boolean.FALSE.equals(reserveFlagAndNum.getReserveFlag())) {
            throw new BusinessException(ExceptionCodes.FAILED, "该医生还未开通该服务～");
        }
    }

    @Override
    public Boolean checkReserveFlag(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Boolean reserveSwitchFlag = Boolean.FALSE;
        ReserveFlagAndNumVO reserveFlagAndNum = getReserveFlagAndNum(doctorId, 1);
        if (Objects.equals(reserveFlagAndNum.getReserveFlag(), Boolean.TRUE) && !Objects.equals(reserveFlagAndNum.getConsultationTime(), DoctorUtil.NOT_SET_CONSULTATIONTIME)) {
            reserveSwitchFlag = Boolean.TRUE;
        }
        return reserveSwitchFlag;
    }

    @Override
    public List<DrOutpatientSimpleVO> batchCheckReserveFlag(DrOutpatientInfoCommonDTO dto) {
        List<Long> doctorIds = dto.getDoctorIds();
        if (CollUtil.isEmpty(doctorIds)) {
            return Collections.emptyList();
        }

        //  查询第一执业医院坐诊时间 添加  查询坐诊机构  筛选有预约挂号的
        List<Doctor> doctors = doctorMapper.selectByIds(doctorIds);
        Map<Long, Doctor> doctorMap = doctors.stream().collect(toMap(Doctor::getId, doctor -> doctor, (v1, v2) -> v1));
        Map<Long, List<DrOutpatientInfoVO>> outPatientMap = getOutPatientMap(doctorIds);

        List<DrOutpatientSimpleVO> drOutpatientSimpleVOS = new ArrayList<>();
        doctorIds.forEach(doctorId -> {
            // 设置默认返回值
            DrOutpatientSimpleVO drOutpatientSimpleVO = new DrOutpatientSimpleVO().setDoctorId(doctorId)
                    .setRegisterFlag(1).setConsultationTimes(new ArrayList<>()).setOutPatientStatus(2);
            drOutpatientSimpleVOS.add(drOutpatientSimpleVO);

            // 设置第一执业医院坐诊信息
            Doctor doctor = doctorMap.get(doctorId);
            if (doctor != null && Objects.equals(doctor.getRegisterFlag(), DoctorUtil.DR_REGISTER_SWITCH_OPEN)
                    && !Objects.equals(doctor.getConsultationTime(), DoctorUtil.NOT_SET_CONSULTATIONTIME)) {
                drOutpatientSimpleVO.getConsultationTimes().add(doctor.getConsultationTime());
            }

            // 获取其他坐诊机构坐诊信息并设置
            List<DrOutpatientInfoVO> drOutpatientInfoVOS = outPatientMap.get(doctorId);
            if (CollectionUtil.isNotEmpty(drOutpatientInfoVOS)) {
                drOutpatientSimpleVO.getConsultationTimes().addAll(drOutpatientInfoVOS.stream().map(DrOutpatientInfoVO::getConsultationTime).collect(Collectors.toList()));
            }
        });

        // 处理当前时间是否出诊  处理字段：outPatientStatus
        drOutpatientSimpleVOS.forEach(this::setOutPatientStatus);

        return drOutpatientSimpleVOS;
    }

    private void setOutPatientStatus(DrOutpatientSimpleVO drOutpatientSimpleVO) {
        // 1. 防御性检查：VO 为空直接返回
        if (drOutpatientSimpleVO == null) {
            return;
        }

        // 2. 获取排班时间列表（假设字段类型为 List<String>，每个元素是一周排班的 JSON 字符串）
        List<String> consultationTimes = drOutpatientSimpleVO.getConsultationTimes();

        // 3. 无排班时间：标记为未设置（状态 2）
        if (CollectionUtils.isEmpty(consultationTimes)) {
            drOutpatientSimpleVO.setOutPatientStatus(2);
            return;
        }

        // 4. 默认标记为未排班（状态 1）
        drOutpatientSimpleVO.setOutPatientStatus(1);

        // 5. 获取今日星期几（1-7，对应周一到周日）
        int todayWeekday = getTodayWeekday();

        // 6. 遍历所有排班时间 JSON，检查今日是否有排班
        for (String timeJson : consultationTimes) {
            // 跳过空字符串（防止解析异常）
            if (StringUtils.isBlank(timeJson)) {
                continue;
            }

            try {
                // 解析 JSON 为「星期几 → 时段排班」的映射（示例：{"1":[0,0,0],"2":[1,0,0]}）
                Map<String, List<Integer>> weekScheduleMap = objectMapper.readValue(
                        timeJson,
                        new TypeReference<Map<String, List<Integer>>>() {
                        }
                );

                // 检查今日星期几是否在排班映射中，且存在已排班时段（1）
                if (isTodayScheduled(weekScheduleMap, todayWeekday)) {
                    drOutpatientSimpleVO.setOutPatientStatus(0); // 标记为出诊中
                    return; // 找到后立即退出循环，提升效率
                }

            } catch (IOException e) {
                // JSON 解析异常时记录日志（不影响其他排班数据）
                log.error("门诊排班时间解析失败，JSON 内容：{}", timeJson, e);
            }
        }
    }

    /**
     * 判断今日是否有排班（核心逻辑）
     *
     * @param weekScheduleMap 周排班映射（key：星期几字符串，value：时段排班列表）
     * @param todayWeekday    今日星期几（1-7，周一到周日）
     * @return true：今日有排班；false：无
     */
    private boolean isTodayScheduled(Map<String, List<Integer>> weekScheduleMap, int todayWeekday) {
        // 将数字星期几转为字符串 key（如 1 → "1"）
        String todayKey = String.valueOf(todayWeekday);

        // 检查映射中是否存在今日星期几的 key
        if (!weekScheduleMap.containsKey(todayKey)) {
            return false;
        }

        // 获取今日时段排班列表（可能为 null）
        List<Integer> todaySchedule = weekScheduleMap.get(todayKey);

        // 检查列表中是否存在 1（已排班）
        return todaySchedule != null
                && todaySchedule.stream()
                .filter(Objects::nonNull) // 过滤 JSON 解析可能的 null 值
                .anyMatch(schedule -> schedule == 1);
    }

    /**
     * 获取今日星期几（1-7，周一到周日）
     *
     * @return 1（周一）~7（周日）
     */
    private int getTodayWeekday() {
        try {
            // LocalDate.getDayOfWeek() 返回 DayOfWeek 枚举（1=Monday, 7=Sunday）
            DayOfWeek dayOfWeek = LocalDate.now().getDayOfWeek();
            return dayOfWeek.getValue();
        } catch (Exception e) {
            // 极端情况（如系统时间错误）记录日志，返回默认值（避免影响主逻辑）
            log.error("获取今日星期几失败", e);
            return -1; // 实际不会触发，因为外层已处理状态
        }
    }

    private Map<Long, List<DrOutpatientInfoVO>> getOutPatientMap(List<Long> doctorIds) {
        List<DrOutpatientInfoVO> infoVOS = drOutpatientInfoService.commonListOutpatientInfo(new DrOutpatientInfoListDTO().setDoctorIds(doctorIds));
        if (CollectionUtil.isNotEmpty(infoVOS)) {
            List<DrOutpatientInfoVO> effectInfoVOS = infoVOS.stream().filter(e -> Objects.equals(e.getRegisterFlag(), DoctorUtil.DR_REGISTER_SWITCH_OPEN)
                    && !Objects.equals(e.getConsultationTime(), DoctorUtil.NOT_SET_CONSULTATIONTIME)).collect(Collectors.toList());
            return effectInfoVOS.stream().collect(Collectors.groupingBy(DrOutpatientInfoVO::getDoctorId));
        }

        return Collections.emptyMap();
    }

    @Override
    public List<DoctorSimpleUserInfoResponse> selectDoctorSimpleUserInfoById(List<Long> doctorIdList) {
        if (CollUtil.isEmpty(doctorIdList)) {
            return Lists.newArrayList();
        }
        return doctorMapper.selectDoctorSimpleUserInfoById(doctorIdList);
    }

    @Override
    public BankCardInfoH5VO selectDoctorBankCardInfoByUcUserId(Long ucDoctorId) {
        return doctorMapper.selectDoctorBankCardInfoByUcUserId(ucDoctorId);
    }

    @Override
    public PageResult<Long> getValid(PageRequestDTO pageRequestDTO) {
        IPage<Doctor> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageRequestDTO.getPageNo(), pageRequestDTO.getPageSize());
        LambdaQueryWrapper<Doctor> wrapper = Wrappers.<Doctor>lambdaQuery()
                .select(Doctor::getUcUserId);
        IPage<Doctor> doctorIPage = doctorMapper.selectPage(page, wrapper);
        List<Long> doctorUcUserIdList = doctorIPage.getRecords().stream().map(Doctor::getUcUserId).collect(Collectors.toList());
        return new PageResult<>(doctorUcUserIdList, (int) doctorIPage.getTotal(), pageRequestDTO.getPageSize(), pageRequestDTO.getPageNo());
    }

    @Override
    public Boolean isBindMedicalCode(Long doctorId) {
        Doctor doctor = doctorMapper.selectById(doctorId);
        return StrUtil.isNotEmpty(doctor.getNationMedicalCode());
    }

    /**
     * 根据医生id 获取所属医院的id和城市信息
     *
     * @param doctorId
     * @param ucDoctorId
     * @author liuqiuyi
     * @date 2023/4/24 17:07
     */
    @Override
    public DoctorCityInfo queryDoctorCityInfoById(Long doctorId, Long ucDoctorId) {
        if (Objects.isNull(doctorId) && Objects.isNull(ucDoctorId)) {
            throw new com.drstrong.health.common.exception.BusinessException("参数为空");
        }
        // 1.先查询医生信息
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery()
                .eq(Objects.nonNull(doctorId), Doctor::getId, doctorId)
                .eq(Objects.nonNull(ucDoctorId), Doctor::getUcUserId, ucDoctorId)
                .eq(Doctor::getAccountStatus, 0);
        Doctor doctor = doctorMapper.selectOne(queryWrapper);
        if (Objects.isNull(doctor)) {
            log.error("查询的医生不存在或者已经被禁用，参数为：{}，{}", doctorId, ucDoctorId);
            throw new com.drstrong.health.common.exception.BusinessException("医生信息不存在");
        }
        DoctorCityInfo doctorCityInfo = DoctorCityInfo.builder()
                .doctorId(doctor.getId())
                .ucDoctorId(doctor.getUcUserId())
                .doctorName(doctor.getName()).build();
        // 2.获取医生的医院id
        if (Objects.isNull(doctor.getHospitalId())) {
            log.error("查询的医生没有医院信息，可能是备案未通过，参数为：{}，{}", doctorId, ucDoctorId);
            return doctorCityInfo;
        }
        // 3.根据医院id，获取医院的 cityId
        com.naiterui.ehp.bp.bo.hospital.HospitalVO hospitalVO = cmsFeignClient.queryById(Long.valueOf(doctor.getHospitalId()));
        doctorCityInfo.setHospitalId(Long.valueOf(doctor.getHospitalId()));
        doctorCityInfo.setHospitalName(hospitalVO.getName());
        doctorCityInfo.setCityId(Long.valueOf(hospitalVO.getCityId()));
        // 4.获取医生指定层级的city
        List<CityVO> cityVOList = cmsFeignClient.queryParentList(Long.valueOf(hospitalVO.getCityId()), 1);
        if (CollectionUtil.isNotEmpty(cityVOList)) {
            CityVO cityVO = cityVOList.get(0);
            doctorCityInfo.setParentCityId(Long.valueOf(cityVO.getId()));
            doctorCityInfo.setParentCityType(cityVO.getType());
        }
        return doctorCityInfo;
    }

    /**
     * 根据医生id 批量获取所属医院的id和城市信息
     *
     * @param ucDoctorIds
     * @author liuqiuyi
     * @date 2024/2/20 17:01
     */
    @Override
    public List<DoctorCityInfo> listDoctorCityInfoById(Set<Long> ucDoctorIds) {
        if (CollectionUtil.isEmpty(ucDoctorIds)) {
            throw new com.drstrong.health.common.exception.BusinessException("参数为空");
        }
        // 1.先查询医生信息
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery()
                .in(Doctor::getUcUserId, ucDoctorIds)
                .eq(Doctor::getAccountStatus, 0);
        List<Doctor> doctorList = doctorMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(doctorList)) {
            log.error("查询的医生不存在或者已经被禁用，参数为：{}", JSONUtil.toJsonStr(ucDoctorIds));
            return Lists.newArrayList();
        }
        // 2.获取医生的医院信息
        Set<Long> hospitalIds = doctorList.stream()
                .filter(doctor -> Objects.nonNull(doctor.getHospitalId()))
                .map(doctor -> Long.valueOf(doctor.getHospitalId())).collect(Collectors.toSet());
        Map<Long, com.naiterui.ehp.bp.bo.hospital.HospitalVO> hospitalIdVoMap = cmsFeignClient.listByIds(hospitalIds).stream()
                .collect(toMap(com.naiterui.ehp.bp.bo.hospital.HospitalVO::getId, dto -> dto, (v1, v2) -> v1));
        // 3.组装参数
        List<DoctorCityInfo> doctorCityInfoList = Lists.newArrayListWithExpectedSize(doctorList.size());
        doctorList.forEach(doctor -> {
            DoctorCityInfo doctorCityInfo = DoctorCityInfo.builder()
                    .doctorId(doctor.getId())
                    .ucDoctorId(doctor.getUcUserId())
                    .doctorName(doctor.getName()).build();

            if (Objects.nonNull(doctor.getHospitalId()) && hospitalIdVoMap.containsKey(Long.valueOf(doctor.getHospitalId()))) {
                com.naiterui.ehp.bp.bo.hospital.HospitalVO hospitalVO = hospitalIdVoMap.get(Long.valueOf(doctor.getHospitalId()));
                doctorCityInfo.setHospitalId(Long.valueOf(doctor.getHospitalId()));
                doctorCityInfo.setHospitalName(hospitalVO.getName());
                doctorCityInfo.setCityId(Long.valueOf(hospitalVO.getCityId()));
            } else {
                log.error("查询的医生没有医院信息，可能是备案未通过，参数为：{}，{}", doctor.getId(), doctor.getUcUserId());
            }
            doctorCityInfoList.add(doctorCityInfo);
        });
        return doctorCityInfoList;
    }

    @Override
    public InnerBindBdInfoVO getDoctorBindBdByDoctorId(Long doctorId) {
        return bsUserDoctorMapper.getDoctorBindBdByDoctorId(doctorId);
    }

    @Override
    public List<Long> filterNoOpenSwitchDoctorIdList(List<Long> doctorIdList) {
        List<Long> noOpenSwitchDoctorIdList = new ArrayList<>();
        Set<Long> doctorIdSet = new HashSet<>(doctorIdList);
        List<Doctor> doctorList = doctorDao.getDoctors(doctorIdSet);
        if (CollUtil.isEmpty(doctorList)) {
            return noOpenSwitchDoctorIdList;
        }
        for (int i = 0; i < doctorList.size(); i++) {
            Doctor doctor = doctorList.get(i);
            // 如果是合作医院医生
            if (Boolean.TRUE.equals(cooperationHospitalRemoteService.checkIsCooperationHospital(doctor.getHospitalId(), doctor.getDepartmentId()))) {
                // 如果合作医院关闭预约开关，不作处理
                if (Boolean.FALSE.equals(cooperationHospitalRemoteService.checkIsStartReserve(doctor.getHospitalId(), doctor.getDepartmentId()))) {
                    continue;
                }
                if (Objects.equals(doctor.getConsultationTime(), noConsultationTime)) {
                    noOpenSwitchDoctorIdList.add(doctor.getId());
                }
            } else {
                if (Objects.equals(doctor.getRegisterFlag(), DoctorUtil.DR_REGISTER_SWITCH_CLOSE) || Objects.equals(doctor.getConsultationTime(), noConsultationTime)) {
                    noOpenSwitchDoctorIdList.add(doctor.getId());
                }
            }
        }
        return noOpenSwitchDoctorIdList;
    }

    @Override
    public PageResult<DoctorPoolVO> getDoctorPoolList(DoctorPoolParam doctorPoolParam) {
        try {
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<DoctorPoolVO> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(doctorPoolParam.getPageNo(), doctorPoolParam.getPageSize());

            if (doctorPoolParam.getUcPatientId() != null) {
                doctorPoolParam.setDoctorId(doctorMapper.getBoundDoctorByUcPatientId(doctorPoolParam.getUcPatientId()));
            }

            IPage<DoctorPoolVO> iPage = doctorMapper.getDoctorPoolList(page, doctorPoolParam);

            List<Long> doctorIds = iPage.getRecords().stream().map(DoctorPoolVO::getDoctorId).collect(Collectors.toList());
            Map<Long, Integer> map = doctorIds.size() > 0 ? doctorMapper.getBoundPatientNumByDoctorIds(doctorIds).stream().collect(Collectors.toMap(DoctorPoolVO::getDoctorId, DoctorPoolVO::getBoundPatientNum, (t1, t2) -> t1)) : new HashMap<>();
            for (DoctorPoolVO record : iPage.getRecords()) {
                record.setStatusStr(DoctorStatusEnum.getDescriptionByValue(record.getStatus()));
                record.setRecordStatusStr(DoctorRecordStatusEnum.getDescriptionByValue(record.getRecordStatus()));
                record.setIsCancelStr(YesNoEnum.getDescriptionByValue(record.getIsCancel()));
                record.setCareerTypeStr(DoctorCareerTypeEnum.getDescriptionByValue(record.getCareerType()));
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                record.setAgencyName(AgencyNewContant.getNameByCode(Optional.ofNullable(record.getAgencyId()).orElse(AgencyNewContant.TONGLU_AGENCY), sdf.parse(record.getCreateAt())));
                record.setBoundPatientNum(Optional.ofNullable(map.get(record.getDoctorId())).orElse(0));
            }
            return new PageResult<>(iPage.getRecords(), (int) iPage.getTotal(), doctorPoolParam.getPageSize(), doctorPoolParam.getPageNo());

        } catch (Exception e) {
            LOGGER.error("医生池列表列表异常 doctorPoolParam {} e:{}", doctorPoolParam, e);
            return new PageResult<>();
        }
    }

    @Override
    public PageResult<DoctorPolicyListResponse> getCertifiedDoctorInfoListPage(DoctorPolicyListRequest request) {

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<DoctorPolicyListResponse> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(request.getPageNo(), request.getPageSize());
        IPage<DoctorPolicyListResponse> iPage = doctorMapper.getCertifiedDoctorInfoList(page, request);
        return new PageResult<>(iPage.getRecords(), (int) iPage.getTotal(), request.getPageSize(), request.getPageNo());
    }

    @Override
    public List<DoctorPolicyListResponse> getCertifiedDoctorInfoList(DoctorPolicyListRequest request) {
        return doctorMapper.getCertifiedDoctorInfoList(request);
    }

    @Override
    public Boolean isOpenReserve(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        ReserveFlagAndNumVO reserveFlagAndNum = getReserveFlagAndNum(doctorId, 1);
        if (Objects.equals(reserveFlagAndNum.getReserveFlag(), Boolean.TRUE) && !Objects.equals(reserveFlagAndNum.getConsultationTime(), DoctorUtil.NOT_SET_CONSULTATIONTIME)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }


    @Override
    public void serviceRecordAndEvaluationStatistics(String param) {
        long start = System.currentTimeMillis();
        LocalDate lastMonth = LocalDate.now().minusMonths(1);
        String yearMonth = lastMonth.format(DateTimeFormatter.ofPattern(DateUtils.YYYY_MM));
        if (CharSequenceUtil.isNotEmpty(param)) {
            String regex = "\\d{4}-\\d{2}";
            if (param.matches(regex)) {
                yearMonth = param;
            }
        }
        log.info("统计日期年月, month:{}", yearMonth);
        Integer curPage = 1;
        Integer pageSize = 100;
        Page<DoctorServiceResponse> responsePage;
        IDoctorService doctorService = SpringUtil.getBean(IDoctorService.class);
        do {
            log.info("分页请求中台查询医生评级,当前curPage:{}", curPage);
            responsePage = serviceDataRemoteApi.doctorLevelAndServiceCnt(yearMonth, curPage, pageSize);
            if (ObjectUtil.isNull(responsePage) || CollectionUtils.isEmpty(responsePage.getDataList())) {
                log.info("分页请求中台数据为空,跳出循环当前curPage:{},responsePage:{}", curPage, responsePage);
                break;
            }
            // 处理获取的数据
            List<DoctorServiceResponse> dataList = responsePage.getDataList();
            Map<Long, DoctorLevelScoreRangeEnum> rangeEnumMap = new HashMap<>();
            //评价医生id列表
            List<Long> evaluationDoctorIds = Lists.newArrayListWithCapacity(pageSize);
            //服务记录医生id列表
            List<Long> recordDoctorIds = Lists.newArrayListWithCapacity(pageSize);
            for (DoctorServiceResponse response : dataList) {
                String levelName = response.getLevelName();
                DoctorLevelScoreRangeEnum rangeEnum = DoctorLevelScoreRangeEnum.getRangeByLevel(levelName);
                if (ObjectUtil.isNotNull(rangeEnum)) {
                    rangeEnumMap.put(response.getDoctorId(), rangeEnum);
                    evaluationDoctorIds.add(response.getDoctorId());
                }
                if (response.getChatPatientCnt() > 0 || response.getOnlineConsultPatientCnt() > 0 || response.getOfflineReservePatientCnt() > 0) {
                    recordDoctorIds.add(response.getDoctorId());
                }
            }

            //医生综合评价统计
            doctorService.doctorEvaluationStatist(yearMonth, rangeEnumMap, evaluationDoctorIds);

            //医生服务记录统计
            doctorService.doctorServiceRecordStatist(yearMonth, recordDoctorIds);

            // 增加当前页数，准备下一批数据
            curPage++;
        } while (responsePage.getTotalSize() >= curPage * pageSize);
        log.info("serviceRecordAndEvaluationStatistics end, cost:{}", System.currentTimeMillis() - start);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doctorEvaluationStatist(String yearMonth, Map<Long, DoctorLevelScoreRangeEnum> rangeEnumMap, List<Long> doctorIds) {
        List<SynthesisedEvaluation> evaluations = buildSynthesisedEvaluation(yearMonth, rangeEnumMap);
        //清空上月已统计医生数据
        evaluationService.delEvaluationByDoctorIdAndMonth(doctorIds, yearMonth);
        //批量保存综合评价数据
        evaluationService.batchSaveEvaluation(evaluations);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doctorServiceRecordStatist(String yearMonth, List<Long> doctorIds) {
        List<DoctorServiceRecordDTO> serviceRecordDTOList = new ArrayList<>();
        List<DoctorInfoVO> infoVOList = doctorMapper.getUcDoctorIdsByDoctorIds(doctorIds);

        List<Long> ucDoctorIds = Optional.ofNullable(infoVOList).orElse(Lists.newArrayList())
                .stream().map(DoctorInfoVO::getUcUserId).collect(Collectors.toList());

        //doctorIdToUcIdMap
        Map<Long, Long> doctorIdUcIdMap = Optional.ofNullable(infoVOList).orElse(Lists.newArrayList()).stream()
                .collect(toMap(DoctorInfoVO::getDoctorId, DoctorInfoVO::getUcUserId, (v1, v2) -> v1));

        //ucIdToDoctorIdMap
        Map<Long, Long> ucIdDoctorIdMap = Optional.ofNullable(infoVOList).orElse(Lists.newArrayList()).stream()
                .collect(toMap(DoctorInfoVO::getUcUserId, DoctorInfoVO::getDoctorId, (v1, v2) -> v1));

        LocalDate statisticsDate = LocalDateTimeUtil.parseDate(yearMonth, DateUtil.YEAR_MONTH_FORMAT).withDayOfMonth(1);
        ServiceDoctorRequest request = ServiceDoctorRequest.builder().start_date(LocalDateTimeUtil.format(statisticsDate, DateUtils.YYYY_MM_DD)).doctor_id(doctorIds).uc_doctor_id(ucDoctorIds).build();
        List<DoctorServicePatientResponse> servicePatientList = bigDataRemoteApi.queryServicePatientDetail(request).getData();
        if (CollectionUtils.isEmpty(servicePatientList)) {
            return;
        }

        //ServiceType 1和2只返回doctorId和patientId,3返回ucDoctorId和ucPatientId
        for (DoctorServicePatientResponse resp : servicePatientList) {
            DoctorServiceRecordDTO recordDTO = new DoctorServiceRecordDTO();
            if (ObjectUtil.equals(ServiceTypeEnum.PATIENT_CARE.getCode(), resp.getService_type())) {
                recordDTO.setUcDoctorId(resp.getUc_doctor_id());
                recordDTO.setDoctorId(ucIdDoctorIdMap.get(resp.getUc_doctor_id()));
                recordDTO.setUcPatientId(resp.getUc_patient_id());
                recordDTO.setPatientId(patientService.getPatientIdOrUcId(null, resp.getUc_patient_id()));
            } else {
                recordDTO.setDoctorId(resp.getDoctor_id());
                recordDTO.setUcDoctorId(doctorIdUcIdMap.get(resp.getDoctor_id()));
                recordDTO.setPatientId(resp.getPatient_id());
                recordDTO.setUcPatientId(patientService.getPatientIdOrUcId(resp.getPatient_id(), null));
            }
            recordDTO.setServiceType(resp.getService_type());
            recordDTO.setServiceDate(resp.getService_date());
            recordDTO.setMonth(yearMonth);
            serviceRecordDTOList.add(recordDTO);
        }
        //清空上月已统计医生服务记录
        recordService.delRecordByUcDoctorIdAndMonth(doctorIds, yearMonth);
        //批量保存服务记录
        recordService.batchServiceRecord(serviceRecordDTOList);
    }

    private List<SynthesisedEvaluation> buildSynthesisedEvaluation(String yearMonth, Map<Long, DoctorLevelScoreRangeEnum> scoreRangeEnumMap) {
        List<Long> doctorIdList = new ArrayList<>(scoreRangeEnumMap.keySet());
        List<SynthesisedEvaluation> evaluations = new ArrayList<>();
        if (CollectionUtils.isEmpty(doctorIdList)) {
            log.info("buildSynthesisedEvaluation doctorIdList为空!");
            return evaluations;
        }
        List<InnerBindBdInfoVO> bindBdByDoctorIds = bsUserDoctorMapper.getDoctorBindBdByDoctorIds(doctorIdList);
        Map<Long, InnerBindBdInfoVO> bdInfoVOMap = bindBdByDoctorIds.stream().collect(toMap(InnerBindBdInfoVO::getDoctorId, o -> o));
        List<Long> ucDoctorIds = bindBdByDoctorIds.stream().map(InnerBindBdInfoVO::getUcDoctorId).collect(Collectors.toList());
        LocalDate statisticsDate = LocalDateTimeUtil.parseDate(yearMonth, DateUtil.YEAR_MONTH_FORMAT).withDayOfMonth(1);
        EvaluationScoreQueryBO queryBO = buildEvaluationScoreQueryBO(doctorIdList, statisticsDate);
        Map<Long, BigDecimal> avgScoreMap = cureFeignClient.getDoctorAvgEvaluationScore(queryBO).getData();
        ServiceDoctorRequest doctorRequest = ServiceDoctorRequest.builder().start_date(LocalDateTimeUtil.format(statisticsDate, DateUtil.DATE_FORMAT)).doctor_id(doctorIdList).uc_doctor_id(ucDoctorIds).build();
        CommonResponse<List<DaServiceDoctorResponse>> response = bigDataRemoteApi.queryServiceDoctorAssistant(doctorRequest);
        Map<Long, DaServiceDoctorResponse> serviceDoctorMap = Optional.ofNullable(response)
                .map(CommonResponse::getData)
                .orElse(Collections.emptyList())
                .stream()
                .collect(Collectors.toMap(DaServiceDoctorResponse::getUc_doctor_id, d -> d));
        for (Long doctorId : doctorIdList) {
            InnerBindBdInfoVO bindBdInfoVO = bdInfoVOMap.get(doctorId);
            BigDecimal patientAvgScore = avgScoreMap.get(doctorId);
            if (ObjectUtil.isNull(bindBdInfoVO)) {
                log.warn("评价分计算医生未绑定bd,doctorId:{}", doctorId);
                continue;
            }
            if (ObjectUtil.isNull(patientAvgScore)) {
                log.warn("该医生不存在患者评价平均分,doctorId:{}", doctorId);
                continue;
            }
            DaServiceDoctorResponse daServiceDoctor = serviceDoctorMap.get(bindBdInfoVO.getUcDoctorId());
            if (ObjectUtil.isNotNull(daServiceDoctor)) {
                bindBdInfoVO.setDaUcUserId(daServiceDoctor.getUc_user_id());
            } else {
                log.error("日期:{}服务医生健管为空, ucDoctorId:{}", yearMonth, bindBdInfoVO.getUcDoctorId());
            }
            SynthesisedEvaluation evaluation = buildSynthesisedEvaluation(bindBdInfoVO, scoreRangeEnumMap.get(doctorId), patientAvgScore, statisticsDate);
            evaluations.add(evaluation);
        }
        return evaluations;
    }

    private SynthesisedEvaluation buildSynthesisedEvaluation(InnerBindBdInfoVO bindBdInfoVO, DoctorLevelScoreRangeEnum rangeEnum, BigDecimal patientAvgScore, LocalDate statisticsDate) {
        SynthesisedEvaluation evaluation = new SynthesisedEvaluation();
        evaluation.setDoctorId(bindBdInfoVO.getDoctorId());
        evaluation.setUcDoctorId(bindBdInfoVO.getUcDoctorId());
        evaluation.setBdUcId(bindBdInfoVO.getBdUcUserId());
        evaluation.setDaUcId(bindBdInfoVO.getDaUcUserId());
        evaluation.setEvaluationScoreInfo(buildScoreInfo(patientAvgScore, bindBdInfoVO.getDoctorId(), rangeEnum));
        evaluation.setStatisticsDate(statisticsDate);
        return evaluation;
    }


    private EvaluationScoreInfo buildScoreInfo(BigDecimal patientAvgScore, Long doctorId, DoctorLevelScoreRangeEnum rangeEnum) {
        EvaluationScoreInfo scoreInfo = new EvaluationScoreInfo();
        if (ObjectUtil.isNull(doctorId)) {
            return scoreInfo;
        }
        scoreInfo.setPatientEvaluationScore(patientAvgScore);
        BigDecimal zMin = NumberUtil.toBigDecimal(rangeEnum.getMinScore());
        BigDecimal zMax = NumberUtil.toBigDecimal(rangeEnum.getMaxScore());
        BigDecimal tempScore = NumberUtil.toBigDecimal(100);
        //bd健管最大分比之和 0.4x+0.3y+m = z - 0.3n
        BigDecimal xAndyTotal = NumberUtil.toBigDecimal(70);
        //健管最大分
        // BD健管分相差值随机数-20-20之间
        int difference = getRandomDiffer();
        //患者评价分比例结果
        BigDecimal patientScorePro = NumberUtil.mul(patientAvgScore, DoctorConstants.PATIENT_SCORE_PROPORTION);
        log.info("bd、健管随机差值differenceScore:{}", difference);
        //是否需要计算附加分，减少for循环
        //0.4x（BD） + 0.3y(健管) + m（平台） = z（综合，已知范围） - 0.3n(患者平均评价分，已知)
        //如果40+30+m < zMin(取最小) - 0.3n（考虑计算m，否则不考虑）
        boolean whetherCalculateM = xAndyTotal.compareTo(zMin.subtract(patientScorePro)) < 0;
        log.info("综合评价分计算是否计算平台附加分m, patientAvgScore:{}, doctorId:{}, rangeEnum:{}", patientAvgScore, doctorId, rangeEnum);
        int zStart = NumberUtil.mul(zMin, tempScore).intValue();
        int zEnd = NumberUtil.mul(zMax, tempScore).intValue();

        // 封装方法，超时10s跳过，分数初始化0
        for (int x = DoctorConstants.BD_EVALUATION_MAX_SCORE; x >= 0; x--) {
            for (int y = DoctorConstants.DA_EVALUATION_MAX_SCORE; y >= 0; y--) {
                if (ObjectUtil.notEqual(x - y, difference) || x <= 0 || y <= 0) {
                    continue;
                }
                for (int zInt = zStart; zInt <= zEnd; zInt++) {
                    BigDecimal z = NumberUtil.div(zInt, tempScore, BigDecimal.ROUND_CEILING);
                    if (whetherCalculateM) {
                        //计算m
                        for (int m = DoctorConstants.PLATFORM_EVALUATION_MIN_SCORE; m <= DoctorConstants.PLATFORM_EVALUATION_MAX_SCORE; m++) {
                            if (checkConditions(x, y, m, z, patientAvgScore)) {
                                setScoreInfo(scoreInfo, x, y, m, z);
                                return scoreInfo;
                            }
                        }
                    } else {
                        //不计算m
                        if (checkConditions(x, y, 0, z, patientAvgScore)) {
                            setScoreInfo(scoreInfo, x, y, 0, z);
                            return scoreInfo;
                        }
                    }
                }
            }
        }
        return scoreInfo;
    }

    private void setScoreInfo(EvaluationScoreInfo scoreInfo, int x, int y, int m, BigDecimal z) {
        log.info("评分计算, x: {}, y: {}, m: {}, z: {}", x, y, m, z);
        scoreInfo.setBdEvaluationScore(x);
        scoreInfo.setDaEvaluationScore(y);
        scoreInfo.setPlatformEvaluationScore(m);
        scoreInfo.setSynthesisedEvaluationScore(z);
    }

    private boolean checkConditions(int x, int y, int m, BigDecimal z, BigDecimal n) {
        double result = 0.4 * x + 0.3 * y + m - z.doubleValue() + 0.3 * n.doubleValue();
        return Math.abs(result) < 1e-6;
    }

    private int getRandomDiffer() {
        return new Random().nextInt(41) - 20;
    }

    private EvaluationScoreQueryBO buildEvaluationScoreQueryBO(List<Long> doctorIds, LocalDate localDate) {
        return EvaluationScoreQueryBO.builder()
                .doctorIds(doctorIds)
                .evaluateStartTime(localDate.atTime(LocalTime.MIN))
                .evaluateEndTime(localDate.withDayOfMonth(localDate.lengthOfMonth()).atTime(LocalTime.MAX))
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void testEvaluationStatistics(Long doctorId, String level, String month) throws BusinessException {
        String regex = "\\d{4}-\\d{2}";
        if (!month.matches(regex)) {
            throw new BusinessException(BaseExceptionCodes.PARAM_ERROR, "日期格式错误");
        }
        DoctorLevelScoreRangeEnum rangeByLevel = DoctorLevelScoreRangeEnum.getRangeByLevel(level);
        if (ObjectUtil.isNull(rangeByLevel)) {
            throw new BusinessException(BaseExceptionCodes.PARAM_ERROR, "评价等级错误");
        }
        evaluationService.delEvaluationByDoctorIdAndMonth(Arrays.asList(doctorId), month);
        Map<Long, DoctorLevelScoreRangeEnum> scoreRangeEnumMap = new HashMap<>();
        scoreRangeEnumMap.put(doctorId, rangeByLevel);
        List<SynthesisedEvaluation> evaluations = buildSynthesisedEvaluation(month, scoreRangeEnumMap);
        evaluationService.batchSaveEvaluation(evaluations);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doctorSunshineIncomeRemind(String param) {
        LocalDate date = LocalDate.now().minusDays(1);
        DateTime dateTime = cn.hutool.core.date.DateUtil.offsetDay(cn.hutool.core.date.DateUtil.date(), -1);
        log.info("date:{}收益更新提醒", dateTime);
        List<Long> doctorIds = financeRemoteApiPlus.getIncomeUpdateDoctorIds(date);
        if (CollectionUtil.isEmpty(doctorIds)) {
            log.info("生模式二医生收益更新医生id为空");
            return;
        }
        log.info("收益更新医生doctorIds:{},date:{}", doctorIds, dateTime);
        List<com.drstrong.health.user.vo.doctor.DoctorVO> doctorVOList = doctorFacadePlus.selectByDoctorIdList(doctorIds);
        List<RemindDTO> remindDTOS = new ArrayList<>();
        doctorVOList.forEach(d -> {
            RemindDTO remindDTO = RemindDTO.builder().doctorId(d.getId()).ucDoctorId(d.getUcUserId()).build();
            remindDTOS.add(remindDTO);
            //保存系统消息
            MessagePushHistory messagePushHistory = buildMessagePushHistory(d.getId(), dateTime);
            pushHistoryDao.save(messagePushHistory);
        });
        //保存收益提醒
        Boolean addResult = cureRemoteFeignPlus.addIncomeRemind(remindDTOS);
        if (!addResult) {
            log.error("保存收益提醒异常");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
    }

    public MessagePushHistory buildMessagePushHistory(Long doctorId, Date date) {
        MessagePushHistory message = new MessagePushHistory();
        message.setDoctorId(doctorId);
        message.setContent(String.format(DoctorConstants.DOCTOR_INCOME_MESSAGE_CONTENT, cn.hutool.core.date.DateUtil.format(date, "M月d日")));
        message.setCreatedAt(DateUtil.getCurrentDate());
        message.setType(MessagePushHistory.DINAMIC_INFO);
        message.setTitle(MessageTitleEnum.getTitleByMessage(message.getContent()));
        return message;
    }


    @Override
    public String updateByDoctorCooperationStatusDTO(DoctorCooperationStatusDTO dto) {
        log.info("invoke updateByDoctorCooperationStatusDTO dto:{}", JSONObject.toJSONString(dto));
        Doctor doctor = getDoctor(dto);
        // 当入参不传cooperationStatus值表面将状态设置为合作状态
        if (Objects.isNull(dto.getCooperationStatus())) {
            if (Arrays.asList(CooperationDoctorStatusEnums.COOPERATING.getValue(), CooperationDoctorStatusEnums.SET_GOAL_AND_COOPERATING.getValue()).contains(doctor.getCooperationStatus())) {
                log.info("当前医生已经是合作状态了 doctor:{}", JSONObject.toJSONString(doctor));
                return "";
            }
            if (Objects.equals(doctor.getCooperationStatus(), CooperationDoctorStatusEnums.SET_FOR_COOPERATION.getValue())) {
                dto.setCooperationStatus(CooperationDoctorStatusEnums.SET_GOAL_AND_COOPERATING.getValue());
            }
            if (Objects.equals(doctor.getCooperationStatus(), CooperationDoctorStatusEnums.NOT_SET.getValue()) || Objects.isNull(doctor.getCooperationStatus())) {
                dto.setCooperationStatus(CooperationDoctorStatusEnums.COOPERATING.getValue());
            }
        } else {
            if (Objects.equals(dto.getCooperationStatus(), 1) && Arrays.asList(CooperationDoctorStatusEnums.COOPERATING.getValue(), CooperationDoctorStatusEnums.SET_GOAL_AND_COOPERATING.getValue()).contains(doctor.getCooperationStatus())) {
                log.info("当前医生已经是合作状态了 doctor:{}", JSONObject.toJSONString(doctor));
                return "当前医生已合作";
            }
        }
        updateCooperationStatus(dto, doctor);
        return "";
    }

    @Override
    public List<com.naiterui.ehp.bp.domain.DoctorInfoVO> getDoctorInfoByIds(Set<Long> doctorIds) {
        return BeanUtil.copyToList(doctorDao.getDoctors(doctorIds), com.naiterui.ehp.bp.domain.DoctorInfoVO.class);
    }

    @Override
    public List<com.naiterui.ehp.bp.domain.DoctorInfoVO> getDoctorInfoByName(String name) {
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery()
                .like(Doctor::getName, name)
                .eq(Doctor::getStatus, 1)
                .eq(Doctor::getRecordStatus, 2)
                .last("limit 50");
        return BeanUtil.copyToList(doctorMapper.selectList(queryWrapper), com.naiterui.ehp.bp.domain.DoctorInfoVO.class);
    }

    @Override
    public List<com.naiterui.ehp.bp.domain.DoctorInfoVO> getDoctorInfoByNameV2(DoctorQueryRequest doctorQueryRequest) {
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery()
                .eq(Doctor::getName, doctorQueryRequest.getName())
                .eq(Doctor::getStatus, 1)
                .eq(Doctor::getRecordStatus, 2);
        return BeanUtil.copyToList(doctorMapper.selectList(queryWrapper), com.naiterui.ehp.bp.domain.DoctorInfoVO.class);
    }

    @Override
    public DoctorHospitalNumberSourceVO queryHospitalNumberSourceSetting(Long ucDoctorId, Long doctorId) {
        //校验参数
        if (Objects.isNull(ucDoctorId) && Objects.isNull(doctorId)) {
            return null;
        }
        //校验医生
        List<Doctor> doctors = getDoctors(ucDoctorId, doctorId);
        if (CollectionUtil.isEmpty(doctors) || Objects.isNull(doctors.get(0).getHospitalId())) {
            return null;
        }
        //查询医院配置
        Integer hospitalId = doctors.get(0).getHospitalId();
        HospitalSourceVo hospitalSourceVo = cmsFeightPlus.queryByHospitalId(Long.valueOf(hospitalId));
        //组装接口返回参数
        return Objects.nonNull(hospitalSourceVo) ? BeanUtil.copyProperties(hospitalSourceVo, DoctorHospitalNumberSourceVO.class) : null;
    }

    @Override
    public DoctorHospitalNumberSourceVO queryHospitalNumberSourceSettingByHospitalId(Long hospitalId) {
        HospitalSourceVo hospitalSourceVo = cmsFeightPlus.queryByHospitalId(hospitalId);
        //组装接口返回参数
        return Objects.nonNull(hospitalSourceVo) ? BeanUtil.copyProperties(hospitalSourceVo, DoctorHospitalNumberSourceVO.class) : null;
    }

    @Override
    public PageResult<DoctorCommonVO> queryDoctorPage(DoctorRequest doctorRequest) {
        IPage<Doctor> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(doctorRequest.getPageNum(), doctorRequest.getPageSize());
        LambdaQueryWrapper<Doctor> wrapper = Wrappers.<Doctor>lambdaQuery().like(StringUtils.isNotBlank(doctorRequest.getName()), Doctor::getName, doctorRequest.getName())
                .eq(Objects.nonNull(doctorRequest.getId()), Doctor::getId, doctorRequest.getId())
                .eq(Objects.nonNull(doctorRequest.getDepartmentId()), Doctor::getDepartmentId, doctorRequest.getDepartmentId())
                .eq(Objects.nonNull(doctorRequest.getHospitalId()), Doctor::getHospitalId, doctorRequest.getHospitalId())
                .eq(Doctor::getIsCancel, StringConstants.ZERO_INTEGER)
                .select(Doctor::getId, Doctor::getName, Doctor::getUcUserId);
        IPage<Doctor> doctorIPage = doctorMapper.selectPage(page, wrapper);
        if (Objects.isNull(doctorIPage) || CollectionUtil.isEmpty(doctorIPage.getRecords())) {
            return new PageResult(new ArrayList(), StringConstants.ZERO_INTEGER, doctorRequest.getPageSize(), doctorRequest.getPageNum());
        }
        List<DoctorCommonVO> doctorCommonVOS = doctorIPage.getRecords().stream().map(doctor -> {
            return new DoctorCommonVO(doctor.getId(), doctor.getName(), doctor.getUcUserId());
        }).collect(Collectors.toList());
        return new PageResult<>(doctorCommonVOS, (int) doctorIPage.getTotal(), doctorRequest.getPageSize(), doctorRequest.getPageNum());
    }

    @Override
    public List<DoctorHospitalMappingVO> queryDoctorHospitalMapping(DoctorHospitalMappingRequest doctorRequest) {
        AssertUtils.notTrue(Objects.isNull(doctorRequest), "入参不能为空");
        HospitalMappingRequest hospitalMappingRequest = new HospitalMappingRequest();
        hospitalMappingRequest.setUcDoctorId(doctorRequest.getUcDoctorId());
        hospitalMappingRequest.setSubBranchId(doctorRequest.getSubBranchId());
        hospitalMappingRequest.setDoctorId(doctorRequest.getDoctorId());
        hospitalMappingRequest.setHospitalId(doctorRequest.getHospitalId());
        List<HospitalDoctorMapping> hospitalDoctorMappings = hospitalDoctorMappingService.queryHospitalMapping(hospitalMappingRequest);
        return Optional.ofNullable(hospitalDoctorMappings.stream().map(mapping -> {
            DoctorHospitalMappingVO doctorHospitalMappingVO = new DoctorHospitalMappingVO();
            BeanUtils.copyProperties(mapping, doctorHospitalMappingVO);
            return doctorHospitalMappingVO;
        }).collect(Collectors.toList())).orElse(new ArrayList<>());
    }

    @Override
    public com.naiterui.ehp.bp.domain.DoctorInfoVO getDoctorByIdOrUcId(Long ucDoctorId, Long doctorId) {
        if (Objects.isNull(ucDoctorId) && Objects.isNull(doctorId)) {
            return null;
        }
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery()
                .eq(Objects.nonNull(ucDoctorId), Doctor::getUcUserId, ucDoctorId)
                .eq(Objects.nonNull(doctorId), Doctor::getId, doctorId);
        Doctor doctor = doctorMapper.selectOne(queryWrapper);
        if (Objects.isNull(doctor)) {
            return null;
        }
        com.naiterui.ehp.bp.domain.DoctorInfoVO doctorInfoVO = new com.naiterui.ehp.bp.domain.DoctorInfoVO();
        BeanUtils.copyProperties(doctorMapper.selectOne(queryWrapper), doctorInfoVO);
        return doctorInfoVO;
    }

    @Override
    public Doctor getNormalDoctorByPhone(String phoneNum) {
        if (Objects.isNull(phoneNum)) {
            return null;
        }
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery()
                .eq(Doctor::getPhone, phoneNum)
                .eq(Doctor::getAccountStatus, PropertyValueConstants.DOCTOR_ACCOUNT_STATUS_OK)
                .eq(Doctor::getIsCancel, StringConstants.ZERO_INTEGER);
        List<Doctor> doctors = doctorMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(doctors)) {
            return null;
        }
        return doctors.get(0);
    }

    @Override
    public Boolean queryHospitalPushFollowup(Long ucDoctorId) {
        //校验医生
        Doctor doctor = getDoctorByUcId(ucDoctorId);
        if (Objects.isNull(doctor)) {
            return false;
        }
        //查询医院配置
        Integer hospitalId = doctor.getHospitalId();
        if (Objects.isNull(hospitalId)) {
            return false;
        }
        com.naiterui.ehp.bp.bo.hospital.HospitalVO hospitalVO = cmsFeightPlus.queryById(Long.valueOf(hospitalId));
        if (Objects.isNull(hospitalVO)) {
            return false;
        }
        if (Objects.nonNull(hospitalVO.getPushFollowup()) && hospitalVO.getPushFollowup() == 1) {
            return true;
        }
        return false;
    }

    private List<Doctor> getDoctors(Long ucDoctorId, Long doctorId) {
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery().eq(Objects.nonNull(ucDoctorId), Doctor::getUcUserId, ucDoctorId)
                .eq(Objects.nonNull(doctorId), Doctor::getId, doctorId);
        return doctorMapper.selectList(queryWrapper);
    }

    @Override
    public List<ConfigPageDoctorBO> findByCondition(Long realHospitalId, String condition) {
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery()
                .eq(Doctor::getHospitalId, realHospitalId.intValue())
                .eq(Doctor::getRecordStatus, 2)
                .eq(Doctor::getStatus, 1);
        if (StringUtils.isNotBlank(condition)) {
            queryWrapper.and((wrapper -> wrapper.like(Doctor::getId, condition).or()
                    .like(Doctor::getName, condition).or()
                    .like(Doctor::getPhone, condition)));
        }
        List<Doctor> doctors = doctorMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(doctors)) {
            return Lists.newArrayList();
        }
        List<Integer> departmentIdList = doctors.stream().map(Doctor::getDepartmentId).collect(Collectors.toList());
        Map<Integer, String> departmentMap = departmentDao.getDepartmentsByIds(departmentIdList).stream().collect(toMap(Department::getId, Department::getName));
        return doctors.stream().map(d -> this.convertToDoctorBO(d, departmentMap)).collect(Collectors.toList());
    }

    private ConfigPageDoctorBO convertToDoctorBO(Doctor doctor, Map<Integer, String> departmentMap) {
        ConfigPageDoctorBO configPageDoctorBO = new ConfigPageDoctorBO();
        configPageDoctorBO.setDoctorId(doctor.getId());
        configPageDoctorBO.setDoctorName(doctor.getName());
        configPageDoctorBO.setPhone(doctor.getPhone());
        configPageDoctorBO.setDepartmentName(departmentMap.getOrDefault(doctor.getDepartmentId(), ""));
        return configPageDoctorBO;
    }

    private void updateCooperationStatus(DoctorCooperationStatusDTO dto, Doctor doctor) {
        doctorMapper.update(null,
                new LambdaUpdateWrapper<Doctor>().set(Doctor::getCooperationStatus, dto.getCooperationStatus())
                        .set(Doctor::getCooperationStatusTime, new Date())
                        .eq(Doctor::getId, doctor.getId())
        );
        log.info("updateByDoctorCooperationStatusDTO success dto:{}", dto);
    }

    private Doctor getDoctor(DoctorCooperationStatusDTO dto) {
        Assert.isTrue(Objects.nonNull(dto.getUcDoctorId()) || Objects.nonNull(dto.getDoctorId()), () -> new com.drstrong.health.common.exception.BusinessException("医生ID/ucId不得为空"));

        Doctor doctor = null;
        if (Objects.nonNull(dto.getDoctorId())) {
            doctor = doctorMapper.selectById(dto.getDoctorId());
        }
        if (Objects.nonNull(dto.getUcDoctorId())) {
            doctor = doctorMapper.selectOne(
                    new LambdaQueryWrapper<Doctor>().eq(Doctor::getUcUserId, dto.getUcDoctorId())
                            .last("LIMIT 1")
            );
        }
        Assert.isTrue(Objects.nonNull(doctor), () -> new com.drstrong.health.common.exception.BusinessException("获取医生信息失败"));
        return doctor;
    }

    @Override
    public JSONArray getDoctorIdAndNameByHospAndDepart(Long departmentId, Long hospitalId) {
        LambdaQueryWrapper<Doctor> queryWrapper;
        if (departmentId == 0) {
            queryWrapper = Wrappers.<Doctor>lambdaQuery()
                    .eq(Doctor::getHospitalId, hospitalId)
                    .eq(Doctor::getStatus, 1)
                    .eq(Doctor::getRecordStatus, 2);

        } else {
            queryWrapper = Wrappers.<Doctor>lambdaQuery()
                    .eq(Doctor::getHospitalId, hospitalId)
                    .eq(Doctor::getDepartmentId, departmentId)
                    .eq(Doctor::getStatus, 1)
                    .eq(Doctor::getRecordStatus, 2);
        }
        List<Doctor> doctorList = doctorMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(doctorList)) {
            return null;
        }
        JSONArray jsonArray = new JSONArray();
        for (Doctor doctor : doctorList) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("name", doctor.getName());
            jsonObject.put("id", doctor.getId());
            jsonObject.put("ucDoctorId", doctor.getUcUserId());
            jsonArray.add(jsonObject);
        }
        return jsonArray;

    }

    @Override
    public String getHospitalName(Long hospitalId) {
        Hospital hospital = hospitalDao.getHospitalById(hospitalId.intValue());
        if (Objects.isNull(hospital)) {
            return null;
        }
        return hospital.getName();
    }

    @Override
    public String getDepartmentName(Long departmentId) {
        Department department = departmentDao.get(departmentId.intValue());
        if (!Objects.isNull(department)) {
            return department.getName();
        }
        return null;
    }

    @Override
    public JSONArray selectDoctorInfoById(List<Long> ownerIdList) {
        if (CollectionUtil.isNotEmpty(ownerIdList)) {
            List<Doctor> doctorList = doctorMapper.selectList(Wrappers.<Doctor>lambdaQuery()
                    .in(Doctor::getUcUserId, ownerIdList).eq(Doctor::getStatus, 1)
                    .eq(Doctor::getRecordStatus, 2));
            if (CollectionUtil.isNotEmpty(doctorList)) {
                JSONArray jsonArray = new JSONArray();
                for (Doctor doctor : doctorList) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("name", doctor.getName());
                    jsonObject.put("id", doctor.getId());
                    jsonObject.put("ucDoctorId", doctor.getUcUserId());
                    jsonArray.add(jsonObject);
                }
                return jsonArray;
            }
        }
        return null;

    }

    @Override
    public CareerPermissionVO getCareerPermissionInfo() {
        Doctor doctor = doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery()
                .in(Doctor::getUcUserId, UserUtil.getUserId()));
        if (Objects.isNull(doctor)) {
            return null;
        }
        //职业对应开方权限
        List<Integer> prescribePermissions = org.apache.commons.compress.utils.Lists.newArrayList();
/*        if (doctor.getStatus() != 1) {
            //未认证通过默认按照医生职业类型处理
            doctor.setCareerType(DoctorCareerTypeEnum.DOCTOR.getValue());
        }*/
        prescribePermissions.add(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
        if (doctor.getCareerType() == 1) {
            prescribePermissions.add(4);
            if (Objects.isNull(doctor.getPracType()) || doctor.getPracType() == 0) {
                prescribePermissions.add(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                prescribePermissions.add(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
            } else {
                if (doctor.getPracType() == 1) {
                    prescribePermissions.add(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                } else if (doctor.getPracType() == 2) {
                    prescribePermissions.add(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                    prescribePermissions.add(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
                }
            }
        }
        return CareerPermissionVO.builder()
                .careerType(doctor.getCareerType())
                .prescribePermissions(prescribePermissions)
                .build();
    }

}
