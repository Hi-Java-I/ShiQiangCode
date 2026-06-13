package com.drstrong.health.user.service.doctor.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.ProjectPatientInfoDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.user.dao.ProjectPatientInfoMapper;
import com.drstrong.health.user.dto.DoctorTeamPatientInfoDTO;
import com.drstrong.health.user.dto.request.DoctorTeamChatRecordRequest;
import com.drstrong.health.user.dto.request.activity.DoctorTeamPatientInfoListRequest;
import com.drstrong.health.user.entity.DoctorEntity;
import com.drstrong.health.user.entity.ProjectPatientInfoEntity;
import com.drstrong.health.user.enums.ActivityBindStatusEnum;
import com.drstrong.health.user.handler.PatientNoticeRecordHandler;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IProjectPatientInfoService;
import com.drstrong.health.user.vo.doctor.DoctorTeamPatientInfoVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2025/5/14 15:25
 */
@Service
@Slf4j
public class ProjectPatientInfoServiceImpl extends ServiceImpl<ProjectPatientInfoMapper, ProjectPatientInfoEntity> implements IProjectPatientInfoService {
    @Resource
    private IDoctorService doctorService;

    @Resource
    private PatientNoticeRecordHandler patientNoticeRecordHandler;

    @Override
    public Long initDoctorTeamPatientInfo(DoctorTeamPatientInfoDTO dto) {
        // 校验参数
        this.initParmaCheck(dto);
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(ProjectPatientInfoEntity::getUcPatientId, dto.getUcPatientId())
                .eq(ProjectPatientInfoEntity::getProjectId, dto.getProjectId())
                .eq(ProjectPatientInfoEntity::getBindStatus, ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue());
        List<ProjectPatientInfoEntity> list = this.list(queryWrapper);
        if (CollUtil.isNotEmpty(list)) {
            log.info("该患者已经绑定成功，dto:{}", JSONObject.toJSONString(dto));
            return null;
        }

        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper2 = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(ProjectPatientInfoEntity::getUcPatientId, dto.getUcPatientId())
                .eq(ProjectPatientInfoEntity::getProjectId, dto.getProjectId())
                .in(ProjectPatientInfoEntity::getBindStatus, Arrays.asList(ActivityBindStatusEnum.BINDING_IN_PROGRESS.getValue(), ActivityBindStatusEnum.PENDING_BINDING.getValue()))
                .orderByDesc(ProjectPatientInfoEntity::getId)
                .last("limit 1");
        ProjectPatientInfoEntity po = this.baseMapper.selectOne(queryWrapper2);
        if (Objects.nonNull(po)) {
            log.info("该患者已有绑定医生患者池，不重复生成，dto:{}", JSONObject.toJSONString(dto));
            return null;
        }

        ProjectPatientInfoEntity entity = ProjectPatientInfoEntity.builder()
                .ucPatientId(dto.getUcPatientId())
                .projectId(dto.getProjectId())
                .doctorTeamName(dto.getDoctorTeamName())
                .bindDoctorTeamId(dto.getBindDoctorTeamId())
                .competeDoctorIds(dto.getCompeteDoctorIds())
                .bindStatus(ActivityBindStatusEnum.BINDING_IN_PROGRESS.getValue())
                .bindType(dto.getBindType())
                .pickTime(new Date()).build();
        log.info("患者绑定医生团队，entity:{}", JSONObject.toJSONString(entity));
        this.save(entity);
        return entity.getId();
    }

    @Override
    public void updateBindStatus(DoctorTeamPatientInfoDTO dto) {
        ProjectPatientInfoEntity entity = baseMapper.selectById(dto.getId());
        if (Objects.isNull(entity) || ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue().equals(entity.getBindStatus())) {
            log.info("更新绑定状态时，未查询到患者绑定医生团队信息或者已绑定成功，id:{}", dto.getId());
            return;
        }
        if (ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue().equals(dto.getBindStatus()) && Objects.isNull(dto.getBindDoctorId())) {
            throw new BusinessException("绑定状态为已绑定时，绑定医生ID不能为空");
        }
        ProjectPatientInfoEntity build = null;
        if (ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue().equals(dto.getBindStatus())) {
            DoctorEntity doctor = doctorService.getById(dto.getBindDoctorId());
            build = ProjectPatientInfoEntity.builder().id(entity.getId()).bindDoctorId(dto.getBindDoctorId()).bindUcDoctorId(doctor.getUcUserId())
                    .bindStatus(dto.getBindStatus()).consultId(dto.getConsultId()).bindTime(new Date()).build();
            log.info("患者绑定医生团队中的医生，entity:{}", JSONObject.toJSONString(build));
            this.updateById(build);
        } else {
            build = ProjectPatientInfoEntity.builder().id(entity.getId()).bindStatus(dto.getBindStatus()).build();
        }
        this.updateById(build);

        // 发送mq 生成患者通知
        if (dto.getBindStatus().equals(ActivityBindStatusEnum.NOT_CONSULTED.getValue())) {
            log.info("处理生成患者通知-医生团队无人接诊-医生拒诊 , dto:{}", JSONObject.toJSONString(dto));
            patientNoticeRecordHandler.patientNoticeRecordTeamNoneAccept(Collections.singletonList(entity), "医生拒诊");
        }
    }

    @Override
    public void updateBatchBindStatus(DoctorTeamPatientInfoDTO dto) {
        if (CollUtil.isEmpty(dto.getIds())){
            return;
        }
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper2 = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .in(ProjectPatientInfoEntity::getId, dto.getIds())
                .ne(ProjectPatientInfoEntity::getBindStatus, ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue());
        List<ProjectPatientInfoEntity> entities = this.list(queryWrapper2).stream()
                .filter(i -> !ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue().equals(i.getBindStatus())).collect(Collectors.toList());
        List<ProjectPatientInfoEntity> list = entities.stream()
                .map(i -> ProjectPatientInfoEntity.builder().id(i.getId()).bindStatus(dto.getBindStatus()).build()).collect(Collectors.toList());
        if (CollUtil.isEmpty(list)) {
            log.info("批量更新绑定状态时，未查询到患者绑定医生团队信息，ids:{}", JSONObject.toJSONString(dto.getIds()));
            return;
        }
        this.updateBatchById(list);

        // 发送mq 生成患者通知
        if (dto.getBindStatus().equals(ActivityBindStatusEnum.NOT_CONSULTED.getValue())) {
            log.info("处理生成患者通知-医生团队无人接诊-定时任务扫描超时 , dto:{}", JSONObject.toJSONString(dto));
            patientNoticeRecordHandler.patientNoticeRecordTeamNoneAccept(entities, "定时任务处理");
        }
    }


    @Override
    public void bindDoctorId(DoctorTeamPatientInfoDTO dto) {
        this.bindDoctorIdCheck(dto);
        List<Integer> bindStatus = Arrays.asList(ActivityBindStatusEnum.PENDING_BINDING.getValue(), ActivityBindStatusEnum.BINDING_IN_PROGRESS.getValue(), ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue());
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(ProjectPatientInfoEntity::getUcPatientId, dto.getUcPatientId())
                .eq(ProjectPatientInfoEntity::getProjectId, dto.getProjectId())
                .in(ProjectPatientInfoEntity::getBindStatus, bindStatus);
        List<ProjectPatientInfoEntity> list = this.list(queryWrapper);
        if (CollUtil.isNotEmpty(list)) {
            log.info("该患者已经绑定成功，list:{}", JSONObject.toJSONString(list));
            return;
        }
        DoctorEntity doctor = doctorService.getById(dto.getBindDoctorId());
        ProjectPatientInfoEntity entity = ProjectPatientInfoEntity.builder()
                .ucPatientId(dto.getUcPatientId())
                .projectId(dto.getProjectId())
                .bindStatus(ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue())
                .bindType(dto.getBindType())
                .pickTime(new Date())
                .bindDoctorId(dto.getBindDoctorId())
                .bindUcDoctorId(doctor.getUcUserId())
                .consultId(dto.getConsultId())
                .bindTime(new Date()).build();

        log.info("患者绑定医生个人，entity:{}", JSONObject.toJSONString(entity));
        this.save(entity);
    }

    @Override
    public List<DoctorTeamPatientInfoVO> queryDoctorTeamPatientInfo(DoctorTeamPatientInfoListRequest request) {
        if (Objects.isNull(request)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(Objects.nonNull(request.getId()), ProjectPatientInfoEntity::getId, request.getId())
                .eq(Objects.nonNull(request.getUcPatientId()), ProjectPatientInfoEntity::getUcPatientId, request.getUcPatientId());

        List<ProjectPatientInfoEntity> list = this.baseMapper.selectList(queryWrapper);
        List<DoctorTeamPatientInfoVO> vos = list.stream().map(i -> {
            DoctorTeamPatientInfoVO vo = new DoctorTeamPatientInfoVO();
            BeanUtils.copyProperties(i, vo);
            return vo;
        }).collect(Collectors.toList());
        return vos;
    }

    @Override
    public List<DoctorTeamPatientInfoVO> queryDoctorTeamPatientInfoByIds(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .in(ProjectPatientInfoEntity::getId, ids)
                .eq(ProjectPatientInfoEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<ProjectPatientInfoEntity> list = this.baseMapper.selectList(queryWrapper);
        List<DoctorTeamPatientInfoVO> vos = list.stream().map(i -> {
            DoctorTeamPatientInfoVO vo = new DoctorTeamPatientInfoVO();
            BeanUtils.copyProperties(i, vo);
            return vo;
        }).collect(Collectors.toList());
        return vos;
    }

    @Override
    public DoctorTeamPatientInfoVO getDoctorTeamPatientInfo(DoctorTeamChatRecordRequest request) {

        ProjectPatientInfoEntity teamPatientInfo = null;
        if (request.getDoctorTeamPatientInfoId() != null) {
            teamPatientInfo = this.getById(request.getDoctorTeamPatientInfoId());
        } else {
            if (request.getProjectId() != null && request.getUcDoctorId() != null && request.getUcPatientId() != null && request.getDoctorTeamId() != null) {
                List<ProjectPatientInfoEntity> list = this.list(Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                        .eq(ProjectPatientInfoEntity::getBindType, AccountTypeEnum.DOCTOR_TEAM.getValue())
                        .eq(ProjectPatientInfoEntity::getProjectId, request.getProjectId())
                        .eq(ProjectPatientInfoEntity::getBindDoctorTeamId, request.getDoctorTeamId())
                        .eq(ProjectPatientInfoEntity::getUcPatientId, request.getUcPatientId())
                        .eq(ProjectPatientInfoEntity::getBindUcDoctorId, request.getUcDoctorId())
                        .orderByDesc(ProjectPatientInfoEntity::getId).last("limit 1")
                );
                if (CollectionUtil.isNotEmpty(list)) {
                    teamPatientInfo = list.get(0);
                }
            }
        }
        if (teamPatientInfo == null) {
            return null;
        }
        DoctorTeamPatientInfoVO vo = new DoctorTeamPatientInfoVO();
        BeanUtils.copyProperties(teamPatientInfo, vo);
        return vo;
    }

    @Override
    public ProjectPatientInfoEntity getLastInfo(Long ucPatientId, Long projectId) {
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(ProjectPatientInfoEntity::getUcPatientId, ucPatientId)
                .eq(ProjectPatientInfoEntity::getProjectId, projectId)
                .orderByDesc(ProjectPatientInfoEntity::getId)
                .last("limit 1");
        return this.baseMapper.selectOne(queryWrapper);
    }
    @Override
    public ProjectPatientInfoDTO getPatientPool(Long ucDoctorId, Long ucPatientId) {
        log.info("判断医患是否在患者池查询：ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(ProjectPatientInfoEntity::getUcPatientId, ucPatientId)
                .eq(ProjectPatientInfoEntity::getBindUcDoctorId, ucDoctorId)
                .eq(ProjectPatientInfoEntity::getBindType, AccountTypeEnum.DOCTOR_TEAM.getValue())
                .eq(ProjectPatientInfoEntity::getBindStatus, ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue())
                .orderByDesc(ProjectPatientInfoEntity::getId)
                .last("limit 1");
        ProjectPatientInfoEntity entity = this.baseMapper.selectOne(queryWrapper);

        if (entity == null) {
            return null;
        }

        ProjectPatientInfoDTO dto = new ProjectPatientInfoDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    @Override
    public List<ProjectPatientInfoDTO> patientPoolInfo(Long ucDoctorId, Long ucPatientId, Long projectId, Integer bindStatus) {
        log.info("/patientPoolInfo 查询绑定信息：ucDoctorId:{},ucPatientId:{}, projectId={}, bindStatus={}", ucDoctorId, ucPatientId, projectId, bindStatus);
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(ucPatientId != null, ProjectPatientInfoEntity::getUcPatientId, ucPatientId)
                .eq(ucDoctorId != null, ProjectPatientInfoEntity::getBindUcDoctorId, ucDoctorId)
                .eq(bindStatus != null, ProjectPatientInfoEntity::getBindStatus, bindStatus)
                .orderByDesc(ProjectPatientInfoEntity::getId);
        List<ProjectPatientInfoEntity> entities = this.baseMapper.selectList(queryWrapper);

        if (CollectionUtil.isEmpty(entities)) {
            return Lists.newArrayList();
        }

        List<ProjectPatientInfoDTO> projectPatientInfoDTOS = BeanUtil.copyToList(entities, ProjectPatientInfoDTO.class);
        log.info("/patientPoolInfo 查询绑定信息：ucDoctorId:{},ucPatientId:{}, projectId={}, bindStatus={}, response={}", ucDoctorId, ucPatientId, projectId, bindStatus, projectPatientInfoDTOS);
        return projectPatientInfoDTOS;
    }

    @Override
    public List<ProjectPatientInfoEntity> listBindingInfo(Long ucPatientId, Long projectId) {
        if (ucPatientId == null || projectId == null) {
            return Collections.emptyList();
        }
        return  this.list(Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(ProjectPatientInfoEntity::getProjectId, projectId)
                .eq(ProjectPatientInfoEntity::getUcPatientId, ucPatientId)
                .eq(ProjectPatientInfoEntity::getBindStatus, ActivityBindStatusEnum.BINDING_IN_PROGRESS.getValue()));
    }

    @Override
    public List<ProjectPatientInfoEntity> getLastInfoByProjectList(Long ucPatientId, List<Long> projectIds) {
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(ProjectPatientInfoEntity::getUcPatientId, ucPatientId)
                .in(ProjectPatientInfoEntity::getProjectId, projectIds)
                .orderByDesc(ProjectPatientInfoEntity::getId);
        return this.baseMapper.selectList(queryWrapper);
    }


    private void bindDoctorIdCheck(DoctorTeamPatientInfoDTO dto) {
        Assert.isTrue(Objects.nonNull(dto.getUcPatientId()), () -> new BusinessException("患者id不能为空"));
        Assert.isTrue(Objects.nonNull(dto.getProjectId()), () -> new BusinessException("项目id不能为空"));
        Assert.isTrue(Objects.nonNull(dto.getBindDoctorId()), () -> new BusinessException("绑定医生id不能为空"));
        Assert.isTrue(Objects.nonNull(dto.getBindType()), () -> new BusinessException("绑定类型不能为空"));
    }

    private void initParmaCheck(DoctorTeamPatientInfoDTO dto) {
        Assert.isTrue(Objects.nonNull(dto.getUcPatientId()), () -> new BusinessException("患者id不能为空"));
        Assert.isTrue(Objects.nonNull(dto.getBindType()), () -> new BusinessException("绑定类型不能为空"));
        Assert.isTrue(Objects.nonNull(dto.getProjectId()), () -> new BusinessException("项目id不能为空"));
        Assert.isTrue(Objects.nonNull(dto.getBindDoctorTeamId()), () -> new BusinessException("医生团队id不能为空"));
        Assert.isTrue(StringUtils.isNotBlank(dto.getCompeteDoctorIds()), () -> new BusinessException("推送抢单待办的医生IDs不能为空"));
    }
}
