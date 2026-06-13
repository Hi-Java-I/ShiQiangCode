package com.drstrong.health.user.service.source.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.request.activity.ActivityFindRequest;
import com.drstrong.health.user.dto.request.patient.LastUseDoctorRequest;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.dto.request.source.payload.ProjectPayloadRequest;
import com.drstrong.health.user.entity.SourceConfigEntity;
import com.drstrong.health.user.remote.CureRemotePlus;
import com.drstrong.health.user.remote.ImRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectManageService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IPatientPersonalDoctorService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.source.ISourceConfigService;
import com.drstrong.health.user.service.source.IUserInformationCommonService;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.source.ProjectPayloadResponse;
import com.drstrong.health.user.vo.source.ScanQrPayloadResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author andy
 * @CDate 2025/3/17
 */
@Slf4j
@Service
public class UserInformationCommonServiceImpl implements IUserInformationCommonService {

    @Value("${img.url}")
    private String imgUrl;

    @Value("${doctor.licence.prefix}")
    private String doctorUrlPre;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private CureRemotePlus cureRemotePlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private IPatientPersonalDoctorService patientPersonalDoctorService;

    @Resource
    private ISourceConfigService sourceConfigService;

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Resource
    private IPatientService patientService;


    @Override
    public ScanQrPayloadResponse getDoctorInformationByDoctorId(Long doctorId, Long ucDoctorId) {
        if (doctorId == null && ucDoctorId == null) {
            log.info("医生ID为空,不查询信息");
            return null;
        }
        List<DoctorVO> doctorVOS = doctorId != null ? doctorService.selectByIds(Collections.singletonList(doctorId)).getData() : doctorService.selectByUcUserIds(Collections.singletonList(ucDoctorId)).getData();

        if (CollectionUtil.isEmpty(doctorVOS)) {
            log.error("查询医生信息失败 doctorId：{}", doctorId);
            return null;
        }
        ScanQrPayloadResponse scanQrPayloadResponse = BeanUtil.toBean(doctorVOS.get(0), ScanQrPayloadResponse.class);
        scanQrPayloadResponse.setHeadUrl(imgUrl + doctorUrlPre + scanQrPayloadResponse.getHeadUrl());
        return scanQrPayloadResponse;
    }

    @Override
    public Long getDoctorInformationByPatientId(Long ucPatientId) {
        //问诊过>消息过>绑定时间
        CureConsultPatientDateVO cureConsultPatientDateVO = cureRemotePlus.getLastInfo(ucPatientId);
        if (cureConsultPatientDateVO != null) {
            log.info("查询到最近一次的问诊信息 ucPatientId:{},ucDoctorId:{}", ucPatientId, cureConsultPatientDateVO.getUcDoctorId());
            return cureConsultPatientDateVO.getUcDoctorId();
        }

        List<GroupBaseInfoVO> groupBaseInfoVOList = imRemotePlus.getPatientGroupByUcPatientIds(new HashSet<>(Collections.singletonList(ucPatientId)));
        if (CollectionUtil.isNotEmpty(groupBaseInfoVOList)) {
            List<GroupBaseInfoVO> thirdAndPrivateGroup = groupBaseInfoVOList.stream().filter(o -> Arrays.asList(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()).contains(o.getGroupType())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(thirdAndPrivateGroup)) {
                List<ChatRecordDTO> chatRecordDTOList = imRemotePlus.getEveryGroupRecentCommunicateMsgList(thirdAndPrivateGroup.stream().map(GroupBaseInfoVO::getGroupId).collect(Collectors.toList()), Arrays.asList(MsgTypeEnum.TXT.getBusinessType(), MsgTypeEnum.IMG.getBusinessType(), MsgTypeEnum.AUDIO.getBusinessType(), MsgTypeEnum.VIDEO.getBusinessType(), MsgTypeEnum.FILE.getBusinessType()), null);
                if (CollectionUtil.isNotEmpty(chatRecordDTOList)) {
                    chatRecordDTOList.sort(Comparator.comparing(ChatRecordDTO::getTimestamp).reversed());
                    GroupBaseInfoVO group = thirdAndPrivateGroup.stream().filter(o -> o.getGroupId().equals(chatRecordDTOList.get(0).getTo())).collect(Collectors.toList()).get(0);
                    List<DoctorVO> doctorVOS = doctorService.selectByUcUserIds(Objects.equals(group.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()) ? Collections.singletonList(group.getOwner()) : Collections.singletonList(Long.valueOf(group.getGroupBusinessId()))).getData();
                    if (CollectionUtil.isNotEmpty(doctorVOS)) {
                        log.info("查询到最近一次的发送消息 ucPatientId:{},ucDoctorId:{}", ucPatientId, doctorVOS.get(0).getUcUserId());
                        return doctorVOS.get(0).getUcUserId();
                    }
                }
            }
        }

        List<PatientPersonalDoctorDTO> patientPersonalDoctorDTOList = patientPersonalDoctorService.selectPatientBindingByUcPatientIds(Collections.singletonList(ucPatientId));
        if (CollectionUtil.isNotEmpty(patientPersonalDoctorDTOList)) {
            Long ucDoctorId = patientPersonalDoctorDTOList.stream().sorted(Comparator.comparing(PatientPersonalDoctorDTO::getCreateAt).reversed()).map(PatientPersonalDoctorDTO::getUcDoctorId).collect(Collectors.toList()).get(0);
            log.info("查询到最近一次的绑定信息 ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
            return ucDoctorId;
        }
        return null;
    }

    @Override
    public ActivityInfoVO getActivityProjectInfo(SourceCommonRequest sourceCommonRequest) {
        ProjectPayloadRequest projectPayloadRequest = JSON.parseObject(sourceCommonRequest.getPayload(), ProjectPayloadRequest.class);
        ActivityFindRequest activityFindRequest = new ActivityFindRequest();
        activityFindRequest.setProjectCodes(Collections.singletonList(projectPayloadRequest.getProjectCode()));
        List<ActivityInfoVO> activityInfos = activityProjectManageService.getActivityInfos(activityFindRequest);
        return CollectionUtil.isNotEmpty(activityInfos) ? activityInfos.get(0) : null;
    }


    public Object defaultInfo(SourceCommonRequest sourceCommonRequest) {
        SourceConfigEntity sourceConfigEntity = sourceConfigService.getConfigByUserTypeAndUserScene(sourceCommonRequest.getUserType(), sourceCommonRequest.getUserScene());
        return sourceConfigEntity != null && StrUtil.isNotEmpty(sourceConfigEntity.getFieldMapping()) ? JSON.parseObject(sourceConfigEntity.getFieldMapping()) : null;
    }

    @Override
    public void saveLastDoctor(List<PatientVO> patientVOList, Long ucDoctorId) {
        for (PatientVO patientVO : patientVOList) {
            patientService.saveLastUseDoctor(new LastUseDoctorRequest(patientVO.getId(), ucDoctorId));
        }
    }
}