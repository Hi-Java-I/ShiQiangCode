package com.drstrong.health.assistant.service.impl;


import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.assistant.constant.AiSceneConstant;
import com.drstrong.health.assistant.entity.MedicalGuideRecordEntity;
import com.drstrong.health.assistant.model.response.PatientDoctorInfoVO;
import com.drstrong.health.assistant.service.IChatSummaryService;
import com.drstrong.health.assistant.service.IMedicalGuideRecordService;
import com.drstrong.health.assistant.util.PatientUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ChatSummaryTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.ChatSummaryInfoVO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryLogVO;
import com.drstrong.health.imapi.domain.vo.PrivateGroupMemberInfoVO;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Service
@Slf4j
public class ChatSummaryServiceImpl implements IChatSummaryService {

    @Resource
    ImServiceApi imServiceApi;

    @Resource
    DoctorFacade doctorFacade;

    @Resource
    PatientFacade patientFacade;

    @Resource
    DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource
    UcUserFacade ucUserFacade;

    @Resource
    DhDoctorHelperFacade dhDoctorHelperFacade;

    @Resource
    private IMedicalGuideRecordService medicalGuideRecordService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${doctor.img-url.prefix}")
    private String doctorHeadUrlPrefix;

    private static final String BD_NAME_PREFIX = "BD-";
    private static final String DA_NAME_PREFIX = "健管-";
    private static final String DH_NAME_PREFIX = "医生学生-";

    private static final Integer ACCOUNT_TYPE_BD = 3;
    private static final Integer ACCOUNT_TYPE_DA = 4;
    private static final Integer ACCOUNT_TYPE_DH = 7;

    @Override
    public ChatSummaryInfoVO getChatSummary(String chatSummaryId) {
        CommonResponse<ChatSummaryInfoVO> commonResponse = imServiceApi.getChatSummary(chatSummaryId);
        Assert.isFalse(commonResponse == null || !commonResponse.isSuccess() || commonResponse.getData() == null, () -> new BusinessException(String.format("获取聊天小结失败%s", chatSummaryId)));
        ChatSummaryInfoVO chatSummaryInfoVO = commonResponse.getData();

        Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(chatSummaryInfoVO.getUcPatientId());
        Assert.isTrue(patientVOResult.isSuccess() && patientVOResult.getData() != null, () -> new BusinessException("获取患者信息失败"));
        PatientVO PatientVO = patientVOResult.getData();
        String patientName = PatientVO.getName() != null ? PatientVO.getName() : (PatientVO.getNickName() != null ? PatientVO.getNickName() : "患者" + PatientVO.getUcUserId());
        chatSummaryInfoVO.setPatientId(PatientVO.getId());
        chatSummaryInfoVO.setPatientName(patientName);
        chatSummaryInfoVO.setAge(PatientVO.getAge());
        chatSummaryInfoVO.setGender(PatientVO.getGender());
        chatSummaryInfoVO.setPatientHeadUrl(PatientVO.getHeadUrl());

        if (Objects.nonNull(chatSummaryInfoVO.getUcDoctorId()) && chatSummaryInfoVO.getUcDoctorId() > 0L) {
            Result<DoctorVO> doctorVOResult = doctorFacade.selectByUcUserId(chatSummaryInfoVO.getUcDoctorId());
            Assert.isTrue(doctorVOResult.isSuccess() && doctorVOResult.getData() != null, () -> new BusinessException("获取医生信息失败"));
            DoctorVO doctor = doctorVOResult.getData();
            chatSummaryInfoVO.setDoctorId(doctor.getId());
            chatSummaryInfoVO.setHospitalId(doctor.getHospitalId());
            chatSummaryInfoVO.setHospitalName(doctor.getHospitalName());
            chatSummaryInfoVO.setDoctorName(doctor.getName());
            chatSummaryInfoVO.setDoctorHeadUrl(doctor.getHeadUrl() != null ? doctorHeadUrlPrefix + doctor.getHeadUrl() : "");
            chatSummaryInfoVO.setAcademicTitle(doctor.getAcademicTitle());
            chatSummaryInfoVO.setDepartmentName(doctor.getDepartmentName());
        } else {
            MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(chatSummaryInfoVO.getUcPatientId());
            if (Objects.nonNull(medicalGuideRecordEntity) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
                Result<DoctorVO> doctorVOResult = doctorFacade.selectByUcUserId(medicalGuideRecordEntity.getUcDoctorId());
                Assert.isTrue(doctorVOResult.isSuccess() && doctorVOResult.getData() != null, () -> new BusinessException("获取医生信息失败"));
                DoctorVO doctor = doctorVOResult.getData();
                chatSummaryInfoVO.setDoctorId(doctor.getId());
                chatSummaryInfoVO.setHospitalId(doctor.getHospitalId());
                chatSummaryInfoVO.setHospitalName(doctor.getHospitalName());
                chatSummaryInfoVO.setDoctorName(doctor.getName());
                chatSummaryInfoVO.setDoctorHeadUrl(doctor.getHeadUrl() != null ? doctorHeadUrlPrefix + doctor.getHeadUrl() : "");
                chatSummaryInfoVO.setAcademicTitle(doctor.getAcademicTitle());
                chatSummaryInfoVO.setDepartmentName(doctor.getDepartmentName());
            }
        }

        if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), ACCOUNT_TYPE_BD)) {
            Result<BsUserInfoVO> bsUserInfoVOResult = ucUserFacade.selectByUcUserId(chatSummaryInfoVO.getCreateBy());
            Assert.isTrue(bsUserInfoVOResult.isSuccess() && bsUserInfoVOResult.getData() != null, () -> new BusinessException("获取销售信息失败"));
            BsUserInfoVO bsUserInfoEntity = bsUserInfoVOResult.getData();
            chatSummaryInfoVO.setCreateByName(bsUserInfoEntity != null ? BD_NAME_PREFIX + bsUserInfoEntity.getUserName() : BD_NAME_PREFIX);
        } else if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), ACCOUNT_TYPE_DA)) {
            Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(chatSummaryInfoVO.getCreateBy());
            Assert.isTrue(daDoctorAssistantVOResult.isSuccess() && daDoctorAssistantVOResult.getData() != null, () -> new BusinessException("获取医生助手信息失败"));
            DaDoctorAssistantVO doctorAssistant = daDoctorAssistantVOResult.getData();
            chatSummaryInfoVO.setCreateByName(doctorAssistant != null ? DA_NAME_PREFIX + doctorAssistant.getRealName() : DA_NAME_PREFIX);
        } else if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), ACCOUNT_TYPE_DH)) {
            Result<DoctorHelperInfoVO> doctorHelperInfoVOResult = dhDoctorHelperFacade.queryByUcUserId(chatSummaryInfoVO.getCreateBy());
            Assert.isTrue(doctorHelperInfoVOResult.isSuccess() && doctorHelperInfoVOResult.getData() != null, () -> new BusinessException("获取医生学生账号信息失败"));
            DoctorHelperInfoVO doctorHelperInfoVO = doctorHelperInfoVOResult.getData();
            chatSummaryInfoVO.setCreateByName(doctorHelperInfoVO != null ? DH_NAME_PREFIX + doctorHelperInfoVO.getRealName() : DH_NAME_PREFIX);
        } else if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getValue())) {
            chatSummaryInfoVO.setCreateByName(AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getDescription());
        }
        closeChatSummaryNavigation(chatSummaryId);
        return chatSummaryInfoVO;
    }

    @Override
    public PageResult<ChatSummaryInfoVO> pageChatSummary(int pageSize, int currPage) {
        CommonResponse<PageResult<ChatSummaryInfoVO>> commonResponse = imServiceApi.getChatSummaryPage(pageSize, currPage);
        return getChatSummaryInfoVOPageResult(commonResponse, pageSize, currPage);
    }

    @Override
    public PageResult<ChatSummaryInfoVO> pageChatSummaryWithParam(int pageSize, int currPage, Long ucDoctorId, Long ucPatientId) {
        CommonResponse<PageResult<ChatSummaryInfoVO>> commonResponse = imServiceApi.pageChatSummaryWithParam(pageSize, currPage, ucDoctorId, ucPatientId);
        return getChatSummaryInfoVOPageResult(commonResponse, pageSize, currPage);
    }


    @Override
    public PageResult<ChatSummaryInfoVO> pageChatSummaryWithParam(int pageSize, int currPage, Long ucDoctorId, Long ucPatientId,Long patientProfileId) {
        CommonResponse<PageResult<ChatSummaryInfoVO>> commonResponse = imServiceApi.pageChatSummaryWithParamAndPatientProfileId(pageSize, currPage, ucDoctorId, patientProfileId, ucPatientId);
        return getChatSummaryInfoVOPageResult(commonResponse, pageSize, currPage);
    }



    @Override
    public void buildChatSummaryForAiFollowupTask(String chatSummaryId) {
        if (Strings.isBlank(chatSummaryId)){
            log.info("buildChatSummaryForAiFollowupTask chatSummaryId 为空");
            return;
        }
        redisTemplate.opsForValue().set(
                String.format(AiSceneConstant.PRE_WAIT_BUY_WORK_ORDER_CHAT_SUMMARY_NAVIGATION, chatSummaryId),
                1, 3, TimeUnit.DAYS);
    }

    private PageResult<ChatSummaryInfoVO> getChatSummaryInfoVOPageResult(CommonResponse<PageResult<ChatSummaryInfoVO>> commonResponse, int pageSize, int currPage) {
        if (commonResponse == null || !commonResponse.isSuccess() || commonResponse.getData() == null) {
            return new PageResult<>(Lists.newArrayList(), 0, pageSize, currPage);
        }
        List<ChatSummaryInfoVO> chatSummaryInfoVOList = commonResponse.getData().getList();
        List<Long> doctorIdList = chatSummaryInfoVOList.stream().map(ChatSummaryInfoVO::getUcDoctorId).collect(Collectors.toList());
        List<Long> patientIdList = chatSummaryInfoVOList.stream().map(ChatSummaryInfoVO::getUcPatientId).collect(Collectors.toList());
        List<Long> bdIdList = chatSummaryInfoVOList.stream().filter(i -> i.getCreateByIdentityType().equals(ACCOUNT_TYPE_BD)).map(ChatSummaryInfoVO::getCreateBy).collect(Collectors.toList());
        List<Long> doctorAssistantIdList = chatSummaryInfoVOList.stream().filter(i -> i.getCreateByIdentityType().equals(ACCOUNT_TYPE_DA)).map(ChatSummaryInfoVO::getCreateBy).collect(Collectors.toList());
        List<Long> doctorHelperList = chatSummaryInfoVOList.stream().filter(i -> i.getCreateByIdentityType().equals(ACCOUNT_TYPE_DH)).map(ChatSummaryInfoVO::getCreateBy).collect(Collectors.toList());

        List<DoctorVO> DoctorVOList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(doctorIdList)) {
            Result<List<DoctorVO>> doctorVOListResult = doctorFacade.selectByUcUserIds(doctorIdList);
            if (Objects.nonNull(doctorVOListResult) && CollectionUtils.isNotEmpty(doctorVOListResult.getData())) {
                DoctorVOList = doctorVOListResult.getData();
            }
        }
        List<PatientVO> PatientVOList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(patientIdList)) {
            Result<List<PatientVO>> patientListResult = patientFacade.selectByUcUserIds(patientIdList);
            if (Objects.nonNull(patientListResult) && CollectionUtils.isNotEmpty(patientListResult.getData())) {
                PatientVOList = patientListResult.getData();
            }
        }
        List<BsUserInfoVO> bsUserDoctorVOList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(bdIdList)) {
            Result<List<BsUserInfoVO>> BsUserInfoVoListResult = ucUserFacade.selectByUcUserIds(bdIdList);
            if (Objects.nonNull(BsUserInfoVoListResult) && CollectionUtils.isNotEmpty(BsUserInfoVoListResult.getData())) {
                bsUserDoctorVOList = BsUserInfoVoListResult.getData();
            }
        }
        List<DaDoctorAssistantVO> doctorAssistantList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(doctorAssistantIdList)) {
            Result<List<DaDoctorAssistantVO>> DaDoctorAssistantVoListResult = daDoctorAssistantFacade.selectAssistantByUserIdList(doctorAssistantIdList);
            if (Objects.nonNull(DaDoctorAssistantVoListResult) && CollectionUtils.isNotEmpty(DaDoctorAssistantVoListResult.getData())) {
                doctorAssistantList = DaDoctorAssistantVoListResult.getData();
            }
        }
        List<DoctorHelperInfoVO> doctorHelperInfoVOList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(doctorHelperList)) {
            Result<List<DoctorHelperInfoVO>> doctorHelperVoListResult = dhDoctorHelperFacade.queryByUcUserIdList(doctorHelperList);
            if (Objects.nonNull(doctorHelperVoListResult) && CollectionUtils.isNotEmpty(doctorHelperVoListResult.getData())) {
                doctorHelperInfoVOList = doctorHelperVoListResult.getData();
            }
        }
        Map<Long, DoctorVO> doctorMap = DoctorVOList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));
        Map<Long, PatientVO> patientMap = PatientVOList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v, (v1, v2) -> {
            return PatientUtil.getLatestPatientByList(Arrays.asList(v1, v2));
        }));
        Map<Long, BsUserInfoVO> bsUserDoctorMap = bsUserDoctorVOList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));
        Map<Long, DaDoctorAssistantVO> doctorAssistantMap = doctorAssistantList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));
        Map<Long, DoctorHelperInfoVO> doctorHelperMap = doctorHelperInfoVOList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));
        chatSummaryInfoVOList.forEach(chatSummaryInfoVO -> {
            DoctorVO doctor = doctorMap.get(chatSummaryInfoVO.getUcDoctorId());
            chatSummaryInfoVO.setDoctorName(doctor != null ? doctor.getName() : "");

            PatientVO PatientVO = patientMap.get(chatSummaryInfoVO.getUcPatientId());
            chatSummaryInfoVO.setPatientName(PatientVO != null ? "" + (PatientVO.getName() != null ? PatientVO.getName() : (PatientVO.getNickName() != null ? PatientVO.getNickName() : "患者" + PatientVO.getUcUserId())) : "");
            if (Objects.nonNull(chatSummaryInfoVO.getType()) && ObjectUtil.equals(chatSummaryInfoVO.getType(), ChatSummaryTypeEnum.GUIDE_RESULT_TYPE.getCode())) {
                chatSummaryInfoVO.setCreateByName("智能医助");
                chatSummaryInfoVO.setCanChange(1);
            } else if (ObjectUtil.equals(chatSummaryInfoVO.getType(), ChatSummaryTypeEnum.PRESCRIPTION_WAIT_BUY.getCode())
                    || ObjectUtil.equals(chatSummaryInfoVO.getType(), ChatSummaryTypeEnum.CHAT_FOLLOWUP_TASK.getCode())
                    || ObjectUtil.equals(chatSummaryInfoVO.getType(), ChatSummaryTypeEnum.CHAT_FOLLOWUP_REMIND.getCode())
                    || ObjectUtil.equals(chatSummaryInfoVO.getType(), ChatSummaryTypeEnum.CHAT_PATIENT_PRIVATE.getCode())
                    || ObjectUtil.equals(chatSummaryInfoVO.getType(), ChatSummaryTypeEnum.CHAT_FOLLOWUP_DATE_DISAGREE.getCode())
                    || ObjectUtil.equals(chatSummaryInfoVO.getType(), ChatSummaryTypeEnum.CHAT_SUPPLEMENT_MEDICAL.getCode())
            ) {
                chatSummaryInfoVO.setCreateByName("智能医助");
            } else {
                if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), ACCOUNT_TYPE_BD)) {
                    BsUserInfoVO bsUserInfoEntity = bsUserDoctorMap.get(chatSummaryInfoVO.getCreateBy());
                    chatSummaryInfoVO.setCreateByName(bsUserInfoEntity != null ? BD_NAME_PREFIX + bsUserInfoEntity.getUserName() : BD_NAME_PREFIX);
                }
                if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), ACCOUNT_TYPE_DA)) {
                    DaDoctorAssistantVO doctorAssistant = doctorAssistantMap.get(chatSummaryInfoVO.getCreateBy());
                    chatSummaryInfoVO.setCreateByName(doctorAssistant != null ? DA_NAME_PREFIX + doctorAssistant.getRealName() : DA_NAME_PREFIX);
                }
                if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), ACCOUNT_TYPE_DH)) {
                    DoctorHelperInfoVO doctorHelperInfoVO = doctorHelperMap.get(chatSummaryInfoVO.getCreateBy());
                    chatSummaryInfoVO.setCreateByName(doctorHelperInfoVO != null ? DH_NAME_PREFIX + doctorHelperInfoVO.getRealName() : DH_NAME_PREFIX);
                }
                //当前用户角色
                Long ucUserId = UserUtil.getUserId();
                Integer userType = UserUtil.getIdentityType();
                if (Objects.equals(ucUserId, chatSummaryInfoVO.getCreateBy()) && Objects.equals(userType, chatSummaryInfoVO.getCreateByIdentityType())) {
                    chatSummaryInfoVO.setCanChange(1);
                } else {
                    chatSummaryInfoVO.setCanChange(0);
                }
            }
        });
        return commonResponse.getData();
    }

    @Override
    public PageResult<ChatSummaryLogVO> pageChatSummaryLog(String chatSummaryId, int pageSize, int currPage) {
        CommonResponse<PageResult<ChatSummaryLogVO>> commonResponse = imServiceApi.getChatSummaryLog(chatSummaryId, pageSize, currPage);
        if (commonResponse == null || !commonResponse.isSuccess() || commonResponse.getData() == null) {
            log.info("获取聊天小结-操作日志失败 chatSummaryId:{}, pageSize:{},currPage:{}", chatSummaryId, pageSize, currPage);
            throw new BusinessException("获取聊天小结操作日志失败");
        }
        List<ChatSummaryLogVO> chatSummaryLogVOList = commonResponse.getData().getList();
        List<Long> bdIdList = chatSummaryLogVOList.stream().filter(i -> i.getCreateByIdentityType().equals(ACCOUNT_TYPE_BD)).map(ChatSummaryLogVO::getCreateBy).collect(Collectors.toList());
        List<Long> doctorAssistantIdList = chatSummaryLogVOList.stream().filter(i -> i.getCreateByIdentityType().equals(ACCOUNT_TYPE_DA)).map(ChatSummaryLogVO::getCreateBy).collect(Collectors.toList());
        List<Long> doctorHelperIdList = chatSummaryLogVOList.stream().filter(i -> i.getCreateByIdentityType().equals(ACCOUNT_TYPE_DH)).map(ChatSummaryLogVO::getCreateBy).collect(Collectors.toList());

        List<BsUserInfoVO> bsUserDoctorVOList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(bdIdList)) {
            Result<List<BsUserInfoVO>> BsUserInfoVoListResult = ucUserFacade.selectByUcUserIds(bdIdList);
            if (CollectionUtils.isNotEmpty(BsUserInfoVoListResult.getData())) {
                bsUserDoctorVOList = BsUserInfoVoListResult.getData();
            }
        }
        List<DaDoctorAssistantVO> doctorAssistantList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(doctorAssistantIdList)) {
            Result<List<DaDoctorAssistantVO>> DaDoctorAssistantVoListResult = daDoctorAssistantFacade.selectAssistantByUserIdList(doctorAssistantIdList);
            if (CollectionUtils.isNotEmpty(DaDoctorAssistantVoListResult.getData())) {
                doctorAssistantList = DaDoctorAssistantVoListResult.getData();
            }
        }
        List<DoctorHelperInfoVO> doctorHelperInfoVOList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(doctorHelperIdList)) {
            Result<List<DoctorHelperInfoVO>> doctorHelperVoListResult = dhDoctorHelperFacade.queryByUcUserIdList(doctorHelperIdList);
            if (Objects.nonNull(doctorHelperVoListResult) && CollectionUtils.isNotEmpty(doctorHelperVoListResult.getData())) {
                doctorHelperInfoVOList = doctorHelperVoListResult.getData();
            }
        }

        Map<Long, BsUserInfoVO> bsUserDoctorMap = bsUserDoctorVOList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));
        Map<Long, DaDoctorAssistantVO> doctorAssistantMap = doctorAssistantList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));
        Map<Long, DoctorHelperInfoVO> doctorHelperMap = doctorHelperInfoVOList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));

        chatSummaryLogVOList.forEach(ChatSummaryLogVO -> {
            if (Objects.equals(ChatSummaryLogVO.getCreateByIdentityType(), ACCOUNT_TYPE_BD)) {
                BsUserInfoVO bsUserInfoEntity = bsUserDoctorMap.get(ChatSummaryLogVO.getCreateBy());
                ChatSummaryLogVO.setName(bsUserInfoEntity != null ? BD_NAME_PREFIX + bsUserInfoEntity.getUserName() : BD_NAME_PREFIX);
            }
            if (Objects.equals(ChatSummaryLogVO.getCreateByIdentityType(), ACCOUNT_TYPE_DA)) {
                DaDoctorAssistantVO doctorAssistant = doctorAssistantMap.get(ChatSummaryLogVO.getCreateBy());
                ChatSummaryLogVO.setName(doctorAssistant != null ? DA_NAME_PREFIX + doctorAssistant.getRealName() : DA_NAME_PREFIX);
            }
            if (Objects.equals(ChatSummaryLogVO.getCreateByIdentityType(), ACCOUNT_TYPE_DH)) {
                DoctorHelperInfoVO doctorHelperInfoVO = doctorHelperMap.get(ChatSummaryLogVO.getCreateBy());
                ChatSummaryLogVO.setName(doctorHelperInfoVO != null ? DH_NAME_PREFIX + doctorHelperInfoVO.getRealName() : DH_NAME_PREFIX);
            }
            if (Objects.equals(ChatSummaryLogVO.getCreateByIdentityType(), 0) && ChatSummaryLogVO.getCreateBy() == 0L && ChatSummaryLogVO.getFirstUpdate()) {
                ChatSummaryLogVO.setName("智能医助");
            }
            if (Objects.equals(ChatSummaryLogVO.getCreateByIdentityType(), AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getValue())) {
                ChatSummaryLogVO.setName("智能医助");
            }
        });
        return commonResponse.getData();
    }

    @Override
    public PatientDoctorInfoVO getDoctorPatientInfo(String groupId) {

        CommonResponse<PrivateGroupMemberInfoVO> commonResponse = imServiceApi.getPrivateChatGroupMemberInfo(groupId);
        Assert.isFalse(commonResponse == null || !commonResponse.isSuccess() || commonResponse.getData() == null, () -> new BusinessException(String.format("获取私聊群失败%s", groupId)));
        PrivateGroupMemberInfoVO privateGroupMemberInfoVO = commonResponse.getData();

        Result<DoctorVO> doctorVOResult = doctorFacade.selectByUcUserId(Long.valueOf(privateGroupMemberInfoVO.getGroupBusinessId()));
        Assert.isTrue(doctorVOResult.isSuccess() && doctorVOResult.getData() != null, () -> new BusinessException("获取医生信息失败"));
        DoctorVO doctor = doctorVOResult.getData();

        Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(privateGroupMemberInfoVO.getOwner());
        Assert.isTrue(patientVOResult.isSuccess() && patientVOResult.getData() != null, () -> new BusinessException("获取患者信息失败"));
        PatientVO PatientVO = patientVOResult.getData();

        PatientDoctorInfoVO patientDoctorInfoVO = new PatientDoctorInfoVO();

        String patientName = PatientVO.getName() != null ? PatientVO.getName() : (PatientVO.getNickName() != null ? PatientVO.getNickName() : "患者" + PatientVO.getUcUserId());
        patientDoctorInfoVO.setDoctorId(doctor.getId());
        patientDoctorInfoVO.setDoctorName(doctor.getName());

        patientDoctorInfoVO.setPatientId(PatientVO.getId());
        patientDoctorInfoVO.setPatientName(patientName);
        patientDoctorInfoVO.setAge(PatientVO.getAge());
        patientDoctorInfoVO.setGender(PatientVO.getGender());

        return patientDoctorInfoVO;
    }

    private void closeChatSummaryNavigation(String chatSummaryId) {
        if (StrUtil.isEmpty(chatSummaryId)) {
            return;
        }
        try {
            String key = String.format(AiSceneConstant.PRE_WAIT_BUY_WORK_ORDER_CHAT_SUMMARY_NAVIGATION, chatSummaryId);
            Boolean hasKey = redisTemplate.hasKey(key);
            if (BooleanUtil.isTrue(hasKey)) {
                redisTemplate.delete(key);
            }
        } catch (Exception e) {
            log.error("关闭AI小结导航异常", e);
        }
    }
}
