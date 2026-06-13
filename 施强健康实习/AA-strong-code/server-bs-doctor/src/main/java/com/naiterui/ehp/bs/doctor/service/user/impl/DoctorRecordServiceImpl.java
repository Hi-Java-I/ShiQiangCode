package com.naiterui.ehp.bs.doctor.service.user.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.constant.StagingSourceConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.log.model.constant.NoticePushConstant;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.third.party.model.verify.enums.IdCardVerifyCodeEnum;
import com.drstrong.health.third.party.model.verify.huawei.request.IDCardOcrRequest;
import com.drstrong.health.third.party.model.verify.huawei.response.HuaweiCloudResponse;
import com.drstrong.health.third.party.remote.api.verify.huawei.HuaweiCloudRemoteApi;
import com.drstrong.health.third.party.util.ConverUtils;
import com.drstrong.health.user.api.UcUserAgreementResultFacade;
import com.drstrong.health.user.dto.request.AgreementResultStatusRequest;
import com.drstrong.health.user.dto.request.face.FaceContextRequest;
import com.drstrong.health.user.dto.response.FaceResponse;
import com.drstrong.health.user.enums.FaceSceneSwitchEnum;
import com.drstrong.health.user.enums.TemplateCodeEnum;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.domain.record.RecordAgency;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.config.NoticePushConfig;
import com.naiterui.ehp.bs.doctor.dao.user.IDrRecordRelationDao;
import com.naiterui.ehp.bs.doctor.dao.user.ILicenceDao;
import com.naiterui.ehp.bs.doctor.dao.user.IRecordAgencyDao;
import com.naiterui.ehp.bs.doctor.domain.AuditRecordLogs;
import com.naiterui.ehp.bs.doctor.domain.UserInformationStaging;
import com.naiterui.ehp.bs.doctor.dto.DoctorIdCardDTO;
import com.naiterui.ehp.bs.doctor.enums.StagingStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.UserTypeEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.holder.DeleteFileHolder;
import com.naiterui.ehp.bs.doctor.mapper.AuditRecordLogsMapper;
import com.naiterui.ehp.bs.doctor.mapper.BsUserDoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.UserInformationStagingMapper;
import com.naiterui.ehp.bs.doctor.mq.SystemAlarmProducer;
import com.naiterui.ehp.bs.doctor.remote.pro.FaceRemoteApiPlus;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.user.IDoctorRecordService;
import com.naiterui.ehp.bs.doctor.service.user.ILicenceService;
import com.naiterui.ehp.bs.doctor.utils.AttchmentHandle;
import com.naiterui.ehp.bs.doctor.utils.CompareUtil;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.doctor.vo.*;
import com.naiterui.ehp.bs.doctor.vo.record.AuditRecordStagingVO;
import com.naiterui.ehp.bs.doctor.vo.record.NoticePush;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.*;

import static com.naiterui.ehp.bp.domain.Licence.*;

/**
 * 医生备案相关业务逻辑实现
 *
 * @author Amber
 * @since 1.0.0
 */
@Service
@Slf4j
public class DoctorRecordServiceImpl implements IDoctorRecordService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorRecordServiceImpl.class);

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private ILicenceService licenceService;

    @Resource
    private FaceRemoteApiPlus faceRemoteApiPlus;

    /**
     * 备案机构实体
     */
    @Autowired
    private IRecordAgencyDao recordAgencyDao;

    /**
     * 医生备案结构关系
     */
    @Autowired
    private IDrRecordRelationDao drRecordRelationDao;

    @Autowired
    private ILicenceDao licenceDao;

    /**
     * 处理系统中的文件上传和下载的公共服务类
     */
    @Autowired
    private AttchmentHandle attchmentHandle;

    @Autowired
    private UcUserAgreementResultFacade ucUserAgreementResultFacade;

    @Autowired
    private HuaweiCloudRemoteApi huaweiCloudRemoteApi;


    @Value("${idCard.ocr.limit:10}")
    private Integer DAY_LIMIT_TIMES;

    @Value("${idCard.ocr.expire:86400}")
    private Long EXPIRE_TIMES;


    public static final String REDIS_PRE_IDCARD_OCR = "USER:REALAUTH:";


    public static final String HUAWEI_OCR_KEY = "huawei_api_limit_idCard_ocr";


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private SystemAlarmProducer systemAlarmProducer;

    @Autowired
    private CompareUtil compareUtil;

    @Autowired
    private UserInformationStagingMapper userInformationStagingMapper;

    @Autowired
    private AuditRecordLogsMapper auditRecordLogsMapper;

    @Autowired
    private BsUserDoctorMapper bsUserDoctorMapper;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private NoticePushConfig noticePushConfig;


    @Override
    public RecordHospitalVO getDoctorRecordHospital(long doctorId) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorService.get(doctorId);

        // 判断医生是不是备案通过，如果不是备案通过，那么没有备案医院

        Integer recordStatus = doctor.getRecordStatus();

        RecordAgency recordAgency = recordAgencyDao.findAllAgencysSorted().get(0);

        RecordHospitalVO recordHospitalVO = new RecordHospitalVO(recordAgency.getId(), recordAgency.getName());

        // 备案成功
        if (recordStatus == Doctor.RECORD_STATUS_SUCCESS) {

            // 2017/8/1 王泽浩 通过医生ID获取医生备案医院
            List<DrRecordRelation> drRecordRelations = drRecordRelationDao.getByDoctorId(doctorId);

            // 查询出所有备案机构ID
            List<Integer> agencyIds = Lists.newArrayList();

            for (DrRecordRelation drRecordRelation : drRecordRelations) {
                agencyIds.add(drRecordRelation.getAgencyId());
            }

            RecordAgency recordAgencyMaxLevel = recordAgencyDao.getRecordAgencyMaxLevel(agencyIds);

            if (recordAgencyMaxLevel != null) {

                recordHospitalVO = new RecordHospitalVO(recordAgencyMaxLevel.getId(), recordAgencyMaxLevel.getName());

            } else {

                LOGGER.warn("没有获取到医生备案医院，doctorId:{}", doctorId);

            }

        }

        return recordHospitalVO;

    }

    @Override
    public RecordHospitalVO getRecordHospitalById(int id) {
        RecordAgency recordAgency = recordAgencyDao.get(id);
        if (recordAgency == null) {
            return null;
        }

        return new RecordHospitalVO(recordAgency.getId(), recordAgency.getName());
    }

    @Override
    public DrRecordInfoVO getRecord(long doctorId, boolean stagingFlag) throws BusinessException {

        // 这里获取医生，主要是看医生的状态，是不是存在医生，医生账户是不是被禁用
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorService.get(doctorId);

        //是否存在暂存中数据
        if (stagingFlag && RecordDataStatusEnum.TO_BE_REVIEWED.getValue().equals(doctor.getRecordDataStatus())) {
            UserInformationStaging staging = userInformationStagingMapper.selectByUserIdAndUserTypeAndStagingStatus(doctor.getUcUserId(), UserTypeEnum.DOCTOR.getCode(), StagingSourceConstant.SOURCE_DOCTOR_RECORD, StagingStatusEnum.STAGING.getValue());
            if (staging != null ) {
                AuditRecordStagingVO auditRecordStagingVO = JSONUtil.toBean(staging.getStagingContent(), AuditRecordStagingVO.class);
                if (auditRecordStagingVO.getRecord() != null) {
                    DrRecordInfoVO record = auditRecordStagingVO.getRecord();
                    //职业
                    record.setCareerType(doctor.getCareerType());
                    record.setCareerName(doctorService.getCareer(doctor.getCareerType()));
                    return record;
                }
            }
        }

        Map<Integer, LicenceVO> licenceVOMap = licenceService
                .getLicencesByType(doctorId, DOCTOR_LICENCE_TYPE_IDCARD, DOCTOR_LICENCE_TYPE_TITLECERTIFICATE,
                        DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, DOCTOR_LICENCE_TYPE_MEDICAL);

        DrRecordInfoVO drRecordInfoVO = new DrRecordInfoVO();

        drRecordInfoVO.setDoctorId(doctorId);// 医生ID

        drRecordInfoVO.setRecordStatus(doctor.getRecordStatus());
        //职业
        drRecordInfoVO.setCareerType(doctor.getCareerType());
        drRecordInfoVO.setCareerName(doctorService.getCareer(doctor.getCareerType()));
        LicenceVO idCardVO = licenceVOMap.get(DOCTOR_LICENCE_TYPE_IDCARD);

        if (idCardVO != null) {
            drRecordInfoVO.setIdCard((IdCardVO) idCardVO);
            drRecordInfoVO.setIdType(idCardVO.getIdType());
        }

        LicenceVO licenceVO = licenceVOMap.get(DOCTOR_LICENCE_TYPE_TITLECERTIFICATE);
        if (licenceVO != null && licenceVO.getUrls() != null && !licenceVO.getUrls().isEmpty()) {
            // 其实这里只有一个图片地址
            drRecordInfoVO.setTitleCertificateUrl(licenceVO.getUrls().get(0));
        }

        // 对医师资格证进行返回对象的封装
        QualificationCertificateVO certificateVO = (QualificationCertificateVO) licenceVOMap.get(DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE);

        if (certificateVO == null) {
            certificateVO = new QualificationCertificateVO();
        }
        certificateVO.setDisplayState(QualificationCertificateVO.DISPLAY_STATE_YES);
        if (certificateVO.getUrls() == null || certificateVO.getUrls().isEmpty()) {
            int recordStatus = doctor.getRecordStatus();
            // 申请中/申请通过，并且没有照片信息则不显示
            if (recordStatus == Doctor.RECORD_STATUS_EXAMINEING || recordStatus == Doctor.RECORD_STATUS_SUCCESS) {
                certificateVO.setDisplayState(QualificationCertificateVO.DISPLAY_STATE_NO);
            }
        }
        drRecordInfoVO.setQualificationCertificate(certificateVO);

        // 医生执业证 TO YongYang
        Map<Integer, Licence> licenceByDoctorId = licenceDao.getLicenceByDoctorId(doctorId, DOCTOR_LICENCE_TYPE_MEDICAL);
        Licence medicalLicense = licenceByDoctorId.get(DOCTOR_LICENCE_TYPE_MEDICAL);
        MedicalLicenseVO medicalLicenseVO = new MedicalLicenseVO();
        if (medicalLicense != null && !StringUtils.isEmpty(medicalLicense.getUrl())) {
            medicalLicenseVO.setLicenseNumber(medicalLicense.getNumber());
            // medicalLicenseVO.setVersionType(medicalLicense.getVersionType());
            String urls = medicalLicense.getUrl();
            String[] arr = urls.split(",");
            List<String> pics = new ArrayList<>();
            for (String url : arr) {
                pics.add(ImageUrlUtil.genFilePath(url));
            }
            medicalLicenseVO.setUrls(pics);

        }
        drRecordInfoVO.setMedicalLicenseVO(medicalLicenseVO);

        //设置是否允许上传身份证标识
        Long verifyDoctorIdentityCard = this.doctorMapper.verifyDoctorIdentityCard(doctorId);
        drRecordInfoVO.setIdentityCardVerify(!Objects.isNull(verifyDoctorIdentityCard) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
        return drRecordInfoVO;

    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result uploadRecord(RecordParamVO recordParam) throws BusinessException {
        Long doctorId = recordParam.getDoctorId();

        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorService.get(doctorId);

        // 认证状态
        Integer status = doctor.getStatus();

        // 如果是未认证，或者是未提交资料的，那么抛出异常
        if (status == Doctor.AUTH_STATUS_UNCOMMITTED) {

            LOGGER.warn("医生当前认证状态不正确，医生ID：{} 认证状态：{}", doctorId, status);

            throw new BusinessException(ExceptionCodes.WITHDRAWALS_CERT_NOT_COMPLETED);
        }

        // 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败
        Integer recordStatus = doctor.getRecordStatus();

        if (Doctor.RECORD_STATUS_NOT_APPLY == recordStatus || Doctor.RECORD_STATUS_FAIL == recordStatus) {
            if (recordParam.getOcr()){
                recordParam.validateOcr(true, doctor.getTitleId());
            }else {
                recordParam.validate(true, doctor.getTitleId());
            }
        }

        //操作留痕
        AuditRecordLogs auditRecordLogs = new AuditRecordLogs();
        auditRecordLogs.setDoctorId(doctorId);
        auditRecordLogs.setAuditType(AuditTypeEnum.RECORD.getCode());
        auditRecordLogs.setCreatedBy(doctor.getId().toString());
        auditRecordLogs.setChangedBy(doctor.getId().toString());


        if (Doctor.AUTH_STATUS_SUCCESS == status && Doctor.RECORD_STATUS_SUCCESS == recordStatus) {

            //检验身份证
            if (recordParam.isFace()) {
                Result result  = idCardVerify(recordParam, doctor.getName());
                if (!result.isSuccess()){
                    //校验未通过，返回错误信息
                    LOGGER.error("身份证校验未通过doctorId:{}, result:{}", recordParam.getDoctorId(), result);
                    return result;
                }

                Result<FaceResponse> faceResponse = getFaceResponse(recordParam.getIdName(), recordParam.getIdNumber());
                if (faceResponse.isSuccess()) {
                    FaceResponse process = faceResponse.getData();
                    if (Boolean.TRUE.equals(process.isNeedFace())) {
                        // 需要刷脸返回刷脸参数
                        return Result.success(process);
                    }
                } else {
                    return Result.failed(faceResponse.getMsg());
                }
            }

            this.informationAcquisition(recordParam, doctor);
            //操作留痕
            auditRecordLogs.setAuditStatus(AuditStatusEnum.DATA_SUBMIT.getCode());
            auditRecordLogsMapper.insert(auditRecordLogs);

            //已读未读
            sendNoticePush(doctor);

            return Result.success();
        }

        // 如果是 审核中和审核成功那么不能修改备案信息
        if (recordStatus == Doctor.RECORD_STATUS_EXAMINEING || recordStatus == Doctor.RECORD_STATUS_SUCCESS) {

            LOGGER.warn("医生当前备案状态不能修改备案信息，医生ID：{} 备案状态：{}", doctorId, recordStatus);

            throw new BusinessException(ExceptionCodes.WITHDRAWALS_CERT_NOT_COMPLETED);

        }


        //新接口调用才校验
        if (recordParam.getOcr()){
            //身份证 OCR 校验、占用校验
            Result result  = idCardVerify(recordParam, doctor.getName());
            if (!result.isSuccess()){
                //校验未通过，返回错误信息
                LOGGER.error("身份证校验未通过doctorId:{}, result:{}", recordParam.getDoctorId(), result);
                return result;
            }

            if (recordParam.isFace()) {
                Result<FaceResponse> faceResponse = getFaceResponse(recordParam.getIdName(), recordParam.getIdNumber());
                if (faceResponse.isSuccess()) {
                    FaceResponse process = faceResponse.getData();
                    if (Boolean.TRUE.equals(process.isNeedFace())) {
                        // 需要刷脸返回刷脸参数
                        return Result.success(process);
                    }
                } else {
                    return Result.failed(faceResponse.getMsg());
                }
            }

        }

        //旧接口校验身份证占用
        if (!recordParam.getOcr()){
            //校验身份证是否存在
            Result idCardExist = checkIdCardExist(recordParam.getIdNumber(), recordParam.getDoctorId());
            if (!idCardExist.isSuccess()){
                LOGGER.error("doctorId:{}身份证已存在", recordParam.getDoctorId(), idCardExist);
                throw new BusinessException(Integer.valueOf(idCardExist.getCode()), idCardExist.getMsg());
            }
        }


        // 更新医生备案信息
        licenceService.updateRecord(recordParam);

        // 更新备案状态为备案申请中
        doctor.setRecordStatus(Doctor.RECORD_STATUS_EXAMINEING);

        // 更新时间
        doctor.setChangedAt(new Date());

        // 更新医生姓名为 OCR 结果
        if (StringUtils.isNotBlank(recordParam.getIdName())){
            doctor.setName(recordParam.getIdName());
        }


        if (StringUtils.isNotBlank(recordParam.getIdNumber())) {
            doctor.setGender(com.naiterui.ehp.bs.doctor.utils.StringUtils.getGenderByIdCard(recordParam.getIdNumber()));
        }
        // 更新医生信息
        doctorService.update(doctor);

        //根据协议编号，新增用户协议结果状态
        AgreementResultStatusRequest statusRequest = new AgreementResultStatusRequest();
        statusRequest.setUcUserId(UserUtil.getUserId());
        statusRequest.setRoleId(UserUtil.getRole());
        statusRequest.setAgreementResult(YesNoEnum.YES.getValue());
        statusRequest.setAgreementCodeList(Collections.singletonList(TemplateCodeEnum.LICENSED_PHYSICIAN_MULTI_SITE_PRACTICE_AGREEMENT.getCode()));
        try {
            LOGGER.info("调用用户服务更新协议状态 param:{}", statusRequest);
            ucUserAgreementResultFacade.insertUserAgreementResultStatus(statusRequest);
        } catch (Exception e) {
            LOGGER.info("调用用户服务更新协议状态异常 param:{}", statusRequest, e);
        }

        //操作留痕
        auditRecordLogs.setAuditStatus(AuditStatusEnum.SUBMIT.getCode());
        auditRecordLogsMapper.insert(auditRecordLogs);

        //已读未读
        sendNoticePush(doctor);

        return Result.success();
    }

    private void sendNoticePush(Doctor doctor){
        //未读
        Long ucAssistantId = bsUserDoctorMapper.getUcAssistantIdByDoctorId(doctor.getId());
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

    private void informationAcquisition(RecordParamVO recordParam, Doctor doctor) {
        DrRecordInfoVO record = this.getRecord(recordParam.getDoctorId(), false);

        // 医生备案信息
        AuditRecordStagingVO auditRecordStagingVO = licenceService.fileCheckRecord(record, recordParam);

        UserInformationStaging staging = userInformationStagingMapper.selectByUserIdAndUserTypeAndStagingStatus(doctor.getUcUserId(), UserTypeEnum.DOCTOR.getCode(), StagingSourceConstant.SOURCE_DOCTOR_RECORD, StagingStatusEnum.STAGING.getValue());
        if (staging != null) {
            staging.setStagingContent(JSONUtil.toJsonStr(auditRecordStagingVO));
            staging.setChangedAt(LocalDateTimeUtil.now());
            userInformationStagingMapper.updateById(staging);
        } else {
            UserInformationStaging informationStaging = UserInformationStaging.builder()
                    .ucUserId(doctor.getUcUserId())
                    .userType(UserTypeEnum.DOCTOR.getCode())
                    .source(StagingSourceConstant.SOURCE_DOCTOR_RECORD)
                    .stagingContent(JSONUtil.toJsonStr(auditRecordStagingVO))
                    .stagingStatus(StagingStatusEnum.STAGING.getValue())
                    .createdBy(doctor.getId().toString())
                    .changedBy(doctor.getId().toString())
                    .build();
            userInformationStagingMapper.insert(informationStaging);
        }

        //资料审核中
        doctor.setRecordDataStatus(RecordDataStatusEnum.TO_BE_REVIEWED.getValue());
        doctorService.update(doctor);
    }

    @Override
    public Result<FaceResponse> getFaceResponse(String name, String idNo) {
        FaceContextRequest faceContextRequest = new FaceContextRequest();
        faceContextRequest.setUcUserId(UserUtil.getUserId());
        faceContextRequest.setRole(UserUtil.getRole());
        faceContextRequest.setName(name);
        faceContextRequest.setIdNo(idNo);
        faceContextRequest.setFaceSceneSwitch(FaceSceneSwitchEnum.RECORD.getValue());

        return faceRemoteApiPlus.getFace(faceContextRequest);
    }

    /**
     * 校验身份证
     * @param recordParam
     * @return
     */
    private Result idCardVerify(RecordParamVO recordParam, String doctorName){
        //OCR 身份证照片 港澳台不走OCR
        if (recordParam.getOcr() && recordParam.getIdType() == Licence.SUB_TYPE_MAINLAND){
            Result<HuaweiCloudResponse.IdCard> idCardResult = huaweCloudOcr(recordParam.getDoctorId(), recordParam.getIdCardUp(), recordParam.getIdCardDown());
            LOGGER.info("调用华为云OCR result doctorId：{}, result:{}", recordParam.getDoctorId(), idCardResult);
            if (!idCardResult.isSuccess()){
                LOGGER.error("doctorId:{}华为云OCR失败", recordParam.getDoctorId(), idCardResult);
                return idCardResult;
            }
            HuaweiCloudResponse.IdCard idCard = idCardResult.getData();
            recordParam.setIdNumber(idCard.getNumber());
            recordParam.setIdName(idCard.getName());
            log.info("身份证校验得到的有效时间范围{}-{}", idCard.getValidFrom(), idCard.getValidTo());
            Date validFrom = Optional.ofNullable(idCard.getValidFrom())
                    .map(DateUtil::parseDate)
                    .orElse(null);
            Date validTo = Optional.ofNullable(idCard.getValidTo())
                    .map(to -> "长期".equals(to) ? DateUtil.parseDate("2999-01-01") : DateUtil.parseDate(to))
                    .orElse(null);
            recordParam.setIdentityCardValidStartTime(validFrom);
            recordParam.setIdentityCardValidEndTime(validTo);
        }else if (recordParam.getIdType() == SUB_TYPE_HONG_KONG_MACAO_TAIWAN){
            recordParam.setIdName(doctorName);
        }

        //校验身份证是否存在
        Result idCardExist = checkIdCardExist(recordParam.getIdNumber(), recordParam.getDoctorId());
        if (!idCardExist.isSuccess()){
            LOGGER.error("doctorId:{}身份证已存在", recordParam.getDoctorId(), idCardExist);
            return idCardExist;
        }
        return Result.success();
    }


    private Result huaweCloudOcr(Long userId, MultipartFile idCardUp, MultipartFile idCardDown){
        Result result = null;
        try {
            IDCardOcrRequest idCardOcrRequest = new IDCardOcrRequest();
            idCardOcrRequest.setUcUserId(userId);
            idCardOcrRequest.setIdCardUp(ConverUtils.multipartFileToBase64(idCardUp));
            idCardOcrRequest.setIdCardDown(ConverUtils.multipartFileToBase64(idCardDown));
            result = huaweiCloudRemoteApi.idCardOcrNew(idCardOcrRequest);
        } catch (com.drstrong.health.common.exception.BusinessException e) {
            LOGGER.error("调用华为OCR Exception userId:{}", userId, e);
            systemAlarmProducer.sendSystemAlarm("doctorId:"+ userId +"医生申请备案身份证OCR识别", "华为云身份认证", e.getMessage(), 1);
        }
        return result;
    }

    /**
     * 校验身份证是否存在
     * @param idCard
     * @return
     */
    private Result checkIdCardExist(String idCard, Long doctorId){
        if (Objects.isNull(idCard)){
            return Result.success();
        }
        String lowerCase = idCard.toLowerCase();
        String upperCase = idCard.toUpperCase();
        List<DoctorIdCardDTO> doctorList = doctorMapper.checkIdCardExist(Lists.newArrayList(lowerCase, upperCase), doctorId);
        if (CollectionUtils.isEmpty(doctorList)){
            return Result.success();
        }
        DoctorIdCardDTO doctor = doctorList.get(0);
        String message = String.format(IdCardVerifyCodeEnum.ID_CARD_OCCUPY.getMessage(), DesensitizedUtil.mobilePhone(doctor.getPhone()));
        Result failed = Result.failed(message);
        failed.code(IdCardVerifyCodeEnum.ERROR_POPUP.getCode());
        return failed;
    }


    /**
     * 更新医生认证信息
     * DoctorRecordServiceImpl.updateDoctorLicense()
     *
     * @param doctorLicenseParamVO
     *
     * @Author YongYang
     * @Date 2018年3月30日
     * @since 1.0.0
     */
    private void updateDoctorLicense(Long doctorId, DoctorLicenseParamVO doctorLicenseParamVO) throws BusinessException {
        // 如果为空则不做更新
        if (doctorLicenseParamVO == null) {
            return;
        }
        Map<Integer, Licence> licenceByDoctorId = licenceDao.getLicenceByDoctorId(doctorId, DOCTOR_LICENCE_TYPE_MEDICAL);
        Licence licence = licenceByDoctorId.get(DOCTOR_LICENCE_TYPE_MEDICAL);
        if (licence == null) {
            licence = new Licence();
            licence.setType(DOCTOR_LICENCE_TYPE_MEDICAL);
            licence.setCreatedAt(new Date());
            licence.setCreatedBy("system");
            licence.setDoctorId(doctorId);
            licence.setVersionType(Licence.VERSION_TYPE_NEW);
        }
        // 更新执业证编号
        if (doctorLicenseParamVO.getNumber() != null) {
            licence.setNumber(doctorLicenseParamVO.getNumber());
        }
        // 更新执业证图片
        MultipartFile licensePhoto = doctorLicenseParamVO.getLicensePhotoPage();
        if (licensePhoto != null) {
            Integer versionType = doctorLicenseParamVO.getLicenseType();
            licence.setVersionType(versionType == MedicalLicenseParam.VERSION_TYPE_NEW ? Licence.VERSION_TYPE_NEW : Licence.VERSION_TYPE_OLD);
            String photoPagePath = this.saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_MEDICAL, licensePhoto, false);
            MultipartFile licenseInfo = doctorLicenseParamVO.getLicenseInfoPage();
            String infoPagePath = "";
            // 判断新旧版
            if (licenseInfo != null) {
                infoPagePath = this.saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_MEDICAL, licenseInfo, false);
            }
            if (StringUtils.isEmpty(infoPagePath)) {
                // 删除图片
                this.deleteFile(doctorId, licence.getUrl());
                licence.setUrl(photoPagePath);
            } else {
                // 删除图片
                this.deleteFile(doctorId, licence.getUrl());
                String url = Joiner.on(",").join(photoPagePath, infoPagePath);
                licence.setUrl(url);
            }
        }
        licenceService.saveOrUpdate(licence);
    }

    /**
     * 删除认证文件
     * DoctorRecordServiceImpl.deleteLicencesByType()
     *
     * @param doctorId
     * @param types
     *
     * @return
     *
     * @Author YongYang
     * @Date 2018年3月30日
     * @since 1.0.0
     */
    private void deleteFile(Long doctorId, String paths) {
        if (StringUtils.isNotEmpty(paths)) {
            String[] path = paths.split(",");
            for (String p : path) {
                DeleteFileHolder.putDbPath(doctorId, p);
            }
        }
    }

    /**
     * 通过医生ID和类型上传医生资质
     *
     * @param doctorId      医生ID
     * @param type          资质类型
     * @param multipartFile 资质文件
     * @param compress      是否压缩，默认不压缩
     *
     * @return 保存后的地址
     *
     * @throws BusinessException 文件上传失败
     */
    private String saveOneFile(long doctorId, int type, MultipartFile multipartFile, boolean compress) throws BusinessException {

        String uploadPath = attchmentHandle.upload(TYPE_TO_ATTCHMENT_TYPE.get(type), multipartFile, compress, doctorId + "");

        DeleteFileHolder.putWill2DbPath(doctorId, uploadPath);

        return uploadPath;

    }

}
