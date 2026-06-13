package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.dto.FileDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.cure.dto.PatientStartConsultDTO;
import com.drstrong.health.cure.service.handler.PatientProfileHandler;
import com.drstrong.health.imapi.domain.vo.MsgVO;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.drstrong.health.common.im.MedicalConditionDescriptionMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.cure.plus.DoctorFeignPlus;
import com.drstrong.health.cure.plus.ImServicePlus;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;

import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.MedicalConditionDescriptionDTO;
import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.vo.checklist.ChecklistSimpleVO;
import com.drstrong.health.cure.entity.MedicalConditionDescriptionEntity;
import com.drstrong.health.cure.mapper.MedicalConditionDescriptionMapper;
import com.drstrong.health.cure.plus.EmrFeignPlus;
import com.drstrong.health.cure.service.IMedicalConditionDescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <p>
 * 病情描述 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-10-31
 */
@Service
@Slf4j
public class IMedicalConditionDescriptionServiceImpl extends ServiceImpl<MedicalConditionDescriptionMapper, MedicalConditionDescriptionEntity> implements IMedicalConditionDescriptionService {

    @Resource
    private EmrFeignPlus emrFeignPlus;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private ImServicePlus imServicePlus;

    @Resource
    private PatientProfileHandler patientProfileHandler;

    @Override
    public MedicalConditionDescriptionEntity saveRecord(MedicalConditionDescriptionDTO dto) {
        MedicalConditionDescriptionEntity entity = getByConsultId(dto.getConsultId());
        if (ObjectUtil.isNotNull(entity)) {
            log.error("已存在病情描述记录");
            return entity;
        }
        MedicalConditionDescriptionEntity description = MedicalConditionDescriptionEntity.builder()
                .businessType(ObjectUtil.isNull(dto.getBusinessType()) ? MedicalConditionDescriptionBussinessTypeEnum.GRAPHIC_CONSULTATION.getValue() : dto.getBusinessType())
                .ucDoctorId(dto.getUcDoctorId()).ucPatientId(dto.getUcPatientId())
                .checklistId(ObjectUtil.isNotNull(dto.getChecklistId()) ? dto.getChecklistId() : 0L)
                .businessId(dto.getConsultId()).description(StrUtil.isEmpty(dto.getDescription()) ? StrUtil.EMPTY : dto.getDescription()).build();
        this.save(description);
        return description;
    }

    @Override
    public MedicalConditionDescriptionEntity getByConsultId(Long businessId) {
        LambdaQueryWrapper<MedicalConditionDescriptionEntity> wrapper = Wrappers.<MedicalConditionDescriptionEntity>lambdaQuery()
                .eq(MedicalConditionDescriptionEntity::getBusinessId, businessId)
                .eq(MedicalConditionDescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .last("limit 1");
        return this.getOne(wrapper);
    }

    @Override
    public List<MedicalConditionDescriptionEntity> listByConsultIdList(List<Long> businessIdList) {
        if (CollectionUtil.isEmpty(businessIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<MedicalConditionDescriptionEntity> wrapper = Wrappers.<MedicalConditionDescriptionEntity>lambdaQuery()
                .in(MedicalConditionDescriptionEntity::getBusinessId, businessIdList)
                .eq(MedicalConditionDescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public void submitMedicalConsultation(MedicalConditionDescriptionDTO dto) {
        log.info("提交病情描述param:{}", JSONUtil.toJsonStr(dto));
        Long ucDoctorId = dto.getUcDoctorId();
        Long ucPatientId = dto.getUcPatientId();
        if (ObjectUtil.hasNull(ucDoctorId, ucPatientId)) {
            throw new BusinessException("医患用户中心ID不能为空");
        }
        if (StrUtil.isEmpty(dto.getDescription()) && CollUtil.isEmpty(dto.getUrlList())) {
            throw new BusinessException("内容不能为空");
        }
        LambdaQueryWrapper<MedicalConditionDescriptionEntity> wrapper = Wrappers.<MedicalConditionDescriptionEntity>lambdaQuery()
                .eq(MedicalConditionDescriptionEntity::getUcDoctorId, ucDoctorId)
                .eq(MedicalConditionDescriptionEntity::getUcPatientId, ucPatientId)
                .eq(MedicalConditionDescriptionEntity::getBusinessType, dto.getBusinessType())
                .eq(MedicalConditionDescriptionEntity::getBusinessId, dto.getConsultId())
                .eq(MedicalConditionDescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .last("limit 1");
        MedicalConditionDescriptionEntity entity = this.getOne(wrapper);
        if (ObjectUtil.isNull(entity)) {
            throw new BusinessException("病情描述记录不存在");
        }
        if (ObjectUtil.equals(entity.getAddState(), 1)) {
            throw new BusinessException("病情描述记录已提交");
        }
        if (CollUtil.isNotEmpty(dto.getUrlList())) {
            PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
            Long patientProfileId = patientProfileHandler.getPatientProfileId(ucDoctorId, patientVO.getId(), ucPatientId);
            entity.setChecklistId(uploadConsultChecklist(ucPatientId, patientProfileId, ucDoctorId, dto.getUrlList()));
        }
        entity.setDescription(dto.getDescription());
        entity.setAddState(1);
        entity.setAddTime(DateUtil.getCurrentDate());
        entity.setChangedBy(entity.getUcPatientId());
        this.updateById(entity);
        //推送消息
        sendMedicalConsultationMessage(entity, dto.getUrlList());
    }

    private void sendMedicalConsultationMessage(MedicalConditionDescriptionEntity conditionDescription, List<FileDTO> urlList) {
        CommonResponse<String> response = imServicePlus.getGroupId(conditionDescription.getUcDoctorId(), conditionDescription.getUcPatientId());
        if (!response.isSuccess() || StrUtil.isEmpty(response.getData())) {
            return;
        }
        String groupId = response.getData();
        MedicalConditionDescriptionMessage descriptionMessage = MedicalConditionDescriptionMessage.builder()
                .ucDoctorId(conditionDescription.getUcDoctorId())
                .ucPatientId(conditionDescription.getUcPatientId())
                .businessType(conditionDescription.getBusinessType())
                .businessId(conditionDescription.getBusinessId())
                .consultId(conditionDescription.getBusinessId())
                .descriptionContent(conditionDescription.getDescription())
                .checklistId(conditionDescription.getChecklistId())
                .images(urlList.stream().map(FileDTO::getFilePath).collect(Collectors.toList()))
                .addTime(DateUtil.getCurrentFormatDateTime())
                .build();
        CustomMessageDTO customMessageDTO = new CustomMessageDTO();
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setFrom(StrUtil.toString(conditionDescription.getUcPatientId()));
        customMessageDTO.setFromType(UserTypeEnum.PATIENT);
        customMessageDTO.setTo(groupId);
        customMessageDTO.setMsgType(MsgTypeEnum.MEDICAL_CONDITION_DESCRIPTION.getBusinessType());
        customMessageDTO.setData(BeanUtil.beanToMap(descriptionMessage, new HashMap<>(), CopyOptions.create().setIgnoreNullValue(true)));
        MsgVO msgVO = imServicePlus.sendCustomMessageWithGroup(customMessageDTO);
        log.info("病情描述发送成功,msgId:{}", msgVO.getMsgId());
    }

    @Override
    public Long uploadConsultChecklist(Long ucPatientId, Long patientProfileId, Long ucDoctorId, List<FileDTO> urlList) {
        PatientVO patient = patientFeignPlus.selectByUcUserId(ucPatientId);
        DoctorVO doctor = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);

        ChecklistClinicalDTO checklist = new ChecklistClinicalDTO();
        checklist.setUploadTime(new Date());
        checklist.setPatientId(patient.getId());
        checklist.setPatientName(patient.getName());
        checklist.setUcPatientId(patient.getUcUserId());
        checklist.setDoctorId(doctor.getId());
        checklist.setUcDoctorId(doctor.getUcUserId());
        checklist.setSource(ChecklistSourceEnum.MEDICAL_CONSULTATION_UPLOAD.getCode());
        checklist.setChecklistUrlList(urlList);
        checklist.setPatientProfileId(patientProfileId);
        ChecklistSimpleVO result = emrFeignPlus.uploadMedicalConsultationChecklist(checklist);
        return Optional.ofNullable(result).map(ChecklistSimpleVO::getId).orElse(0L);
    }
}
