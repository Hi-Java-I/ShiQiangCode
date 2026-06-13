package com.drstrong.health.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.cache.WeChatCacheManager;
import com.drstrong.health.user.dto.*;
import com.drstrong.health.user.dto.request.UserDoctorSearchRequest;
import com.drstrong.health.user.dto.response.UcRoleResponse;
import com.drstrong.health.user.dto.response.UcUserResponse;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.service.agreement.IUcUserAgreementResultService;
import com.drstrong.health.user.service.bs.IBsUserDoctorSerivce;
import com.drstrong.health.user.service.bs.IBsUserInfoService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IDrRecordRelationService;
import com.drstrong.health.user.service.doctor.IPatientPersonalDoctorService;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantService;
import com.drstrong.health.user.service.mongo.ehp.IAssistDrugRemindService;
import com.drstrong.health.user.service.mongo.ehp.IAssistRevisitService;
import com.drstrong.health.user.service.mongo.ehp.IDrugRemindTriggerService;
import com.drstrong.health.user.service.mongo.ehpemr.IMedicalRecordScreenService;
import com.drstrong.health.user.service.mongo.ehpemr.IMedicalRecordService;
import com.drstrong.health.user.service.mongo.ehpemr.IPatientDiseaseService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.ucenter.*;
import com.drstrong.health.user.vo.*;
import com.drstrong.health.user.vo.doctor.DoctotIdInfoVO;
import com.drstrong.health.user.vo.doctor.SimpleDoctorVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.drstrong.health.user.wechat.WeChatUserInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:02:52
 */
@Slf4j
@RestController
@Api(tags = "用户中心客户端")
@RequestMapping("/user")
public class UcUserController implements UcUserFacade {

    @Autowired
    private IUcUserService ucUserService;

    @Autowired
    private IUcUserRoleService ucUserRoleService;

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private IBsUserInfoService bsUserInfoService;

    @Autowired
    private IBsUserDoctorSerivce bsUserDoctorSerivce;

    @Autowired
    private IUcWeixinOpenidService weixinOpenidService;

    @Autowired
    private IMedicalRecordService medicalRecordService;

    @Autowired
    private IMedicalRecordScreenService medicalRecordScreenService;

    @Autowired
    private IPatientDiseaseService patientDiseaseService;

    @Autowired
    private IAssistDrugRemindService assistDrugRemindService;

    @Autowired
    private IAssistRevisitService assistRevisitService;

    @Autowired
    private IDrugRemindTriggerService drugRemindTriggerService;

    @Autowired
    private WeChatCacheManager weChatCacheManager;

    @Autowired
    private IUcWeixinInfoService ucWeixinInfoService;

    @Autowired
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Autowired
    private IDrRecordRelationService drRecordRelationService;

    @Autowired
    private IUcUserAgreementResultService iUcUserAgreementResultService;

    @Autowired
    private IUcPatientAccountTypeInfoService ucPatientAccountTypeInfoService;

    @Autowired
    private IPatientPersonalDoctorService patientPersonalDoctorService;


    @GetMapping("/getIdOrUcId")
    @ApiOperation("通过用户中心id获取老用户id,或者根据老用户id获取新id")
    public Result<OldUserIdVO> getIdOrUcId(@RequestParam(value = "ucPatientId", required = false) String ucPatientId,
                                           @RequestParam(value = "ucDoctorId", required = false) String ucDoctorId,
                                           @RequestParam(value = "doctorId", required = false) Long doctorId,
                                           @RequestParam(value = "patientId", required = false) Long patientId) {
        if (Objects.isNull(ucPatientId) && Objects.isNull(ucDoctorId) && Objects.isNull(doctorId) && Objects.isNull(patientId)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }

        OldUserIdVO vo = new OldUserIdVO();
        if (Objects.nonNull(ucDoctorId)) {
            Long dId = doctorService.getDoctorIdByUcDoctorId(Long.valueOf(ucDoctorId));
            vo.setDoctorId(dId);
        }

        if (Objects.nonNull(ucPatientId)) {
            if (ucPatientId.startsWith("p")) {
                ucPatientId = ucPatientId.substring(1);
            }
            Long doctorUcId = null;
            Integer role = UserUtil.getRole();
            if (AccountTypeEnum.DOCTOR.equals(role)) {
                doctorUcId = UserUtil.getUserId();
            }
            Long pId = patientService.getPatientId(Long.valueOf(ucPatientId), doctorUcId);
            vo.setPatientId(pId);
        }

        if (Objects.nonNull(doctorId)) {
            DoctorEntity doctor = doctorService.getOne(Wrappers.<DoctorEntity>lambdaQuery()
                    .eq(DoctorEntity::getId, doctorId).select(DoctorEntity::getId, DoctorEntity::getUcUserId));

            vo.setUcDoctorId(doctor.getUcUserId());
        }

        if (Objects.nonNull(patientId)) {
            PatientEntity patient = patientService.getOne(Wrappers.<PatientEntity>lambdaQuery()
                    .eq(PatientEntity::getId, patientId).select(PatientEntity::getId, PatientEntity::getUcUserId));
            vo.setUcPatientId(patient.getUcUserId());
        }

        return Result.success(vo);
    }

    /**
     * 通过业务用户id获取用户中心的用户id
     */
    @Override
    public Result<UserInfoVO> id2User(@RequestBody UserInfoDTO dto) {
        Long doctorId = dto.getDoctorId();
        Long ucDoctorId = dto.getUcDoctorId();
        Long patientId = dto.getPatientId();
        Set<Long> ucDaIds = dto.getUcDoctorAssistantIds();
        if (Objects.isNull(doctorId) && Objects.isNull(patientId) && Objects.isNull(ucDoctorId)
                && CollectionUtils.isEmpty(ucDaIds)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }

        UserInfoVO vo = new UserInfoVO();
        DoctorEntity doctor = null;
        // 查询医生信息
        if (Objects.nonNull(doctorId)) {
            doctor = doctorService.getOne(Wrappers.<DoctorEntity>lambdaQuery().eq(DoctorEntity::getId, doctorId));
        } else if (Objects.nonNull(ucDoctorId)) {
            doctor = doctorService.getDoctorByUcUserId(ucDoctorId);
        }
        if (Objects.nonNull(doctor)) {
            vo.setDoctorId(doctor.getId()).setDoctorName(doctor.getName()).setUcDoctorId(doctor.getUcUserId())
                    .setHospitalId(doctor.getHospitalId()).setDepartmentId(doctor.getDepartmentId())
                    .setDoctorAgencyId(drRecordRelationService.selectAgencyIdByDoctorId(doctor.getId()));
        }

        // 查询患者信息
        if (Objects.nonNull(patientId)) {
            PatientEntity patient = patientService.getById(patientId);
            if (Objects.nonNull(patient)) {
                vo.setPatientName(StringUtils.isEmpty(patient.getName()) ? patient.getNickName() : patient.getName())
                        .setPatientId(patientId).setUcPatientId(patient.getUcUserId())
                        .setPatientNickName(patient.getNickName()).setRealName(patient.getName())
                        .setAgencyId(patient.getAgencyId()).setPatientPhone(patient.getPhone());
            }
        }

        // 查询医助信息
        if (!CollectionUtils.isEmpty(ucDaIds)) {
            // 移除null值 和 0
            ucDaIds.remove(null);
            ucDaIds.remove(0L);
            if (!CollectionUtils.isEmpty(ucDaIds)) {
                List<DaDoctorAssistantEntity> list = daDoctorAssistantService.list(Wrappers.<DaDoctorAssistantEntity>lambdaQuery()
                        .in(DaDoctorAssistantEntity::getUcUserId, ucDaIds)
                        // 不剔除逻辑删除
                        //.eq(DaDoctorAssistantEntity::getDelFlag, 0)
                        .select(DaDoctorAssistantEntity::getUcUserId, DaDoctorAssistantEntity::getRealName));
                Map<Long, String> map = list.stream().collect(Collectors
                        .toMap(DaDoctorAssistantEntity::getUcUserId, DaDoctorAssistantEntity::getRealName));
                vo.setDoctorAssistantMap(map);
            }
        }
        return Result.success(vo);
    }

    /**
     * 通过业务用户id获取用户中心的用户id
     */
    @Override
    public Result<UcUserIdVO> businessId2ucId(BusinessUserIdDTO dto) {
        Long doctorId = dto.getDoctorId();
        Long patientId = dto.getPatientId();
        Long businessId = dto.getBusinessId();
        if (Objects.isNull(doctorId) && Objects.isNull(patientId)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }

        UcUserIdVO vo = new UcUserIdVO();
        if (Objects.nonNull(doctorId)) {
            Long ucDoctorId = doctorService.getUcDoctorIdByDoctorId(doctorId);
            vo.setUcDoctorId(ucDoctorId);
        }

        if (Objects.nonNull(patientId)) {
            Long ucPatientId = patientService.getUcPatientIdByPatientId(patientId);
            vo.setUcPatientId(ucPatientId);
        }

        if (Objects.nonNull(businessId)) {
            vo.setUcBusinessId(bsUserInfoService.getUcUserIdByBusinessId(businessId));
        }

        return Result.success(vo);
    }

    /**
     * 通过用户中心的用户id获取业务用户id
     */
    @Override
    public Result<BusinessUserIdVO> ucId2businessId(UcUserIdDTO dto) {
        Long ucDoctorId = dto.getUcDoctorId();
        Long ucPatientId = dto.getUcPatientId();
        if (Objects.isNull(ucDoctorId) && Objects.isNull(ucPatientId)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }

        BusinessUserIdVO vo = new BusinessUserIdVO();
        if (Objects.nonNull(ucDoctorId)) {
            Long doctorId = doctorService.getDoctorIdByUcDoctorId(ucDoctorId);
            vo.setDoctorId(doctorId);
        }

        if (Objects.nonNull(ucPatientId)) {
            Integer agencyId = dto.getAgencyId();
            List<Long> patientIds = patientService.getPatientIdsByUcPatientIdAndAgencyId(ucPatientId, agencyId);

            vo.setPatientIds(patientIds);
        }
        return Result.success(vo);
    }

    @Override
    public Result<BusinessUserVO> ucId2User(UcUserIdDTO dto) {
        Long ucDoctorId = dto.getUcDoctorId();
        Long ucPatientId = dto.getUcPatientId();
        if (Objects.isNull(ucDoctorId) && Objects.isNull(ucPatientId)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        BusinessUserVO businessUserVO = new BusinessUserVO();
        if (Objects.nonNull(ucDoctorId)) {
            DoctorEntity doctorByUser = doctorService.getDoctorByUcUserId(ucDoctorId);
            if (Objects.nonNull(doctorByUser)) {
                SimpleDoctorVO simpleDoctorVO = new SimpleDoctorVO();
                BeanUtils.copyProperties(doctorByUser, simpleDoctorVO);
                businessUserVO.setDoctorVO(simpleDoctorVO);
            }
        }
        if (Objects.nonNull(ucPatientId)) {
            List<SimplePatientVO> patientList = patientService.getPatientsByUcPatientId(ucPatientId);
            businessUserVO.setPatientVOS(patientList);
        }
        return Result.success(businessUserVO);
    }

    /**
     * 通过ucUserIdList获得业务用户id
     * @param ucUserIdList ucUserId集合
     * @return 结果map  map中ucUserId对应doctorId
     */
    @Override
    public Result<Map<Long,Long>> ucIdList2businessIdList(List<Long> ucUserIdList) {
        Map<Long, Long> doctorIdsByUcDoctorIds = doctorService.getDoctorIdsByUcDoctorIds(ucUserIdList);
        return Result.success(doctorIdsByUcDoctorIds);
    }

    @Override
    public Result<List<SimplePatientVO>> ucId2Patient(Long ucPatientId) {
        List<SimplePatientVO> patientList = patientService.getPatientsByUcPatientId(ucPatientId);
        return Result.success(patientList);
    }

    //    @NoRepeatSubmit(expireSeconds = 7200)
    @Override
    public Result<Void> initUserData(boolean isRefresh, Integer size, boolean isBatch) throws InterruptedException {
        size = checkAndInitSize(size, isBatch);

        StopWatch stopWatch = new StopWatch("initUserData");

        if (isRefresh) {
            stopWatch.start("clearInitData");
            // 初始化之前先清空用户中心的用户表数据
            ucUserService.clearInitData();
            stopWatch.stop();
        }

        stopWatch.start("syncPatientDataToUser");
        // 1、初始化患者数据到用户中心的用户表中
        ucUserService.syncPatientDataToUser(size, isBatch);
        stopWatch.stop();

        Long patientInitPendingCount = ucUserService.getPatientInitPendingCount();
        log.info("patientInitPendingCount={}", patientInitPendingCount);

        // 校验患者数据是否全部完成
        if (patientInitPendingCount.equals(0L)) {
            stopWatch.start("syncDoctorDataToUser");
            // 2、初始化医生数据到用户中心的用户表中
            ucUserService.syncDoctorDataToUser(size, isBatch);
            stopWatch.stop();

            stopWatch.start("syncBsUserInfoDataToUser");
            // 3、初始化医助数据到用户中心的用户表中
            bsUserInfoService.syncBsUserInfoDataToUser(size, isBatch);
            stopWatch.stop();

            Long doctorInitPendingCount = ucUserService.getDoctorInitPendingCount();
            Long bsUserInfoInitPendingCount = ucUserService.getBsUserInfoInitPendingCount();
            if (doctorInitPendingCount.equals(0L) && bsUserInfoInitPendingCount.equals(0L)) {
                log.info("初始化用户数据全部完成！");
            } else {
                log.warn("初始化用户数据未全部完成, doctorInitPendingCount={}, bsUserInfoInitPendingCount={}", doctorInitPendingCount, bsUserInfoInitPendingCount);
            }
            if (doctorInitPendingCount.equals(0L)) {
                // 根据dr_login表关联更新doctor表的uc_user_id
                ucUserService.batchUpdateDoctorUcUserIdByDrLogin();
            }
        } else {
            log.warn("初始化患者数据未全部完成");
        }

        log.info(stopWatch.prettyPrint());

        return Result.success();
    }

    @Override
    public Result<Void> initUnsubscribePatientData(Integer size, boolean isBatch) {
        ucUserService.initUnsubscribePatientData(size, isBatch);
        return Result.success();
    }

    @Override
    public Result<Void> updateBusinessUserData(String tableName, String field) {
        ucUserService.updateUcUserIdForBusinessData(tableName, field);
        return Result.success();
    }

    @Override
    public Result<Void> resetBusinessUserData(String tableName) {
        ucUserService.resetUcUserIdForBusinessData(tableName);
        return Result.success();
    }

    private Integer checkAndInitSize(Integer size, boolean isBatch) {
        if (isBatch) {
            if (Objects.isNull(size)) {
                size = 100;
            } else if (size > 500) {
                throw new BusinessException(ResultStatus.PARAM_ERROR);
            }
        }
        return size;
    }

    @Override
    public Result<Void> initWxData() {
        ucUserService.initWxData();
        return Result.success();
    }

    @Override
    public Result<Void> initUserRoleData(boolean isRefresh) {
        ucUserRoleService.initUcUserRole(isRefresh);
        return Result.success();
    }

    @Override
    public Result<Void> initMongoData() {
        log.info("initMongoData初始化Mongo数据准备开始");
        // 医生id和用户中心的医生用户id的映射
        Map<Long, Long> doctorIdAndUcDoctorIdMap = doctorService.getDoctorIdAndUcDoctorIdMap();
        // 患者id和用户中心的患者用户id的映射
        Map<Long, Long> patientIdAndUcPatientIdMap = patientService.getPatientIdAndUcPatientIdMap();

        StopWatch stopWatch = new StopWatch("initMongoData");

        // ehpEmr下集合
        stopWatch.start("ehpEmr initMedicalRecordData");
        medicalRecordService.initMedicalRecordData(doctorIdAndUcDoctorIdMap, patientIdAndUcPatientIdMap);
        stopWatch.stop();

        stopWatch.start("ehpEmr initMedicalRecordScreenData");
        medicalRecordScreenService.initMedicalRecordScreenData(doctorIdAndUcDoctorIdMap, patientIdAndUcPatientIdMap);
        stopWatch.stop();

        stopWatch.start("ehpEmr initPatientDiseaseData");
        patientDiseaseService.initPatientDiseaseData(doctorIdAndUcDoctorIdMap, patientIdAndUcPatientIdMap);
        stopWatch.stop();

        // ehp下集合
        stopWatch.start("ehp initAssistDrugRemindData");
        assistDrugRemindService.initAssistDrugRemindData(doctorIdAndUcDoctorIdMap, patientIdAndUcPatientIdMap);
        stopWatch.stop();

        stopWatch.start("ehp initAssistRevisitData");
        assistRevisitService.initAssistRevisitData(doctorIdAndUcDoctorIdMap, patientIdAndUcPatientIdMap);
        stopWatch.stop();

        stopWatch.start("ehp initDrugRemindTriggerData");
        drugRemindTriggerService.initDrugRemindTriggerData(doctorIdAndUcDoctorIdMap, patientIdAndUcPatientIdMap);
        stopWatch.stop();

        log.info(stopWatch.prettyPrint());
        return Result.success();
    }

    @Override
    public Result<Void> updateMedicalRecordData() {
        log.info("updateMedicalRecordData准备开始");
        // 医生id和用户中心的医生用户id的映射
        Map<Long, Long> doctorIdAndUcDoctorIdMap = doctorService.getDoctorIdAndUcDoctorIdMap();
        // 患者id和用户中心的患者用户id的映射
        Map<Long, Long> patientIdAndUcPatientIdMap = patientService.getPatientIdAndUcPatientIdMap();

        StopWatch stopWatch = new StopWatch("updateMedicalRecordData");

        // ehpEmr下集合
        stopWatch.start("ehpEmr initMedicalRecordData");
        medicalRecordService.initMedicalRecordData(doctorIdAndUcDoctorIdMap, patientIdAndUcPatientIdMap);
        stopWatch.stop();

        log.info(stopWatch.prettyPrint());
        return Result.success();
    }

    @Override
    public Result<UcUserResponse> getByMobile(String mobile) {
        UcUserEntity ucUserEntity = ucUserService.selectByMobile(mobile);
        if (Objects.isNull(ucUserEntity)) {
            return Result.success();
        }
        UcUserResponse ucUserResponse = BeanUtil.toBean(ucUserEntity, UcUserResponse.class);
        ucUserResponse.setUcRoleList(ucUserEntity.getUcRoleList().stream().map(x -> BeanUtil.toBean(x, UcRoleResponse.class)).collect(Collectors.toList()));
        return Result.success(ucUserResponse);
    }

    @Override
    public Result<String> getOpenId(Long userId, Integer accountType, Integer platformType) {
        Result<String> result = Result.success();
        return result.data(weixinOpenidService.selectOpenId(userId, accountType, platformType));
    }

    @Override
    public Result<String> getUserName(String openId) {
        Result<String> result = Result.success();
        return result.data(weixinOpenidService.selectUserName(openId));
    }

    @Override
    public Result<Long> getUserId(String openId) {
        Result<Long> result = Result.success();
        return result.data(weixinOpenidService.selectUserId(openId));
    }

    // 小程序应用中绑定微信
    @Override
    public Result<Void> bindWx(String code, WxMaUserInfoDto dto) {
        ucUserService.bindWx(code, dto);
        return Result.success();
    }

    @Override
    public Result<Void> cancelAccount(String smsCode) {
        return ucUserService.cancelAccount(smsCode);
    }

    @Override
    public Result<Void> checkMobile(String smsCode) {
        return ucUserService.checkMobile(smsCode);
    }

    @Override
    public Result<Void> checkNewMobile(String mobile) {
        ucUserService.checkNewMobile(mobile);
        return Result.success();
    }

    @Override
    public Result<Void> bindMobile(String mobile, String smsCode) {
        return ucUserService.bindMobile(mobile, smsCode);
    }

    @Override
    public Result<Void> modifyPassword(String password) {
        ucUserService.modifyPassword(password);
        return Result.success();
    }


    @Override
    public Result<Void> setWechatUserInfo(WeChatUserInfoDTO wechatUserInfo) {
        WeChatUserInfo weChatUserInfo = BeanUtil.toBean(wechatUserInfo, WeChatUserInfo.class);
        weChatCacheManager.setWechatUserInfo(wechatUserInfo.getAuthCode(), weChatUserInfo);
        return Result.success();
    }

    @Override
    public Result<WeChatUserInfoVO> getWechatUserInfo(String authCode) {
        WeChatUserInfo wechatUserInfo = weChatCacheManager.getWechatUserInfo(authCode);
        return Result.success(BeanUtil.toBean(wechatUserInfo, WeChatUserInfoVO.class));
    }

    @Override
    public Result<Long> getUcUserIdByUnionId(String unionId, Integer accountType) {
        Long result = ucUserService.getUcUserIdByUnionId(unionId, accountType);
        return Result.success(result);
    }

    @Override
    public Result<Void> saveOrUpdateWechatOpenId(UcWeixinOpenidDTO ucWeixinOpenidDTO) {
        weixinOpenidService.saveOrUpdate(ucWeixinOpenidDTO);
        return Result.success();
    }

    @Override
    public Result<Void> bindAliPayUserId(String aliPayId, Long ucUserId) {
        return ucUserService.bindAliPayUserId(aliPayId, ucUserId);
    }

    @Override
    public Result<Void> bindUnionId(String openId, String unionId, Long ucUserId) {
        ucUserService.bindUnionId(openId, unionId, ucUserId);
        return Result.success();
    }

    @Override
    public Result<Void> handleChangeMobile(Long ucUserId, String newMobile, Boolean needUpdateDoctor) {
        ucUserService.handleChangeMobile(ucUserId, newMobile, needUpdateDoctor);
        return Result.success();
    }

    @Override
    public Result<Void> cancelPatient(String phone) {
        ucUserService.cancelPatient(phone);
        return Result.success();
    }

    @Override
    public Result<Void> handleChangeMobileForCms(String oldMobile, String newMobile) {
        ucUserService.handleChangeMobileForCms(oldMobile, newMobile, true);
        return Result.success();
    }

    @Override
    public Result<String> bindMobileNotice() {
        Result<String> result = Result.success();
        String notice = ucUserService.bindMobileNotice();
        return result.data(notice);
    }

    @Override
    public Result<Void> updateBindWeChatNoticeFlag() {
        ucWeixinInfoService.updateBindWeChatNoticeFlag(UserUtil.getUserId(), YesNoEnum.NO.getValue());
        return Result.success();
    }

    @Override
    public Result<BindWeChatVO> getBindWeChatNoticeFlag() {
        return Result.success(new BindWeChatVO(ucWeixinInfoService.getBindWeChatNoticeFlag(UserUtil.getUserId())));
    }

    @Override
    public Result<Void> updateAssistant(BsUserInfoDTO bsUserInfoDTO) {
        bsUserInfoService.updateAssistant(BeanUtil.toBean(bsUserInfoDTO, BsUserInfoEntity.class));
        return Result.success();
    }

    @Override
    public Result<Long> getPatientIdByUcDoctorAndPatientId(Long ucPatientId, Long ucDoctorId) {
        Long patientId = patientService.getPatientId(ucPatientId, ucDoctorId);
        return Result.success(patientId);
    }

    @Override
    public Result<UcUserResponse> getUserInfo() {
        return Result.success(BeanUtil.toBean(ucUserService.getUserInfo(), UcUserResponse.class));
    }

    @Override
    public Result<BsUserInfoVO> selectById(Long businessId) {
        return Result.success(BeanUtil.toBean(bsUserInfoService.selectById(businessId), BsUserInfoVO.class));
    }

    @Override
    public Result<List<BsUserInfoVO>> selectByIds(List<Long> businessIdList) {
        return Result.success(BeanUtil.copyToList(bsUserInfoService.selectByIds(businessIdList), BsUserInfoVO.class));
    }

    @Override
    public Result<BsUserInfoVO> selectByUcUserId(Long ucUserId) {
        return Result.success(BeanUtil.toBean(bsUserInfoService.selectByUcUserId(ucUserId), BsUserInfoVO.class));
    }

    @Override
    public Result<List<BsUserInfoVO>> selectByUcUserIds(List<Long> ucUserIdList) {
        return Result.success(BeanUtil.copyToList(bsUserInfoService.selectByUcUserIds(ucUserIdList), BsUserInfoVO.class));
    }

    @Override
    public Result<BsUserInfoVO> selectByPhone(String phone) {
        return Result.success(BeanUtil.toBean(bsUserInfoService.selectByPhone(phone), BsUserInfoVO.class));
    }

    @Override
    public Result<BsUserDoctorVO> selectByDoctorIdAndUdStatus(Long doctorId, Integer udStatus) {
        return Result.success(BeanUtil.toBean(bsUserDoctorSerivce.selectByDoctorIdAndUdStatus(doctorId, udStatus), BsUserDoctorVO.class));
    }

    @Override
    public Result<BsUserInfoVO> selectBDByDoctorId(Long ucDoctorId) {
        return Result.success(BeanUtil.toBean(bsUserInfoService.selectBDByUcDoctorId(ucDoctorId), BsUserInfoVO.class));
    }

    @Override
    public Result<List<BsUserInfoVO>> selectBDByDoctorIds(List<Long> ucDoctorIds) {
        return Result.success(bsUserInfoService.selectBDByDoctorIds(ucDoctorIds));
    }

    @Override
    public Result<List<Integer>> selectDoctorIdByBD(List<String> erpIdList) {
        return Result.success(bsUserInfoService.selectDoctorIdByBD(erpIdList));
    }

    @Override
    public Result<List<DoctotIdInfoVO>> selectDoctorUcIdByBD(List<String> erpIdList) {
        return Result.success(bsUserInfoService.selectDoctorUcIdByBD(erpIdList));
    }

    @Override
    public Result<BsUserInfoVO> selectBDByOldDoctorId(Long doctorId) {
        return Result.success(BeanUtil.toBean(bsUserInfoService.selectBDByOldDoctorId(doctorId), BsUserInfoVO.class));
    }

    @Override
    public Result<UcUserVO> selectByUcUserIdAndName(UcUserDTO ucUserDTO) {
        return Result.success(ucUserService.selectByUcUserIdAndName(ucUserDTO));
    }

    @Override
    public Result<UserUnionIdVO> jsCode2UserInfo(String jsCode){
        return ucUserService.jsCode2UserInfo(jsCode);
    }

    @Override
    public Result<Boolean> saveUserAgreementResult(Long ucUserId, Integer userType) {
        return iUcUserAgreementResultService.saveIfNotExistWithParam(ucUserId, userType);
    }

    @Override
    public Result<SimpleUcUserVO> getUcUserInfoById(Long id) {
        UcUserEntity ucUserEntity = ucUserService.getById(id);
        return Result.success(BeanUtil.toBean(ucUserEntity, SimpleUcUserVO.class));
    }

    @Override
    public Result<UserVO> getUserPhoneById(Long id) {
        UserVO userVO = ucUserService.getUserPhoneById(id);
        return Result.success(userVO);
    }

    @Override
    public Result<List<SimpleUcUserVO>> getUcUserInfoByIds(List<Long> ids) {
        return ucUserService.getUcUserInfoByIds(ids);
    }

    @Override
    public Result<List<SimpleUcUserVO>> getUcUserInfoByIdsPost(List<Long> ids) {
        return ucUserService.getUcUserInfoByIds(ids);
    }

    @Override
    public Result<List<DoctorInfoVO>> getDoctorInfos(DoctorInfosDTO doctorInfosDTO) {
        return Result.success(ucUserService.getDoctorInfos(doctorInfosDTO));
    }

    @Override
    public Result checkRegisterTccc(String mobile, String smsCode){
        return ucUserService.checkRegisterTccc(mobile, smsCode);
    }

    @Override
    public Result<String> getPlatformId(Long ucUserId, Integer accountType) {
        Result<String> result = Result.success();
        return result.data(ucPatientAccountTypeInfoService.getPlatformId(ucUserId,accountType));
    }

    @Override
    public Result<UserVO> getUserByIdAndType(Long id, Integer accountType) {
        return Result.success(ucUserService.getUserByIdAndType(id, accountType));
    }

    @Override
    public Result<List<BsUserDoctorVO>> selectByDoctorIdListAndUdStatus(List<Long> doctorIdList, Integer udStatus) {
        return Result.success(BeanUtil.copyToList(bsUserDoctorSerivce.selectByDoctorIdListAndUdStatus(doctorIdList, udStatus), BsUserDoctorVO.class));
    }

    @Override
    public Result<List<BsUserDoctorVO>> queryBdInfoByDoctorIdListAndUdStatus(UserDoctorSearchRequest request) {
        return Result.success(bsUserDoctorSerivce.queryBdInfoByDoctorIdListAndUdStatus(request.getDoctorIds(), request.getUdStatus()));
    }

    @Override
    public Result<String> getUserNameByAccountTypeAndUcUserId(Integer accountType, Long ucUserId) {
        return Result.success(ucUserService.getUserNameByAccountTypeAndUcUserId(ucUserId, accountType), "");
    }

    @Override
    public Result<List<String>> selectAllEffectiveBdErpId() {
        return Result.success(bsUserInfoService.selectAllEffectiveBdErpId());
    }


    @Override
    public Result<List<Long>> selectAllEffectiveBdUcId() {
        return Result.success(bsUserInfoService.selectAllEffectiveBdUcId());
    }

    @Override
    public Result<PatientPersonalDoctorDTO> selectDoctorPatientBinding(Long ucPatientId, Long ucDoctorId) {
        return Result.success(patientPersonalDoctorService.selectDoctorAndPatientRelation(ucPatientId, ucDoctorId));
    }

    @Override
    public Result<List<UcUserInfoVO>> matchingByNames(MatchUserByNameDTO matchUserByNameDTO) {

        return Result.success(ucUserService.matchingByNames(matchUserByNameDTO));
    }

    @Override
    public Result<SimpleUcUserVO> getSimpleUcUserInfoByEprId(@RequestParam("erpId") String erpId) {

        return Result.success(ucUserService.getSimpleUcUserInfoByEprId(erpId));
    }

    @Override
    public Result<List<SimpleUcUserVO>> getSimpleUcUserInfoByEprIds(List<String> erpIds) {
        return Result.success(ucUserService.getSimpleUcUserInfoByEprIds(erpIds));
    }

    @Override
    public Result<List<PatientPersonalDoctorDTO>> selectPatientBindingUnConsult(LocalDateTime createTime) {
        return Result.success(patientPersonalDoctorService.selectPatientBindingUnConsult(createTime));
    }

    @Override
    public Result<List<PatientPersonalDoctorDTO>> selectPatientBindingByUcPatientIds(List<Long> ucPatientIds) {
        return Result.success(patientPersonalDoctorService.selectPatientBindingByUcPatientIds(ucPatientIds));
    }

    @Override
    public Result<List<BsUserInfoVO>> selectBDByBdName(String bdName) {
        return Result.success(bsUserInfoService.selectBDByBdName(bdName));
    }

    @Override
    public Result<Long> getBdUcUserIdByDoctorId(Long ucDoctorId) {
        return Result.success(bsUserInfoService.getBdUcUserIdByDoctorId(ucDoctorId));
    }

    @Override
    public Result<List<DoctotIdInfoVO>> selectDoctorByUcBdIdList(List<Long> ucBdId) {
        return Result.success(bsUserInfoService.selectDoctorByUcBdIdList(ucBdId));
    }

    @Override
    public Result<UcUserResponse> getById(Long id) {
        UcUserEntity ucUserEntity = ucUserService.getById(id);
        UcUserResponse ucUserResponse = BeanUtil.toBean(ucUserEntity, UcUserResponse.class);
        return Result.success(ucUserResponse);
    }
}
