package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.StagingSourceConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.finance.remote.api.EsignApi;
import com.drstrong.health.log.model.constant.NoticePushConstant;
import com.drstrong.health.message.mq.constant.DoctorNoticePushContentTemplate;
import com.drstrong.health.message.mq.enums.NoticeSystemTypeEnum;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.doctor.DoctorAuditParamBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorInfoParamBO;
import com.naiterui.ehp.bp.bo.doctor.RecordParamAuditBO;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.domain.record.RecordAgency;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.biz.IdcardUtils;
import com.naiterui.ehp.bs.doctor.config.NoticePushConfig;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.dao.user.IDrRecordRelationDao;
import com.naiterui.ehp.bs.doctor.dao.user.ILicenceDao;
import com.naiterui.ehp.bs.doctor.dao.user.IRecordAgencyDao;
import com.naiterui.ehp.bs.doctor.domain.AuditRecordLogs;
import com.naiterui.ehp.bs.doctor.domain.UserInformationStaging;
import com.naiterui.ehp.bs.doctor.enums.StagingStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.UserTypeEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.DoctorAssistantFeginClient;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.CureFeignPlus;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.mapper.AuditRecordLogsMapper;
import com.naiterui.ehp.bs.doctor.mapper.BsUserDoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.UserInformationStagingMapper;
import com.naiterui.ehp.bs.doctor.mq.SystemAlarmProducer;
import com.naiterui.ehp.bs.doctor.service.IAuditService;
import com.naiterui.ehp.bs.doctor.service.IDrLicenceService;
import com.naiterui.ehp.bs.doctor.service.notify.INotifyService;
import com.naiterui.ehp.bs.doctor.service.user.ILicenceService;
import com.naiterui.ehp.bs.doctor.utils.CompareUtil;
import com.naiterui.ehp.bs.doctor.utils.EsignUtil;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.utils.SMSUtil;
import com.naiterui.ehp.bs.doctor.vo.AuditRecordRequest;
import com.naiterui.ehp.bs.doctor.vo.DoctorBaseInfoVO;
import com.naiterui.ehp.bs.doctor.vo.DoctorInfoRequest;
import com.naiterui.ehp.bs.doctor.vo.record.NoticePush;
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
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;

import static com.naiterui.ehp.bp.domain.Licence.*;


@Service
@Slf4j
public class AuditServiceImpl implements IAuditService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditServiceImpl.class);

    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IAuditLogDao auditLogDao;
    @Autowired
    private IDrAccountOperateLogDao accountOperateLogDao;
    @Autowired
    private ILicenceDao licenceDao;
    @Autowired
    private INotifyService notifyService;
    @Autowired
    private Executor taskExecutor;
    @Autowired
    private RecomFeginClient recomFeginClient;
    @Autowired
    private IDoctorRecordRelationDao doctorRecordRelationDao;
    @Autowired
    private IRecordAgencyDao recordAgencyDao;
    @Autowired
    private IDrRecordRelationDao drRecordRelationDao;
    @Autowired
    private IHospitalDao hospitalDao;

    @Autowired
    private SystemAlarmProducer systemAlarmProducer;

    @Autowired
    private EsignApi esignApi;

    @Autowired
    private AuditRecordLogsMapper auditRecordLogsMapper;
    @Autowired
    private UserInformationStagingMapper userInformationStagingMapper;
    @Autowired
    private CompareUtil compareUtil;
    @Autowired
    private IDrLicenceService drLicenceService;
    @Autowired
    private ILicenceService licenceService;

    @Autowired
    private MqMessageHandler mqMessageHandler;
    @Resource
    private NoticePushConfig noticePushConfig;
    @Autowired
    private BsUserDoctorMapper bsUserDoctorMapper;
    @Autowired
    private EsignUtil esignUtil;
    @Resource
    CureFeignPlus cureFeignPlus;

    @Resource
    DoctorAssistantFeginClient doctorAssistantFeginClient;

    @Value("${img.file.url}")
    private String prefixUrl;
    @Value("${message.notice.topic}")
    private String messageDoctorNoticeTopic;
    @Value("${message.notice.doctor.tag}")
    private String messageDoctorNoticeTag;

    @Value("${test.hospital.id:29529}")
    private Integer testHospitalId;

    @Override
    public void updateAuthAudit(String operator, DoctorAuditParamBO audit) throws BusinessException {
        Long doctorId = audit.getDoctorId();
        Doctor doctor = this.getDoctor(doctorId);

        Integer status = doctor.getStatus();

        // 审核通过
        if (Doctor.AUTH_STATUS_SUCCESS == status) {
            throw new BusinessException(ExceptionCodes.DOCTOR_AUDIT_ADOPT);
        }

        Integer auditStatus = audit.getStatus();
        //管理后台审核通过
        boolean isAudit = Doctor.AUTH_STATUS_SUCCESS == auditStatus;
        // 如果审核通过则校验认证资质
        if (isAudit) {
            LOGGER.warn("医生认证资质校验 ID:{}", doctorId);
            // NOTE: 认证流程中工作证上传、医师执业证书上传改为可选
            this.validate(doctorId, Licence.DOCTOR_LICENCE_TYPE_AVATAR);
        }

        Integer agencyId = audit.getAgencyId();
        if(agencyId == null){
            //没有医院，默认为优先级最高的
            RecordAgency recordAgency = recordAgencyDao.findAllAgencysSorted().get(0);
            agencyId = recordAgency.getId();
        }
        if(isAudit){
            //更新互联网医院
            if(agencyId != null){
                DrRecordRelation recordRelation = doctorRecordRelationDao.getRecordRelationByDoctorId(doctorId);
                if(recordRelation != null){
                    if(!agencyId.equals(recordRelation.getAgencyId())){
                        recordRelation.setAgencyId(agencyId);
                        recordRelation.setChangedAt(new Date());
                        recordRelation.setChangedBy(operator);
                        doctorRecordRelationDao.update(recordRelation);
                    }
                }else{
                    recordRelation = new DrRecordRelation();
                    recordRelation.setAgencyId(agencyId);
                    recordRelation.setDoctorId(doctorId);
                    recordRelation.setCreatedAt(new Date());
                    recordRelation.setCreatedBy(operator);
                    doctorRecordRelationDao.save(recordRelation);
                }
            }
        }

        // 认证审核日志更新
        AuditLogs auditLogs = new AuditLogs();
        BeanUtil.copyProperties(audit, auditLogs);

        Date nowTime = new Date();
        auditLogs.setCreatedBy(operator);
        auditLogs.setChangedBy(operator);
        auditLogs.setChangedAt(nowTime);
        auditLogs.setCreatedAt(nowTime);
        auditLogDao.save(auditLogs);

        // 医生审核状态更新
        doctor.setStatus(auditStatus);
        doctor.setChangedAt(nowTime);
        doctorMapper.updateById(doctor);
//        doctorDao.update(doctor);
        LOGGER.info("更新医生:{} 认证审核状态:{}", doctorId, auditStatus);

        // 异步通知
        taskExecutor.execute(() -> {
            // 发送通知
            notifyService.notifyAuthStatusChange(doctorId, auditStatus, audit.getFailureReason());
            // 审核成功发送系统消息
            if (Doctor.AUTH_STATUS_SUCCESS == auditStatus) {
                SMSUtil.asyncSendSMS(doctor.getPhone(), SMSUtil.Template.AUDIT_PASS_TEMPLATE);
            } else if (Doctor.AUTH_STATUS_REJECTED == auditStatus) {
                SMSUtil.asyncSendSMS(doctor.getPhone(), SMSUtil.Template.AUDIT_NOTPASS_TEMPLATE);
            }
        });

    }

    @Override
    public void updateAuthAuditNew(String operator, DoctorInfoRequest audit) throws BusinessException {
        AuditRecordRequest auditRecord = audit.getAuditRecord();
        Integer status = auditRecord.getAuditStatus();

        Doctor doctor = this.getDoctor(auditRecord.getDoctorId());
        UserInformationStaging staging = userInformationStagingMapper.selectByUserIdAndUserTypeAndStagingStatus(doctor.getUcUserId(), UserTypeEnum.DOCTOR.getCode(), StagingSourceConstant.SOURCE_DOCTOR_AUTH, StagingStatusEnum.STAGING.getValue());
        Integer doctorStatus = doctor.getStatus();

        if (auditRecord.getAuditStatus() == Doctor.AUTH_STATUS_SUCCESS && Objects.equals(doctor.getHospitalId(), testHospitalId)) {
            log.info("auditStatus:{},doctorId:{},hospitalId:{},testHospitalId:{}", auditRecord.getAuditStatus(), doctor.getId(), doctor.getHospitalId().longValue(), testHospitalId);
            //测试医生标签
            //doctor.setType(1);
            audit.getDoctorBaseInfoVO().setType(1);
            doctorAssistantFeginClient.addwhiteList(doctor.getId(), doctor.getName(), 2);
        }

        // 前置校验
        if (ObjectUtil.equals(Doctor.AUTH_STATUS_SUCCESS, doctorStatus)) {
            // 认证通过，职业不允许修改（新老不一致报错）
            if (ObjectUtil.isNotNull(audit.getDoctorBaseInfoVO().getCareerType()) && ObjectUtil.isNotNull(audit.getOldDoctorBaseInfoVO().getCareerType())
                    && ObjectUtil.notEqual(audit.getDoctorBaseInfoVO().getCareerType(), audit.getOldDoctorBaseInfoVO().getCareerType())) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        }

        //判断是否有修改信息
        String auditContent = compareUtil.compareObjectForFieldInfo(audit.getDoctorBaseInfoVO(), audit.getOldDoctorBaseInfoVO(), Lists.newArrayList());

        //修改资料审核状态
        if (staging != null) {
            staging.setStagingStatus(AuditRecordRequest.isSuccess(status) ? StagingStatusEnum.STORED.getValue() : StagingStatusEnum.VOIDED.getValue());
            userInformationStagingMapper.updateById(staging);
        }

        //认证
        if (doctorStatus != Doctor.AUTH_STATUS_SUCCESS) {
            DoctorAuditParamBO auditParamBO = new DoctorAuditParamBO();
            auditParamBO.setAgencyId(audit.getDoctorBaseInfoVO().getAgencyId());
            auditParamBO.setDoctorId(auditRecord.getDoctorId());
            auditParamBO.setStatus(auditRecord.getAuditStatus());
            auditParamBO.setFailureReason(auditRecord.getAuditReason());
            this.updateAuthAudit(operator, auditParamBO);
            //存储日志
            sendLog(staging, audit, doctor, operator, "认证审核", false);
            audit.getDoctorBaseInfoVO().setStatus(auditRecord.getAuditStatus());
        }

        if (AuditRecordRequest.isSuccess(status)) {
            DoctorBaseInfoVO doctorBaseInfoVO = audit.getDoctorBaseInfoVO();
            //认证成功
            Hospital hospital = hospitalDao.get(doctorBaseInfoVO.getHospitalId());
            if (hospital == null) {
                LOGGER.warn("医生信息暂存参数不正确,paramBO:{}", JSONObject.toJSONString(doctorBaseInfoVO));
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            BeanUtils.copyProperties(doctorBaseInfoVO, doctor);
            doctor.setRecordStatus(doctorBaseInfoVO.getDoctorRecordStatus());
            // 如果认证，修改了职业，需要重置备案信息（已作废），并且老的职业不能为默认值0，防止重置备案信息
            if (ObjectUtil.notEqual(0, audit.getOldDoctorBaseInfoVO().getCareerType()) && ObjectUtil.notEqual(audit.getDoctorBaseInfoVO().getCareerType(), audit.getOldDoctorBaseInfoVO().getCareerType())) {
                log.info("认证修改了职业，需要重置备案信息, ucDoctorId:{}", doctor.getUcUserId());
                UserInformationStaging recordStaging = userInformationStagingMapper.selectByUserIdAndUserTypeAndStagingStatus(doctor.getUcUserId(), UserTypeEnum.DOCTOR.getCode(), StagingSourceConstant.SOURCE_DOCTOR_RECORD, StagingStatusEnum.STAGING.getValue());
                if (ObjectUtil.isNotNull(recordStaging)) {
                    recordStaging.setStagingStatus(StagingStatusEnum.VOIDED.getValue());
                    userInformationStagingMapper.updateById(recordStaging);
                }
                // 重置备案状态
                doctor.setRecordStatus(Doctor.RECORD_STATUS_NOT_APPLY);
            }
            if (ObjectUtil.isNotNull(doctorBaseInfoVO.getCityId()) && !doctorBaseInfoVO.getCityId().equals(hospital.getCityId())) {
                doctor.setCityId(hospital.getCityId());
            }
            Date date = new Date();
            doctor.setChangedAt(date);
            doctor.setChangedBy(operator);
            //更新照片
            Map<Integer, Licence> doctorLicence = licenceService.selectLicencesByType(doctor.getId(), DOCTOR_LICENCE_TYPE_AVATAR, DOCTOR_LICENCE_TYPE_EMCARD,
                    DOCTOR_LICENCE_TYPE_MEDICAL);
            //头像
            doctor.setHeadUrl(doctorBaseInfoVO.getHeadUrl().substring(prefixUrl.length()));
            Licence avatarLicence = doctorLicence.get(DOCTOR_LICENCE_TYPE_AVATAR);
            avatarLicence.setUrl(doctorBaseInfoVO.getHeadUrl().substring(prefixUrl.length()));
            drLicenceService.saveOrUpdateLicence(avatarLicence);
            //工作证
            Licence emCardLicence = doctorLicence.get(DOCTOR_LICENCE_TYPE_EMCARD);
            emCardLicence.setUrl(splitUrl(doctorBaseInfoVO.getEmCardUrl()));
            drLicenceService.saveOrUpdateLicence(emCardLicence);
            //执业证
            Licence medicalLicence = doctorLicence.get(DOCTOR_LICENCE_TYPE_MEDICAL);
            if (ObjectUtil.isNotNull(doctorBaseInfoVO.getMedical())) {
                // 医师执业证书（心理咨询师没有，进行兼容）
                medicalLicence.setUrl(splitUrl(doctorBaseInfoVO.getMedicalUrl()));
                // 执业证书编码
                medicalLicence.setNumber(doctorBaseInfoVO.getMedical().getNumber());
                drLicenceService.saveOrUpdateLicence(medicalLicence);
            }
            //临时职称
            if ((audit.getDoctorBaseInfoVO().getTitleId() / 10 != 0) && audit.getDoctorBaseInfoVO().getCareerType().equals(DoctorCareerTypeEnum.DOCTOR.getValue())) {
                doctor.setTitleId(audit.getDoctorBaseInfoVO().getTitleId() / 10);
                doctor.setTitleTemporary(YesNoEnum.YES.getValue());
            } else {
                doctor.setTitleId(audit.getDoctorBaseInfoVO().getTitleId());
                doctor.setTitleTemporary(YesNoEnum.NO.getValue());
            }
            if (doctor.getRecordStatus() == Doctor.RECORD_STATUS_SUCCESS && !audit.getDoctorBaseInfoVO().getName().equals(audit.getOldDoctorBaseInfoVO().getName())) {
                DrRecordRelation drRecordRelation = doctorRecordRelationDao.getRecordRelationByDoctorId(doctor.getId());
                if (drRecordRelation != null) {
                    //重新生成合同个人签章
                    esignApi.eSignRebuild(doctor.getId(), doctor.getName());
                    //重新生成处方签章
                    recomFeginClient.eSignSealModify(doctor.getId(), doctor.getName(), drRecordRelation.getAgencyId());
                }
            }
            buildDoctorName(doctor);
            doctorMapper.updateById(doctor);
            // 初始化生成医生默认的全局图文咨询费用和电话咨询费
            cureFeignPlus.initGlobalConsultFee(doctor.getUcUserId());
        }
        if (doctorStatus == Doctor.AUTH_STATUS_SUCCESS) {
            if (AuditRecordRequest.isSuccess(status)) {
                doctor.setAuthDataStatus(AuthDataStatusEnum.APPROVED.getValue());
            } else {
                doctor.setAuthDataStatus(AuthDataStatusEnum.NO_PASS.getValue());
            }

            if (StrUtil.isNotEmpty(auditContent)) {
                //存储日志
                sendLog(staging, audit, doctor, operator, auditContent,true);
            }
            buildDoctorName(doctor);
            doctorMapper.updateById(doctor);
            //推送系统通知
            pushNotice(auditRecord, doctor);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAuthStore(String operator, DoctorInfoParamBO paramBO) throws BusinessException {
        Long doctorId = paramBO.getDoctorId();
        Integer cityId = paramBO.getCityId();
        Integer hospitalId = paramBO.getHospitalId();
        Hospital hospital = hospitalDao.get(hospitalId);
        if (hospital == null){
            LOGGER.warn("医生信息暂存参数不正确,paramBO:{}", JSONObject.toJSONString(paramBO));
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Doctor doctor = this.getDoctor(doctorId);
        BeanUtils.copyProperties(paramBO, doctor);
        if (!cityId.equals(hospital.getCityId())){
            doctor.setCityId(hospital.getCityId());
        }
        Date date = new Date();
        doctor.setChangedAt(date);
        doctor.setChangedBy(operator);
        doctorMapper.updateById(doctor);
//        doctorDao.update(doctor);
        List<DrRecordRelation> drRecordRelations = drRecordRelationDao.getByDoctorId(doctorId);
        DrRecordRelation recordRelation;
        if (CollectionUtils.isNotEmpty(drRecordRelations)) {
            recordRelation = drRecordRelations.get(0);
        } else {
            recordRelation = new DrRecordRelation(doctorId, paramBO.getAgencyId());
        }
        recordRelation.setAgencyId(paramBO.getAgencyId());
        recordRelation.setChangedAt(date);
        recordRelation.setChangedBy(operator);
        drRecordRelationDao.saveOrUpdate(recordRelation);
    }


    /**
     * 资质校验
     *
     * @param doctorId 医生ID
     * @param types    资质类型
     *
     * @throws BusinessException 失败异常
     */
    private void validate(Long doctorId, Integer... types) throws BusinessException {
        // 缓存查询资质信息
        Map<Integer, Licence> licenceCatch = licenceDao.getLicenceByDoctorId(doctorId, types);

        for (int type : types) {
            switch (type) {
                // 执业资格证
                case Licence.DOCTOR_LICENCE_TYPE_MEDICAL:
                    Licence medicalLicence = licenceCatch.get(Licence.DOCTOR_LICENCE_TYPE_MEDICAL);
                    if (medicalLicence == null) {
                        LOGGER.warn("医生备案信息缺少执业资格证信息,doctorId:{}", doctorId);
                        throw new BusinessException(ExceptionCodes.CMS_DR_LICENC_FILE_WRONG);
                    }

                    // 执业资格证号
                    String medicalLicenceNumber = medicalLicence.getNumber();
                    validateMedicalLicenceNumber(medicalLicenceNumber);

                    // 执业资格证图片
                    String medicalLicenceUrl = medicalLicence.getUrl();
                    if (StringUtils.isEmpty(medicalLicenceUrl)) {
                        LOGGER.warn("医生备案信息缺少执业资格证信息,doctorId:{}", doctorId);
                        throw new BusinessException(ExceptionCodes.CMS_DR_LICENC_FILE_WRONG);
                    }
                    break;

                // 身份证
                case Licence.DOCTOR_LICENCE_TYPE_IDCARD:
                    Licence idCard = licenceCatch.get(Licence.DOCTOR_LICENCE_TYPE_IDCARD);
                    if (idCard == null) {
                        throw new BusinessException(ExceptionCodes.CMS_DR_RECORD_ID_FILE_WRONG);
                    }

                    String number = idCard.getNumber();
                    if (StringUtils.isEmpty(number)) {
                        throw new BusinessException(ExceptionCodes.CMS_DR_RECORD_ID_NUMBER_WRONG);
                    }
                    if (!IdcardUtils.validateCard(number)) {
                        LOGGER.warn("医生备案信息身份证号错误,doctorId:{}", doctorId);
                        throw new BusinessException(ExceptionCodes.CARD_ID_NUM_INVALID);
                    }

                    String url = idCard.getUrl();
                    if (StringUtils.isEmpty(url) || url.split(",").length != 2) {
                        LOGGER.warn("医生备案信息身份证照片不完整,doctorId:{}", doctorId);
                        throw new BusinessException(ExceptionCodes.CMS_DR_RECORD_ID_FILE_WRONG);
                    }
                    break;

                // 个人照片
                case Licence.DOCTOR_LICENCE_TYPE_AVATAR:
                    Licence avatar = licenceCatch.get(Licence.DOCTOR_LICENCE_TYPE_AVATAR);
                    if (avatar == null || StringUtils.isEmpty(avatar.getUrl())) {
                        LOGGER.warn("医生认证个人照片不存在,doctorId:{}", doctorId);
                        throw new BusinessException(ExceptionCodes.PARAM_ERROR_AUTH_FILE_EMPTY);
                    }

                    // 工作证
                case Licence.DOCTOR_LICENCE_TYPE_EMCARD:
                    Licence emcard = licenceCatch.get(Licence.DOCTOR_LICENCE_TYPE_AVATAR);
                    if (emcard == null || StringUtils.isEmpty(emcard.getUrl())) {
                        LOGGER.warn("医生认证个人照片不存在,doctorId:{}", doctorId);
                        throw new BusinessException(ExceptionCodes.PARAM_ERROR_AUTH_FILE_EMPTY);
                    }
                default:
            }
        }

    }

    @Override
    public void saveRecordInfo(String operator, RecordParamAuditBO audit,boolean isAgreeRecord) throws BusinessException {
        Long doctorId = audit.getDoctorId();
        Doctor doctor = this.getDoctor(doctorId);
        Integer status = audit.getStatus();
        if(!isAgreeRecord){
            Integer recordStatus = doctor.getRecordStatus();

            if (Doctor.RECORD_STATUS_SUCCESS == recordStatus) {
                LOGGER.warn("医生已备案通过，不可以修改备案状态 doctorId:{}", doctorId);
                throw new BusinessException(ExceptionCodes.CMS_DR_RECORD_CAN_NOT_CHANGE);
            }

            // 如果备案通过则校验资质
            if (Doctor.RECORD_STATUS_SUCCESS == status && Doctor.AUTH_STATUS_SUCCESS != doctor.getStatus()) {
                LOGGER.warn("医生没有认证通过，不能审核备案通过 doctorId:{}", doctorId);
                throw new BusinessException(ExceptionCodes.WITHDRAWALS_CERT_NOT_COMPLETED);
            }

            // 如果备案通过则校验资质
            if (Doctor.RECORD_STATUS_SUCCESS == status) {
                LOGGER.info("认证通过校验资质信息  doctorId:{}", doctorId);
                // NOTE: 备案流程中医师执业证书上传改为可选
                this.validate(doctorId, Licence.DOCTOR_LICENCE_TYPE_IDCARD);
                // 注册电子签名用户
                recomFeginClient.esignDoctorAdd(doctorId);
                try {
                    esignApi.eSignPersonalAdd(doctorId, 1);
                } catch (Exception e) {
                    LOGGER.error("生成医生个人电子签章异常 doctorId:{}", doctorId, e);
                    systemAlarmProducer.sendSystemAlarm("doctorId:"+ doctorId +"备案成功生成医生个人电子签章", "/health-finance/inner/esign/personal/add", e.getMessage(), 1);
                }
            }

            // 更新医生备案状态
            doctor.setRecordStatus(status);
            doctor.setChangedAt(new Date());
            doctorMapper.updateById(doctor);
//            doctorDao.update(doctor);

            // 异步处理
            taskExecutor.execute(() -> {
                // 备案通知
                try {
                    notifyService.notifyRecordStatusChange(doctorId, status, audit.getFailureReason());
                } catch (BusinessException e) {
                    LOGGER.error("医生ID:{} 备案通知异常", doctorId, e);
                }
            });
        }
        // 添加操作日志
        this.addRecordLog(doctorId, status, operator, audit.getFailureReason());

    }

    /**
     * 医生备案日志记录
     *
     * @param doctorId      医生ID
     * @param recordStatus  备案状态
     * @param operator      操作人
     * @param failureReason 审核不通过原因
     */
    private void addRecordLog(long doctorId, int recordStatus, String operator, String failureReason) {
        DrAccountOperateLog drAccountOperateLog = new DrAccountOperateLog();
        drAccountOperateLog.setDoctorId(doctorId);
        drAccountOperateLog.setStatus(recordStatus);

        // 审核失败
        if (Doctor.RECORD_STATUS_FAIL == recordStatus) {
            drAccountOperateLog.setReason(failureReason);
        }
        drAccountOperateLog.setCreatedAt(new Date());
        drAccountOperateLog.setCreatedBy(operator);

        accountOperateLogDao.save(drAccountOperateLog);
        LOGGER.info("操作人:{} 医生ID:{} 备案日志记录成功  {} ", operator, doctorId, recordStatus);
    }

    /**
     * 获取医生信息
     *
     * @param doctorId 医生ID
     */
    private Doctor getDoctor(Long doctorId) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = this.doctorDao.get(doctorId);
        if (doctor == null) {
            LOGGER.warn("医生不存在 ID:{}", doctorId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        // 账户已禁用
        if (PropertyValueConstants.PATIENT_ACCOUNT_STATUS_DISABLED == doctor.getAccountStatus()) {
            throw new BusinessException(ExceptionCodes.USER_NOT_NOMAL);
        }
        return doctor;
    }

    /**
     * 校验执业资格证号长度
     *
     * @param medicalLicenceNumber 执业资格证号
     *
     * @throws BusinessException 该医生正在进行互联网医院备案审核，请输入执业资格证号码
     * @Author 王泽浩
     * @Date 2017年08月21日
     * @since 2.6.9
     */
    public static void validateMedicalLicenceNumber(String medicalLicenceNumber) throws BusinessException {
        // 执业资格证号
        if (StringUtils.isEmpty(medicalLicenceNumber)) {
            LOGGER.warn("医生备案信息缺少执业资格证信息");
            throw new BusinessException(ExceptionCodes.CMS_DR_LICENC_NUMBER_WRONG);
        }

        int length = medicalLicenceNumber.length();
        if (length == 0 || length > 27) {
            LOGGER.warn("医生职业资格证号格式不对,medicalLicenceNumber:{} length:{}", medicalLicenceNumber, length);
            throw new BusinessException(ExceptionCodes.CMS_DR_LICENC_NUMBER_WRONG);
        }
    }


    private String splitUrl(String pathUrl) {
        if (pathUrl != null) {
            pathUrl = pathUrl.substring(1, pathUrl.length() - 1);
            if (StrUtil.isNotEmpty(pathUrl) && pathUrl.length() > prefixUrl.length() + 1) {
                String[] urlArray = pathUrl.trim().split(StrUtil.COMMA);
                String str = StrUtil.EMPTY;
                for (int i = urlArray.length - 1; i >= 0; i--) {
                    str = urlArray[i].trim().substring(prefixUrl.length()) + StrUtil.COMMA + str;
                }
                return str.substring(0, str.length() - 1);
            }
        }
        return StrUtil.EMPTY;
    }

    private final String AUTH_SUCCESS = DoctorNoticePushContentTemplate.DYNAMIC_AUTH_RECORD_DATA_SUCCESS;
    private final String AUTH_FAIL= DoctorNoticePushContentTemplate.DYNAMIC_AUTH_RECORD_DATA_FAIL;

    private void pushNotice(AuditRecordRequest auditRecord,Doctor doctor) {

        String title = AUTH_SUCCESS;
        if (!AuditRecordRequest.isSuccess(auditRecord.getAuditStatus())) {
            title = String.format(AUTH_FAIL, auditRecord.getAuditReason());
        }
        NoticePushMqRequest noticePushMqRequest = new NoticePushMqRequest();

        noticePushMqRequest.setNoticeTypeId(NoticeTypeEnum.NOTICETYPE_DYNAMIC.getCode())
                .setUcUserIdList(Lists.newArrayList(doctor.getUcUserId()))
                .setNoticeDetailTitle(title)
                .setNoticeDetailSource(NoticeSystemTypeEnum.ACCOUNT_INFORMATION.getDes())
                .setNoticeDetailSendTime(new Date());
        BaseMessage baseMessage = this.getMessageBaseMqMsgInstance(noticePushMqRequest);
        mqMessageHandler.sendMsg(messageDoctorNoticeTopic, messageDoctorNoticeTag, baseMessage);
    }

    public BaseMessage getMessageBaseMqMsgInstance(NoticePushMqRequest noticePushMqRequest) {
        BaseMessage baseMessage = new BaseMessage();
        String content = JSONUtil.toJsonStr(noticePushMqRequest);
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        return baseMessage;
    }

    private void sendLog(UserInformationStaging staging, DoctorInfoRequest audit, Doctor doctor, String operator, String auditContent, Boolean stagingFlag) {
        AuditRecordRequest auditRecord = audit.getAuditRecord();
        Integer status = auditRecord.getAuditStatus();

        //判断审核状态,审核日志
        AuditRecordLogs auditRecordLogs = cn.hutool.core.bean.BeanUtil.toBean(auditRecord, AuditRecordLogs.class);

        auditRecordLogs.setAuditType(AuditTypeEnum.AUTH.getCode());
        Integer auditStatus = doctor.getStatus() != Doctor.AUTH_STATUS_SUCCESS ? auditRecordLogs.getAuditStatus() :
                AuditRecordRequest.isSuccess(status) ? AuditStatusEnum.DATA_PASS.getCode() : AuditStatusEnum.DATA_FAIL.getCode();
        auditRecordLogs.setAuditStatus(auditStatus);
        auditRecordLogs.setAuditReason(AuditRecordRequest.isSuccess(status) ? stagingFlag ? staging == null ? "资料更新" : "已审核" : "认证审核" : auditRecord.getAuditReason());
        auditRecordLogs.setAuditContent(auditContent);
        auditRecordLogs.setCreatedBy(operator);
        auditRecordLogs.setChangedBy(operator);
        auditRecordLogsMapper.insert(auditRecordLogs);

        //未读
        Long ucAssistantId = bsUserDoctorMapper.getUcAssistantIdByDoctorId(doctor.getId());
        NoticePush noticePush = new NoticePush();
        noticePush.setSendUcUserId(doctor.getUcUserId());
        noticePush.setSendUcUserType(AccountTypeEnum.DOCTOR.getValue());
        noticePush.setUcUserId(ucAssistantId);
        noticePush.setAccountType(AccountTypeEnum.ASSISTANT.getValue());
        noticePush.setSource(NoticePushConstant.SOURCE_DOCTOR_RECORD);
        noticePush.setBusinessId(auditRecordLogsMapper.getId(doctor.getId(), AuditTypeEnum.AUTH.getCode()).toString());
        noticePush.setIsRead(YesNoEnum.NO.getValue());
        noticePush.setCreatedBy(doctor.getId());
        noticePush.setCreatedAt(new Date());
        noticePush.setChangeBy(doctor.getId());
        noticePush.setChangeAt(new Date());
        noticePush.setDeleteFlag(YesNoEnum.NO.getValue());
        String content = JSONUtil.toJsonStr(noticePush);

        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(content);
        mqMessageHandler.sendMsg(noticePushConfig.getNoticePushTopic(), noticePushConfig.getNoticePushTag(), baseMessage);
    }

    private void buildDoctorName(Doctor doctor){
        if (Objects.nonNull(doctor)&&Objects.nonNull(doctor.getName())){
            doctor.setFirstNamePinyin(PinyinUtil.getFirstLetter(doctor.getName(),"").toUpperCase());
            doctor.setFullNamePinyin(PinyinUtil.getPinyin(doctor.getName(), ""));
        }
    }
}
