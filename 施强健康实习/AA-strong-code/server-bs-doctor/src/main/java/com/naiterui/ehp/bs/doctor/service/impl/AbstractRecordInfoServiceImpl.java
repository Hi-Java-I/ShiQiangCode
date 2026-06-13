package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.constant.StagingSourceConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.finance.remote.api.EsignApi;
import com.drstrong.health.finance.remote.api.TaxStatusRemoteApi;
import com.drstrong.health.imapi.domain.dto.CommonCreateGroupDTO;
import com.drstrong.health.imapi.domain.dto.DoctorDaGroupDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.vo.DoctorDaGroupVO;
import com.drstrong.health.imapi.domain.vo.GroupVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.log.model.constant.NoticePushConstant;
import com.drstrong.health.message.mq.constant.DoctorNoticePushContentTemplate;
import com.drstrong.health.message.mq.enums.NoticeSystemTypeEnum;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.third.party.model.verify.huawei.request.IDCardOcrRequest;
import com.drstrong.health.third.party.model.verify.huawei.response.HuaweiCloudResponse;
import com.drstrong.health.third.party.remote.api.verify.huawei.HuaweiCloudRemoteApi;
import com.drstrong.health.user.api.ErpFacade;
import com.drstrong.health.user.dto.StaffInfoDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.domain.City;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.context.SpringContextHolder;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.doctor.config.NoticePushConfig;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.domain.*;
import com.naiterui.ehp.bs.doctor.enums.StagingStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.UserTypeEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.mapper.AuditRecordLogsMapper;
import com.naiterui.ehp.bs.doctor.mapper.BsUserDoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.UserInformationStagingMapper;
import com.naiterui.ehp.bs.doctor.mq.SystemAlarmProducer;
import com.naiterui.ehp.bs.doctor.remote.pro.ImGroupApiPlus;
import com.naiterui.ehp.bs.doctor.remote.pro.ImServiceApiPlus;
import com.naiterui.ehp.bs.doctor.remote.pro.UcUserFacadePlus;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.service.notify.INotifyService;
import com.naiterui.ehp.bs.doctor.service.user.ILicenceService;
import com.naiterui.ehp.bs.doctor.utils.*;
import com.naiterui.ehp.bs.doctor.vo.AuditRecordRequest;
import com.naiterui.ehp.bs.doctor.vo.record.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.naiterui.ehp.bp.domain.Licence.DOCTOR_LICENCE_TYPE_IDCARD;
import static com.naiterui.ehp.bp.domain.Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE;
import static com.naiterui.ehp.bs.doctor.constants.DoctorConstants.DOCTOR_ASSISTANT_TELEPHONE;
import static com.naiterui.ehp.bs.doctor.constants.DoctorConstants.DOCTOR_DA_GROUP_AUDITMSG;

/**
 * @author guoyongxiang
 * @date 2020/2/17 16:54
 * @since 1.0.0
 */
@Service
@Slf4j
public abstract class AbstractRecordInfoServiceImpl implements IRecordInfoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractRecordInfoServiceImpl.class);
    /**
     * 线程池：<code>taskExecutor</code>
     */
    private static TaskExecutor taskExecutor = SpringContextHolder.getBean(TaskExecutor.class);

    @Autowired
    private INotifyService notifyService;
    @Autowired
    private IRecordUserInfoDao recordUserInfoDao;
    @Autowired
    private IRecordWorkInfoDao recordWorkInfoDao;
    @Autowired
    private IRecordWorkContractDao recordWorkContractDao;
    @Autowired
    private ICityDao cityDao;
    @Autowired
    private IStandardDictDao standardDictDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private BsUserDoctorMapper bsUserDoctorMapper;
    @Autowired
    private ISupervisePlatformService supervisePlatformService;
    @Autowired
    private RecomFeginClient recomFeginClient;
    @Autowired
    private IDoctorRecordRelationDao recordRelationDao;
    @Autowired
    private AuditRecordLogsMapper auditRecordLogsMapper;
    @Autowired
    private UserInformationStagingMapper userInformationStagingMapper;
    @Autowired
    private CompareUtil compareUtil;
    @Autowired
    private ILicenceService licenceService;
    @Autowired
    private IDrLicenceService drLicenceService;
    @Resource
    private TaxStatusRemoteApi taxStatusRemoteApi;
    @Autowired
    private MqMessageHandler mqMessageHandler;
    @Resource
    private ErpFacade erpInfo;
    @Resource
    private NoticePushConfig noticePushConfig;
    @Resource
    private HuaweiCloudRemoteApi huaweiCloudRemoteApi;

    @Resource
    private ImGroupApiPlus imGroupApiPlus;

    @Resource
    private UcUserFacadePlus userFacadePlus;

    @Resource
    private ImServiceApiPlus imServiceApiPlus;

    @Value("${message.notice.topic}")
    private String messageDoctorNoticeTopic;
    @Value("${message.notice.doctor.tag}")
    private String messageDoctorNoticeTag;
    @Value("${record.export.limit.days:-10}")
    private Integer limitDays;
    @Value("#{'${record.export.status:1,2,4,5}'.split(',')}")
    private List<Integer> exportStatus;
    @Value("${erp.page.size:300}")
    private Integer pagingErp;


    @Autowired
    @Qualifier("recordInfoDoctorServiceImpl")
    private RecordInfoDoctorServiceImpl recordInfoDoctorService;

    private static final String USER_TYPE_DR_PRE = "DR";
    private static final String USER_TYPE_PH_PRE = "PH";

    public static final String TITLE_SUFFIX = "专用章";
    public static final String HOSPITAL_NAME = "海南施强互联网医院";

    @Autowired
    private EsignApi esignApi;

    @Autowired
    private SystemAlarmProducer systemAlarmProducer;

    @Autowired
    private IAuditMsgService auditService;
    @Override
    public void  updateUserInfo(RecordInfoVO recordInfoVO, String operator) throws BusinessException {
        ReocrdUserBaseInfoVO baseInfoVO = recordInfoVO.getUserBaseInfo();
        // 更新用户基础信息
        String userCode = this.updateBaseInfo(recordInfoVO, operator);
        Long doctorId = baseInfoVO.getUserId();

        //医生是否是桐庐
        DrRecordRelation recordRelation = recordRelationDao.getRecordRelationByDoctorId(doctorId);
        if (null == recordRelation){
            return;
        }
        //更新互联网医院
        if (recordInfoVO.getUserBaseInfo().getAgencyId() != null){
            recordRelation.setAgencyId(recordInfoVO.getUserBaseInfo().getAgencyId());
            recordRelationDao.update(recordRelation);
        }

        boolean isTonglu = AgencyContant.TONGLU_AGENCY.equals(recordRelation.getAgencyId()) && RecordInfoVO.ACTION_TONGLU_AGREE_RECORD.equals(recordInfoVO.getAction()) && RecordUserInfo.USER_TYPE_DR.equals(baseInfoVO.getUserType());
        //是否我司同意医生备案
        boolean isArgeeRecord = RecordInfoVO.ACTION_AGREE_RECORD.equals(recordInfoVO.getAction()) && RecordUserInfo.USER_TYPE_DR.equals(baseInfoVO.getUserType());
        // 更新用户详细信息
        this.updateRecordUserInfo(baseInfoVO.getUserId(), baseInfoVO.getUserType(), recordInfoVO.getUserInfo(), operator,isArgeeRecord,isTonglu);

        // 更新工作经历
        this.updateRecordWorkInfo(userCode, recordInfoVO.getWorkInfos(), operator);

        // 更新聘任合同
        this.updateRecordWorkContract(userCode, recordInfoVO.getWorkContracts(), operator);

        //同意医生备案
        if(isArgeeRecord || isTonglu){
            if(!isTonglu){
                //标志医生同意备案
                RedisUtils.set(PropertyValueConstants.DOCTOR_AGREE_RECORD + doctorId,1); 
            }
            doctorDao.updateDoctorRecordStatus(doctorId,RecordInfoVO.ACTION_AGREE_RECORD,operator);
            // 注册电子签名用户
            recomFeginClient.esignDoctorAdd(baseInfoVO.getUserId());
            try {
                esignApi.eSignPersonalAdd(doctorId, baseInfoVO.getDoctorType(), recordRelation.getAgencyId());
            } catch (Exception e) {
                LOGGER.error("生成医生个人电子签章异常 doctorId:{}", doctorId, e);
                systemAlarmProducer.sendSystemAlarm("doctorId:"+ doctorId +"备案成功生成医生个人电子签章", "/health-finance/inner/esign/personal/add", e.getMessage(), 1);
            }
            // 异步处理
            taskExecutor.execute(() -> {
                // 备案通知
                try {
                    notifyService.notifyRecordStatusChange(doctorId, RecordUserInfo.STATUS_SUBMIT, null);
                } catch (BusinessException e) {
                    LOGGER.error("医生ID:{} 备案通知异常", doctorId, e);
                }
            });
            return;
        }
        
        if(RecordInfoVO.ACTION_APPLY_RECORD.equals(recordInfoVO.getAction()) && RecordUserInfo.USER_TYPE_DR.equals(baseInfoVO.getUserType()) && !isTonglu){
            RecordUserInfo userInfo = this.recordUserInfoDao.findByUserIdAndUserType(baseInfoVO.getUserId(), RecordUserInfo.USER_TYPE_DR);
            if(RecordUserInfo.STATUS_UNAPPLY.equals(userInfo.getStatus()) || RecordUserInfo.STATUS_FAILED.equals(userInfo.getStatus()) || RecordUserInfo.STATUS_HANG.equals(userInfo.getStatus()) || RecordUserInfo.STATUS_SUBMIT.equals(userInfo.getStatus())){
                LOGGER.info("提交备案平台 userCode:{}, name:{}, operator:{}", userCode, baseInfoVO.getName(), operator);
                this.supervisePlatformService.syncRecordInfo(userCode, baseInfoVO.getUserType(), recordInfoVO);
                userInfo.setStatus(RecordUserInfo.STATUS_APPLYING);
                userInfo.setChangedAt(new Date());
                userInfo.setChangedBy(operator);
                this.recordUserInfoDao.update(userInfo);
            }
        }
    }

    @Override
    public void updateUserInfoNew(RecordRequest recordInfo, String operator) throws BusinessException {
        AuditRecordRequest auditRecord = recordInfo.getAuditRecord();
        Integer status = auditRecord.getAuditStatus();

        Doctor doctor = doctorDao.get(auditRecord.getDoctorId());
        UserInformationStaging staging = userInformationStagingMapper.selectByUserIdAndUserTypeAndStagingStatus(doctor.getUcUserId(), UserTypeEnum.DOCTOR.getCode(), StagingSourceConstant.SOURCE_DOCTOR_RECORD, StagingStatusEnum.STAGING.getValue());

        if (doctor.getStatus() != Doctor.AUTH_STATUS_SUCCESS) {
            throw new BusinessException(ExceptionCodes.FAILED, "该用户认证审核未通过，请先通过认证审核");
        }
        if (doctor.getRecordStatus() != Doctor.RECORD_STATUS_SUCCESS) {
            RecordInfoVO recordInfoVO = recordInfo.getRecordInfoVO();
            if (AuditRecordRequest.isSuccess(status)) {
                log.info("审核备案通过，doctorId:{}", doctor.getId());
                //备案
                this.updateUserInfo(recordInfoVO, operator);
                Doctor finalDoctor = doctor;
                ThreadUtil.execAsync(() -> {
                    filingApprovedCreateDaGroup(status, finalDoctor);
                });
            } else {
                doctor.setRecordStatus(Doctor.RECORD_STATUS_FAIL);
                doctorMapper.updateById(doctor);
                // 异步处理
                taskExecutor.execute(() -> {
                    // 备案通知
                    try {
                        notifyService.notifyRecordStatusChange(auditRecord.getDoctorId(), RecordUserInfo.STATUS_FAILED, auditRecord.getAuditReason());
                    } catch (BusinessException e) {
                        LOGGER.error("医生ID:{} 备案通知异常", auditRecord.getDoctorId(), e);
                    }
                });
            }
            //存储日志
            sendLog(staging, recordInfo, doctor, operator, "备案审核", false);
            return;
        }
        //判断是否有修改信息
        String auditContent = buildAuditContent(recordInfo);

        //修改资料审核状态
        if (staging != null) {
            staging.setStagingStatus(AuditRecordRequest.isSuccess(status) ? StagingStatusEnum.STORED.getValue() : StagingStatusEnum.VOIDED.getValue());
            userInformationStagingMapper.updateById(staging);
        }
        if (AuditRecordRequest.isSuccess(status)) {
            RecordInfoVO recordInfoVO = recordInfo.getRecordInfoVO();
            recordInfoVO.setAction(RecordInfoVO.ACTION_TEMP_SAVE);
            //备案
            this.updateUserInfo(recordInfoVO, operator);
            doctor = doctorMapper.selectById(auditRecord.getDoctorId());
            //更新照片
            Map<Integer, Licence> doctorLicence = licenceService.selectLicencesByType(doctor.getId(), DOCTOR_LICENCE_TYPE_IDCARD, DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE);
            //身份证
            Licence idCardLicence = doctorLicence.get(DOCTOR_LICENCE_TYPE_IDCARD);
            idCardLicence.setUrl(splitUrl(recordInfoVO.getUserBaseInfo().getIdCardUrls()));
            if (CollectionUtil.isNotEmpty(recordInfoVO.getUserBaseInfo().getIdCardUrls()) && recordInfoVO.getUserBaseInfo().getIdCardUrls().size() == 2) {
                String idCardUp = recordInfoVO.getUserBaseInfo().getIdCardUrls().get(0);
                String idCardDown = recordInfoVO.getUserBaseInfo().getIdCardUrls().get(1);
                HuaweiCloudResponse.IdCard idCard = Optional.ofNullable(this.huaweCloudOcr(doctor.getId(), idCardUp, idCardDown))
                        .map(Result::getData).orElse(new HuaweiCloudResponse.IdCard());
                log.info("身份证图片获取信息idCard:{}", idCard);
                idCardLicence.setValidStartTime(Optional.ofNullable(idCard.getValidFrom())
                        .map(DateUtil::parseDate).orElse(null));
                idCardLicence.setValidEndTime(Optional.ofNullable(idCard.getValidTo())
                        .map(to -> "长期".equals(to) ? DateUtil.parseDate("2999-01-01") : DateUtil.parseDate(to)).orElse(null));
            }

            drLicenceService.saveOrUpdateLicence(idCardLicence);
            //资格证
            Licence qualificationLicence = doctorLicence.get(DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE);
            qualificationLicence.setUrl(splitUrl(recordInfoVO.getUserBaseInfo().getCertUrls()));
            drLicenceService.saveOrUpdateLicence(qualificationLicence);
            if (!recordInfo.getRecordInfoVO().getUserBaseInfo().getAgencyId().equals(recordInfo.getOldRecordInfoVO().getUserBaseInfo().getAgencyId())) {
                //重新生成处方签章
                recomFeginClient.eSignSealModify(doctor.getId(), doctor.getName(), recordInfo.getRecordInfoVO().getUserBaseInfo().getAgencyId());
                //变更企业
                taxStatusRemoteApi.agencyModify(doctor.getUcUserId(), recordInfo.getRecordInfoVO().getUserBaseInfo().getAgencyId());
            }
            doctor.setRecordDataStatus(RecordDataStatusEnum.APPROVED.getValue());
        } else {
            doctor.setRecordDataStatus(RecordDataStatusEnum.NO_PASS.getValue());
        }

        if (StrUtil.isNotEmpty(auditContent)) {
            //存储日志
            sendLog(staging, recordInfo, doctor, operator, auditContent, true);
        }
        doctorMapper.updateById(doctor);
        pushNotice(auditRecord, doctor);
    }

    /**
     * 根据身份证图片获取身份证信息
     */
    private Result<HuaweiCloudResponse.IdCard> huaweCloudOcr(Long userId, String idCardUp, String idCardDown) {
        Result<HuaweiCloudResponse.IdCard> result = null;
        try {
            IDCardOcrRequest idCardOcrRequest = new IDCardOcrRequest();
            idCardOcrRequest.setUcUserId(userId);
            idCardOcrRequest.setIdCardUp(this.downloadUrlBase64(ImageUrlUtil.genFilePath(idCardUp)));
            idCardOcrRequest.setIdCardDown(this.downloadUrlBase64(ImageUrlUtil.genFilePath(idCardDown)));
            result = huaweiCloudRemoteApi.idCardOcrNew(idCardOcrRequest);
        } catch (com.drstrong.health.common.exception.BusinessException e) {
            LOGGER.error("调用华为OCR Exception userId:{}", userId, e);
            systemAlarmProducer.sendSystemAlarm("doctorId:" + userId + "医生申请备案身份证OCR识别", "华为云身份认证", e.getMessage(), 1);
        }
        return result;
    }

    public String downloadUrlBase64(String url) {
        byte[] bytes = HttpUtil.downloadBytes(url);
        return Base64.encode(bytes);
    }

    @Override
    public void saveCallback(RecordResultVO resultVO) throws BusinessException {
        // 校验账户信息
        boolean verify = this.supervisePlatformService.callbackVerify(resultVO.getHisId(), resultVO.getUname(), resultVO.getPwd());
        if(!verify){
            LOGGER.warn("备案平台回调，账户信息校验失败 hisId:{}, uname:{}, pwd:{}", resultVO.getHisId(), resultVO.getUname(), resultVO.getPwd());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 更新审核状态
        List<RecordAuditResultVO> auditResultVOS = null;
        try {
            auditResultVOS = JacksonMapper.toList(resultVO.getData(), RecordAuditResultVO.class);
        } catch (IOException e) {
            LOGGER.error("备案平台回调 json解析异常 data:{}", resultVO.getData(), e);
            throw new BusinessException(ExceptionCodes.JSON_ERROR);
        }
        for(RecordAuditResultVO auditVO : auditResultVOS){
            String userCode = auditVO.getIn_doc_code();

            Integer status;
            switch (auditVO.getRecord_flag()){
                case RecordAuditResultVO.RECORD_FLAG_PASS :
                    status = RecordUserInfo.STATUS_PASS;
                    break;
                case RecordAuditResultVO.RECORD_FLAG_FAILED :
                    status = RecordUserInfo.STATUS_FAILED;
                    break;
                case RecordAuditResultVO.RECORD_FLAG_HANG :
                    status = RecordUserInfo.STATUS_HANG;
                    LOGGER.warn("备案平台回调，用户审核状态挂起 userCode:{}", userCode);
                    break;
                default:
                    LOGGER.warn("备案平台回调，未知状态 userCode:{}, record_flag:{}", userCode, auditVO.getRecord_flag());
                    throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }

            RecordUserInfo userInfo = this.recordUserInfoDao.findByUserCode(userCode);
            if(userInfo == null){
                LOGGER.warn("备案平台回调，用户不存在 userCode:{}, record_flag:{}", userCode, auditVO.getRecord_flag());
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            userInfo.setStatus(status);
            userInfo.setChangedAt(new Date());
            userInfo.setChangedBy("监管平台");
            this.recordUserInfoDao.update(userInfo);
            if(RecordUserInfo.USER_TYPE_DR.equals(userInfo.getUserType())){
                recordInfoDoctorService.updateCallbackAfter(userInfo);
            }else{
                // TODO 药师
            }
        }
    }

    @Override
    public void saveToRecord(String operator, List<RecordInfoVO> docDatalist) throws BusinessException {
        Set<Long> doctorIdSet = new HashSet<>();
        docDatalist.forEach(d -> {
            Long userId = d.getUserBaseInfo().getUserId();
            if (userId != null) {
                doctorIdSet.add(userId);
            }
        });

        //桐庐医生
        List<DrRecordRelation> recordRelationByDoctorIds = recordRelationDao.getRecordRelationByDoctorIds(doctorIdSet);
        //判断医生是否为桐庐
        List<Long> tongluDocList = recordRelationByDoctorIds.stream().filter(r -> r.getAgencyId() == 2).filter(r -> doctorIdSet.contains(r.getDoctorId())).map(DrRecordRelation::getDoctorId).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(tongluDocList)){
            String joinDoc = StringUtils.join(tongluDocList, ",");
            throw new BusinessException(500,"以下用户状态不符合上传备案平台要求：" + joinDoc);
        }
        List<RecordUserInfo> userInfolist = this.recordUserInfoDao.findListByUserIdAndUserType(doctorIdSet);
        
        for (RecordUserInfo user : userInfolist) {
            Integer status = user.getStatus();
            Long userId = user.getUserId();
            String userCode = user.getUserCode();
            //状态为6
            if (status != null && status == 6) {
                for (RecordInfoVO info : docDatalist) {
                    Long baseUserId = info.getUserBaseInfo().getUserId();
                    if (baseUserId.equals(userId)) {
                        RecordUserInfoVO userInfoVO = info.getUserInfo();
                        if(userInfoVO.getCityId() != null){
                            City city = cityDao.get(userInfoVO.getCityId());
                            String cityName =  city.getParentName() + city.getName();
                            cityName = cityName.replaceAll(",", "").replaceAll("中国", "");
                            userInfoVO.setAddress(cityName);
                        }
                        this.supervisePlatformService.syncRecordInfo(userCode, RecordUserInfo.USER_TYPE_DR, info);
                        user.setStatus(RecordUserInfo.STATUS_APPLYING);
                        user.setChangedAt(new Date());
                        user.setChangedBy(operator);
                        this.recordUserInfoDao.update(user);
                    } 
                }
            }else{
                throw new BusinessException(500,"以下用户状态不符合上传备案平台要求：" + userId);
            }
        }
    }

    @Override
    public void uploadToAgreeRecord(String operator, List<Long> docDatalist) throws BusinessException {
        for(Long doctorId : docDatalist){
            RedisUtils.set(PropertyValueConstants.DOCTOR_AGREE_RECORD + doctorId,1);
            doctorDao.updateDoctorRecordStatus(doctorId,RecordInfoVO.ACTION_AGREE_RECORD,operator);
            // 注册电子签名用户
            recomFeginClient.esignDoctorAdd(doctorId);
            try {
                esignApi.eSignPersonalAdd(doctorId, 1);
            } catch (Exception e) {
                LOGGER.error("生成医生个人电子签章异常 doctorId:{}", doctorId, e);
                systemAlarmProducer.sendSystemAlarm("doctorId:"+ doctorId +"备案成功生成医生个人电子签章", "/health-finance/inner/esign/personal/add", e.getMessage(), 1);
            }
            // 异步处理
            taskExecutor.execute(() -> {
                // 备案通知
                try {
                    notifyService.notifyRecordStatusChange(doctorId, RecordUserInfo.STATUS_SUBMIT, null);
                } catch (BusinessException e) {
                    LOGGER.error("医生ID:{} 备案通知异常", doctorId, e);
                }
            });
            LOGGER.info("同意备案成功：" + JSON.toJSONString(docDatalist));
        }
    }

    @Override
    public List<AuditRecordVOForCms> getAuditRecordLogs(Long doctorId, Integer auditType, List<Long> auditStatusList) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(auditStatusList).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        LambdaQueryWrapper<AuditRecordLogs> queryWrapper = Wrappers.<AuditRecordLogs>lambdaQuery()
                .eq(AuditRecordLogs::getDoctorId, doctorId)
                .eq(AuditRecordLogs::getAuditType, auditType)
                .in(AuditRecordLogs::getAuditStatus, auditStatusList)
                .orderByDesc(AuditRecordLogs::getCreatedAt);
        List<AuditRecordLogs> auditRecordLogs = auditRecordLogsMapper.selectList(queryWrapper);
        List<AuditRecordVOForCms> auditRecordVOForCmsList = new ArrayList<>();
        for (AuditRecordLogs auditRecordLog : auditRecordLogs) {
            AuditRecordVOForCms auditRecordVOForCms = BeanUtil.toBean(auditRecordLog, AuditRecordVOForCms.class);
            auditRecordVOForCms.setAuditStatus(AuditStatusEnum.getMsgByCode(auditRecordLog.getAuditStatus()));
            auditRecordVOForCmsList.add(auditRecordVOForCms);
        }
        return auditRecordVOForCmsList;
    }

    @Override
    public List<RecordExportCmsVO> getAllAuditRecordLogs() {
        DateTime time = DateUtil.offset(new Date(), DateField.DAY_OF_MONTH, limitDays);
        List<RecordExportVO> auditRecordLogs = auditRecordLogsMapper.getAllAuditRecordLogs(time, exportStatus);
        List<String> erpIds = auditRecordLogs.stream().map(RecordExportVO::getErpId).collect(Collectors.toList());
        Map<String, StaffInfoDTO> stringStaffInfoMap = new HashMap<>();
        List<List<String>> partition = Lists.partition(erpIds, pagingErp);
        List<CompletableFuture<Map<String, StaffInfoDTO>>> futureTask = Lists.newArrayList();
        for (List<String> list : partition) {
            CompletableFuture<Map<String, StaffInfoDTO>> completableFuture = CompletableFuture.supplyAsync(() -> erpInfo.baseInfoList(list));
            futureTask.add(completableFuture);
        }
        futureTask.forEach(x -> stringStaffInfoMap.putAll(x.join()));

        List<RecordExportCmsVO> recordExportCmsVOS = new ArrayList<>();
        for (RecordExportVO auditRecordLog : auditRecordLogs) {
            StaffInfoDTO staffInfoDTO = stringStaffInfoMap.get(auditRecordLog.getErpId());
            RecordExportCmsVO recordExportCmsVO = BeanUtil.toBean(auditRecordLog, RecordExportCmsVO.class);
            recordExportCmsVO.setAuditType(AuditTypeEnum.getValueByCode(Integer.valueOf(recordExportCmsVO.getAuditType())) + "审核");
            recordExportCmsVO.setAuditContent(recordExportCmsVO.getAuditContent().replaceAll("<br>", "；"));
            if (null != staffInfoDTO) {
                recordExportCmsVO.setRegion(staffInfoDTO.getMajorAreaName());
            }
            recordExportCmsVOS.add(recordExportCmsVO);
        }
        return recordExportCmsVOS;
    }

    @Override
    public String getStagingInformation(Long doctorId, String source, Integer stagingStatus) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Doctor doctor = doctorDao.get(doctorId);
        LambdaQueryWrapper<UserInformationStaging> queryWrapper = Wrappers.<UserInformationStaging>lambdaQuery()
                .eq(UserInformationStaging::getUcUserId, doctor.getUcUserId())
                .eq(UserInformationStaging::getSource, source)
                .eq(UserInformationStaging::getStagingStatus, stagingStatus)
                .last("limit 1");
        UserInformationStaging userInformationStaging = userInformationStagingMapper.selectOne(queryWrapper);
        if (userInformationStaging == null) {
            LOGGER.info("未检索到暂存信息用户【{}】，状态【{}】", doctor.getUcUserId(), StagingStatusEnum.getByValue(stagingStatus));
            return StrUtil.EMPTY;
        }
        return userInformationStaging.getStagingContent();
    }

    /**
     * 更新用户基本信息
     * @param baseInfoVO
     * @param operator
     * @return
     * @throws BusinessException
     */
    protected abstract String updateBaseInfo(RecordInfoVO baseInfoVO, String operator) throws BusinessException;

    /**
     * 生成用户编码
     * @param userId
     * @param userType
     * @return
     * @throws BusinessException
     */
    protected String getUserCode(Long userId, Integer userType) throws BusinessException {
        if(RecordUserInfo.USER_TYPE_DR.equals(userType)){
            return USER_TYPE_DR_PRE + "_" + userId;
        } else if(RecordUserInfo.USER_TYPE_PH.equals(userType)){
            return USER_TYPE_PH_PRE + "_" + userId;
        } else {
            LOGGER.warn("未知的用户类型 userId:{}, userType:{}", userId, userType);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "未知的用户类型");
        }
    }

    /**
     * 更新用户详细信息
     * @param userId
     * @param userType
     * @param userInfoVO
     * @param operator
     * @throws BusinessException
     */
    private void updateRecordUserInfo(Long userId, Integer userType, RecordUserInfoVO userInfoVO, String operator,boolean isArgeeRecord,boolean isTonglu) throws BusinessException {
        RecordUserInfo userInfo = this.recordUserInfoDao.findByUserIdAndUserType(userId, userType);
        boolean create = false;
        if(userInfo == null){
            userInfo = new RecordUserInfo();
            userInfo.setUserId(userId);
            userInfo.setUserType(userType);
            String userCode = this.getUserCode(userId, userType);
            userInfo.setUserCode(userCode);
            userInfo.setStatus(RecordUserInfo.STATUS_UNAPPLY);
            userInfo.setCreatedAt(new Date());
            userInfo.setCreatedBy(operator);
            create = true;
        }
        //同意医生备案
        if(isArgeeRecord || isTonglu){
            userInfo.setStatus(RecordUserInfo.STATUS_SUBMIT);
        }
        // 复制
        BeanUtils.copyProperties(userInfoVO, userInfo);

        if(StringUtils.isNotEmpty(userInfo.getNationCode())){
            // 民族
            StandardDict standardDict = this.standardDictDao.findByCodeAndType(userInfo.getNationCode(), StandardDict.TYPE_NATION);
            userInfo.setNationName(standardDict.getName());
        }

        if(userInfoVO.getCityId() != null){
            userInfo.setCityId(userInfoVO.getCityId());
            City city = cityDao.get(userInfoVO.getCityId());
            String cityName =  city.getParentName() + city.getName();
            cityName = cityName.replaceAll(",", "").replaceAll("中国", "");
            userInfo.setAddress(cityName);
            userInfoVO.setAddress(cityName);
        }

        
        Integer pracTypeCode = getPracTypeCode(userInfo);
        userInfo.setPracType(getPracTypeStr(pracTypeCode));
        userInfo.setPracTypeCode(pracTypeCode);
        userInfo.setChangedAt(new Date());
        userInfo.setChangedBy(operator);
        if(create){
            this.recordUserInfoDao.save(userInfo);
        }else{
            this.recordUserInfoDao.update(userInfo);
        }
    }
    
    private static Integer getPracTypeCode(RecordUserInfo userInfo) {
    	try {
        	return Integer.valueOf(userInfo.getPracType());
        } catch (NumberFormatException e) {
        	LOGGER.warn("医生执业类型格式转换失败： userId:{}, userType:{}", userInfo.getUserId(), userInfo.getUserType());
        	//默认返回西医
        	return 1;
        }
    }

    /**
     * 更新用户工作经历
     * @param userCode
     * @param workInfosVO
     * @param operator
     */
    private void updateRecordWorkInfo(String userCode, List<RecordWorkInfoVO> workInfosVO, String operator){
        this.recordWorkInfoDao.removeByUserCode(userCode);
        workInfosVO.stream().forEach(w -> {
            RecordWorkInfo recordWorkInfo = new RecordWorkInfo();
            BeanUtils.copyProperties(w, recordWorkInfo);
            recordWorkInfo.setUserCode(userCode);
            recordWorkInfo.setCreatedAt(new Date());
            recordWorkInfo.setCreatedBy(operator);
            recordWorkInfo.setChangedAt(new Date());
            recordWorkInfo.setChangedBy(operator);
            this.recordWorkInfoDao.save(recordWorkInfo);
        });

    }

    /**
     * 更新用户合同信息
     * @param userCode
     * @param workContractsVO
     * @param operator
     */
    private void updateRecordWorkContract(String userCode, List<RecordWorkContractVO> workContractsVO, String operator){
        this.recordWorkContractDao.removeByUserCode(userCode);
        workContractsVO.stream().forEach(w -> {
            RecordWorkContract recordWorkContract = new RecordWorkContract();
            BeanUtils.copyProperties(w, recordWorkContract);
            recordWorkContract.setUserCode(userCode);
            recordWorkContract.setCreatedAt(new Date());
            recordWorkContract.setCreatedBy(operator);
            recordWorkContract.setChangedAt(new Date());
            recordWorkContract.setChangedBy(operator);
            this.recordWorkContractDao.save(recordWorkContract);
        });

    }

    /**
     * 获取执业类别名称
     * @param pracType
     * @return
     */
    private String getPracTypeStr(Integer pracType){
        if(pracType == 1){
            return "临床";
        }else if(pracType == 2){
            return "中医";
        }else if(pracType == 3){
            return "口腔";
        }else if(pracType == 4){
            return "公卫";
        }
        return "未知";
    }

    private String buildAuditContent(RecordRequest recordInfo) {
        String result = StrUtil.EMPTY;
        RecordInfoVO recordInfoVO = recordInfo.getRecordInfoVO();
        RecordInfoVO oldRecordInfoVO = recordInfo.getOldRecordInfoVO();
        result = result + compareUtil.compareObjectForFieldInfo(recordInfoVO.getUserBaseInfo(), oldRecordInfoVO.getUserBaseInfo());
        result = result + compareUtil.compareObjectForFieldInfo(recordInfoVO.getUserInfo(), oldRecordInfoVO.getUserInfo());
        result = result + compareUtil.compareObjectForFieldInfo(recordInfoVO.getWorkInfos(), oldRecordInfoVO.getWorkInfos());
        result = result + compareUtil.compareObjectForFieldInfo(recordInfoVO.getWorkContracts(), oldRecordInfoVO.getWorkContracts());
        return result;
    }

    private String splitUrl(List<String> pathUrl) {
        String str = StrUtil.EMPTY;
        for (int i = pathUrl.size() - 1; i >= 0; i--) {
            str = pathUrl.get(i) + StrUtil.COMMA + str;
        }
        return str.substring(0, str.length() - 1);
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

    private void sendLog(UserInformationStaging staging, RecordRequest recordInfo, Doctor doctor, String operator, String auditContent, Boolean stagingFlag) {
        AuditRecordRequest auditRecord = recordInfo.getAuditRecord();
        Integer status = auditRecord.getAuditStatus();

        //判断审核状态,审核日志
        AuditRecordLogs auditRecordLogs = cn.hutool.core.bean.BeanUtil.toBean(auditRecord, AuditRecordLogs.class);

        auditRecordLogs.setAuditType(AuditTypeEnum.RECORD.getCode());
        Integer auditStatus = doctor.getRecordStatus() != Doctor.RECORD_STATUS_SUCCESS ? auditRecordLogs.getAuditStatus() :
                AuditRecordRequest.isSuccess(status) ? AuditStatusEnum.DATA_PASS.getCode() : AuditStatusEnum.DATA_FAIL.getCode();
        auditRecordLogs.setAuditStatus(auditStatus);
        auditRecordLogs.setAuditReason(AuditRecordRequest.isSuccess(status) ? stagingFlag ? staging == null ? "资料更新" : "已审核" : "备案审核" : auditRecord.getAuditReason());
        auditRecordLogs.setAuditContent(auditContent);
        auditRecordLogs.setCreatedBy(operator);
        auditRecordLogs.setChangedBy(operator);
        auditRecordLogsMapper.insert(auditRecordLogs);

        //未读
        Long ucAssistantId = bsUserDoctorMapper.getUcAssistantIdByDoctorId(doctor.getId());
        // TODO 复诊预约优化
        NoticePush noticePush = new NoticePush();
        noticePush.setSendUcUserId(doctor.getUcUserId());
        noticePush.setSendUcUserType(AccountTypeEnum.DOCTOR.getValue());
        noticePush.setUcUserId(ucAssistantId);
        noticePush.setAccountType(AccountTypeEnum.ASSISTANT.getValue());
        noticePush.setSource(NoticePushConstant.SOURCE_DOCTOR_RECORD);
        noticePush.setBusinessId(auditRecordLogsMapper.getId(doctor.getId(), AuditTypeEnum.RECORD.getCode()).toString());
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

    private void filingApprovedCreateDaGroup(Integer status, Doctor doctor) {
        log.info("备案通过创建私聊群,status:{}, doctor:{}",status, JSONUtil.toJsonStr(doctor));
        if (AuditRecordRequest.isSuccess(status)) {
            Long ucDoctorId = doctor.getUcUserId();
            String doctorDaGroupId = imGroupApiPlus.getDoctorDaGroupId(ucDoctorId);
            if (StrUtil.isNotEmpty(doctorDaGroupId)) {
                log.info("医生备案通过，已存在医助私聊群,ucDoctorId:{}, doctorDaGroupId:{}", ucDoctorId, doctorDaGroupId);
                return;
            }
            BsUserInfoVO bsUserInfoVO = userFacadePlus.selectBDByDoctorId(doctor.getId());
            String groupId = StrUtil.EMPTY;
            if (ObjectUtil.isNotNull(bsUserInfoVO)) {
                log.info("存在绑定bd,创建私聊群,ucDoctorId:{},erpId:{}", ucDoctorId, bsUserInfoVO.getErpId());
                //私聊群不存在，创建加入私聊群
                DoctorDaGroupDTO dto = new DoctorDaGroupDTO()
                        .setDaInfo(buildDoctorDaGroupMemberDTO(StrUtil.EMPTY, bsUserInfoVO.getUcUserId(), GroupMemberContant.ASSISTANT, bsUserInfoVO.getUserName(), StrUtil.EMPTY))
                        .setDoctorOwnerInfo(buildDoctorDaGroupMemberDTO(StrUtil.EMPTY, ucDoctorId, GroupMemberContant.DOCTOR, doctor.getName(), ConfigUtil.getString("img.file.url") + doctor.getHeadUrl()));
                DoctorDaGroupVO doctorDaGroupVO = imGroupApiPlus.joinAndGetDoctorDaGroup(dto);
                groupId = doctorDaGroupVO.getGroupId();
                log.info("医生备案通过，创建医助私聊群,ucDoctorId:{}, doctorDaGroupId:{}", ucDoctorId, doctorDaGroupVO.getGroupId());
            } else {
                //未绑定BD,建立医生自己的私聊群
                log.info("未绑定bd,创建私聊群,ucDoctorId:{}", ucDoctorId);
                CommonCreateGroupDTO groupDTO = new CommonCreateGroupDTO();
                groupDTO.setGroupType(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                groupDTO.setGroupBusinessId(String.valueOf(ucDoctorId));
                groupDTO.setOwner(ucDoctorId);
                groupDTO.setGroupName(String.format(DoctorConstants.DOCTOR_DA_GROUP_NAME, doctor.getName()));
                GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
                groupMemberDTO.setHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
                groupMemberDTO.setIdentityType(GroupMemberContant.DOCTOR);
                groupMemberDTO.setUserId(ucDoctorId);
                groupMemberDTO.setUsername(doctor.getName());
                groupMemberDTO.setGroupRole(3);
                groupDTO.setOwnerInfo(groupMemberDTO);
                groupDTO.setCreateTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
                GroupVO groupVO = imGroupApiPlus.commonCreateGroup(groupDTO);
                if (ObjectUtil.isNotNull(groupVO)) {
                    log.info("未绑定bd的医生创建私聊群成功,ucDoctorId:{},groupVO:{}", ucDoctorId, JSONUtil.toJsonStr(groupVO));
                    groupId = groupVO.getGroupId();
                } else {
                    log.error("未绑定bd的医生创建私聊群失败,ucDoctorId:{}", ucDoctorId);
                }
            }
            //医生注册成功工单需求要求，使用第一条话术覆盖建群话术
            //imServiceApiPlus.sendCustomMessageToGroupByAdmin(groupId, String.format(DoctorConstants.DOCTOR_DA_GROUP_WELCOME_MSG, doctor.getName()));
            MsgVO msgVO = imServiceApiPlus.sendCustomMessageToGroupByAdmin(groupId, String.format(DOCTOR_DA_GROUP_AUDITMSG, doctor.getName()));
            if(Objects.nonNull(msgVO)){
                auditService.sendAuditMsg(msgVO.getMsgId(),groupId,doctor.getName(),ucDoctorId,doctor.getId());
            }
        }
    }

    private GroupMemberDTO buildDoctorDaGroupMemberDTO(String groupId, Long ucUserId, Integer identityType, String userName, String headUrl){
        return new GroupMemberDTO().setGroupId(groupId)
                .setUserId(ucUserId).setIdentityType(identityType)
                .setUsername(userName).setHeadUrl(headUrl);
    }

}
