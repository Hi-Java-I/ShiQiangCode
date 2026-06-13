package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.constants.ActivityGroupConstant;
import com.naiterui.ehp.bp.domain.activity.request.BatchExitGroupRequest;
import com.naiterui.ehp.bp.domain.activity.request.BatchJoinGroupRequest;
import com.naiterui.ehp.bp.domain.activity.request.GroupInfoRequest;
import com.naiterui.ehp.bp.domain.activity.request.QueryGroupPatientListRequest;
import com.naiterui.ehp.bp.domain.group.DoctorListVO;
import com.naiterui.ehp.bp.domain.group.PatientGroupVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.remote.pro.DoctorFacadePlus;
import com.naiterui.ehp.bs.doctor.remote.pro.PatientFacadePlus;
import com.naiterui.ehp.bs.doctor.service.IAssistantOperateGroupService;
import com.naiterui.ehp.bs.doctor.service.IPatientGroupV2Service;
import com.naiterui.ehp.bs.doctor.service.activityGroup.IActivityGroupPatientDetailService;
import com.naiterui.ehp.bs.doctor.service.group.GroupFactory;
import com.naiterui.ehp.bs.doctor.utils.GroupUtil;
import com.naiterui.ehp.bs.doctor.vo.PatientGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientVo;
import com.naiterui.ehp.bs.doctor.vo.usercenter.PatientGroupUserDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2023/4/25
 */
@Slf4j
@Service
public class AssistantOperateGroupServiceImpl implements IAssistantOperateGroupService {

    @Autowired
    private IPatientGroupV2Service patientGroupV2Service;

    @Autowired
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    @Autowired
    private GroupFactory groupFactory;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Override
    public List<PatientGroupVo> getDoctorAllGroup(Long doctorId, Long patientId) {
        if (doctorId == null) {
            log.info("获取医生所有分组，医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        return patientGroupV2Service.getAllGroupListByDoctor(doctorId, patientId);
    }

    @Override
    public PatientGroupUserDetailVO getGroupPatientList(Long doctorId, Long groupId, Boolean systemGroupFlag) {
        List<PatientGroupUserDetailVO> list = patientGroupV2Service.listUserAllGroupAndPatient(doctorId);
        PatientGroupUserDetailVO vo = new PatientGroupUserDetailVO();
        list = list.stream().filter(item -> Objects.equals(item.getSystemGroupFlag(), systemGroupFlag) && Objects.equals(item.getId(), groupId)).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(list) && Objects.equals(list.size(), 1)) {
            vo = list.get(0);
        }
        return vo;
    }

    @Override
    public List<PatientGroupVo> listAllGroup(Long doctorId) {
        return patientGroupV2Service.getAllPatientGroupListByDoctorId(doctorId);
    }

    @Override
    public void addGroup(Integer operType, Long doctorId, String groupName) {
        log.info("{}操作医生id为：{}，新增组：{}", OperateTypeEnum.getValueByCode(operType), doctorId, groupName);
        groupName = GroupUtil.handleName(groupName);
        if (StringUtils.isBlank(groupName)) {
            log.error("添加医生分组失败，组名为空");
            throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
        }

        GroupUtil.checkGroupNameLength(groupName);

        GroupUtil.checkGroupNameFormat(groupName);

        if (this.patientGroupV2Service.findExsitGroupName(doctorId, groupName, null)) {
            log.error("添加医生分组失败，组名已存在");
            throw new BusinessException(ExceptionCodes.PATIENT_GROUP_EXSIT);
        }

        this.patientGroupV2Service.saveGroup(doctorId, groupName);
    }

    @Override
    public List<PatientVo> inGroup(Long doctorId, Long groupId) {
        return patientGroupV2Service.listUserListInGroup(doctorId, groupId);
    }

    @Override
    public ResponseVO<Void> addUser(Long doctorId, Long groupId, Long ucUserId, Integer operType, String patientIds, Boolean systemGroupFlag) {
        ResponseVO<Void> response = PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
        if (Boolean.TRUE.equals(systemGroupFlag)) {
            BatchJoinGroupRequest request = new BatchJoinGroupRequest();
            request.setActivityTemplateId(groupId);
            DoctorVO doctorVo = doctorFacadePlus.selectDoctorById(doctorId);
            request.setUcDoctorId(doctorVo.getUcUserId());
            List<Long> patientIdList = Arrays.stream(patientIds.split(",")).map(Long::parseLong).collect(Collectors.toList());
            List<PatientVO> patientVoList = patientFacadePlus.selectPatientListByIdList(patientIdList);
            List<Long> ucPatientIdList = patientVoList.stream().map(PatientVO::getUcUserId).collect(Collectors.toList());
            request.setUcPatientIds(ucPatientIdList);
            request.setOperType(operType);
            request.setOperUcUserId(ucUserId);
            response = activityGroupPatientDetailService.batchJoinGroupByPatientIds(request);
//            response = groupFactory.getGroupServiceByAccountType(GroupUtil.getAccountTypeByOperateType(operType)).batchAddPatientToActivityGroup(request);
        } else {
            patientGroupV2Service.saveUser2Group(groupId, patientIds);
//            response = groupFactory.getGroupServiceByAccountType(GroupUtil.getAccountTypeByOperateType(operType)).batchAddPatientToCommonGroup(groupId, patientIds);
        }
        return response;
    }

    @Override
    public ResponseVO<Void> removeUser(Long doctorId, Long groupId, Long ucUserId, Integer operType, String patientIds, Boolean systemGroupFlag) {
        ResponseVO<Void> response = PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        if (Boolean.TRUE.equals(systemGroupFlag)) {
            BatchExitGroupRequest request = new BatchExitGroupRequest();
            request.setOperType(operType);
            request.setGroupStatus(buildGroupStatusByOperType(operType));
            request.setOperUcUserId(ucUserId);
            request.setActivityTemplateId(groupId);
            DoctorVO doctorVo = doctorFacadePlus.selectDoctorById(doctorId);
            request.setUcDoctorId(doctorVo.getUcUserId());
            List<Long> patientIdList = Arrays.stream(patientIds.split(",")).map(Long::parseLong).collect(Collectors.toList());
            List<PatientVO> patientVoList = patientFacadePlus.selectPatientListByIdList(patientIdList);
            List<Long> ucPatientIdList = patientVoList.stream().map(PatientVO::getUcUserId).collect(Collectors.toList());
            request.setUcPatientIds(ucPatientIdList);
            response = activityGroupPatientDetailService.batchExitGroupByPatientIds(request);
//            response = groupFactory.getGroupServiceByAccountType(GroupUtil.getAccountTypeByOperateType(operType)).batchRemovePatientFromActivityGroup(request);
        } else {
            patientGroupV2Service.deleteUser2Group(groupId, patientIds);
//            response = groupFactory.getGroupServiceByAccountType(GroupUtil.getAccountTypeByOperateType(operType)).batchRemovePatientFromCommonGroup(groupId, patientIds);
        }
        return response;
    }

    private Integer buildGroupStatusByOperType(Integer operType) {
        Integer status = 0;
        if (Objects.equals(operType, OperateTypeEnum.DOCTOR.getCode())) {
            status = ActivityGroupConstant.DOCTOR_EXIT_GROUP_STATUS;
        } else if (Objects.equals(operType, OperateTypeEnum.SALES_PERSON.getCode())) {
            status = ActivityGroupConstant.ASSISTANT_EXIT_GROUP_STATUS;
        } else if (Objects.equals(operType, OperateTypeEnum.CMS.getCode())) {
            status = ActivityGroupConstant.CMS_EXIT_GROUP_STATUS;
        }
        return status;
    }

    @Override
    public List<Long> inGroupPatientIdList(Long doctorId, Long groupId, Boolean systemGroupFlag) {
        return patientGroupV2Service.inGroupPatientIdList(doctorId, groupId, systemGroupFlag);
    }

    @Override
    public void removeGroup(Integer operType, Long doctorId, String ids) {
        log.info("{}操作医生id为：{}，移除组：{}", OperateTypeEnum.getValueByCode(operType), doctorId, ids);
        if (ids != null) {
            String[] idArr = ids.split(",");
            for (String id : idArr) {
                patientGroupV2Service.deleteGroup(Long.valueOf(id));
            }
        }
    }

    @Override
    public ResponseVO<Void> doctorModifyPatientGroup(Long doctorId, Long patientId, Long ucUserId, Integer operType, String groupIds, Long activityGroupId) {
        if (doctorId == null || patientId == null || groupIds == null) {
            log.info("从分组中添加或者移除患者，医生id、患者id或组id串为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 添加或移除操作 普通组
        patientGroupV2Service.updatePatientIncluded(doctorId, patientId, groupIds);
        // 添加或移除操作 临观组
        return activityGroupPatientDetailService.checkAndOperateGroup(operType, ucUserId, doctorId, patientId, activityGroupId);
    }

    @Override
    public void updateGroup(Integer operType, Long doctorId, Long groupId, String groupName) {
        log.info("{}操作医生id为：{}，组id：{}改名为：{}", OperateTypeEnum.getValueByCode(operType), doctorId, groupId, groupName);
        // 处理名称
        groupName = GroupUtil.handleName(groupName);
        if (StringUtils.isBlank(groupName)) {
            log.error("添加医生分组失败，组名为空");
            throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
        }

        // 校验长度
        GroupUtil.checkGroupNameLength(groupName);

        // 校验格式
        GroupUtil.checkGroupNameFormat(groupName);

        patientGroupV2Service.updateGroup(doctorId, groupId, groupName);
    }

    @Override
    public List<DoctorListVO> getAllDoctorAndGroup(List<Long> doctorIdList) {
        List<DoctorListVO> list = new ArrayList<>();
        doctorIdList.forEach(l -> {
            DoctorListVO vo = new DoctorListVO();
            vo.setDoctorId(l);
            DoctorVO doctorVo = doctorFacadePlus.selectDoctorById(l);
            vo.setDoctorName(doctorVo.getName());
            List<PatientGroupVo> groupVoList = patientGroupV2Service.getAllGroupListByDoctor(l, null);
            List<PatientGroupVO> groupList = listDeal(groupVoList);
            vo.setGroupList(groupList);
            list.add(vo);
        });
        return list;
    }

    @Override
    public List<Long> inSelectGroupUcPatientIdList(QueryGroupPatientListRequest request) {
        DoctorVO doctorVo = doctorFacadePlus.selectDoctorByUcUserId(request.getUcDoctorId());
        List<PatientGroupUserDetailVO> list = patientGroupV2Service.listUserAllGroupAndPatient(doctorVo.getId());
        List<GroupInfoRequest> groupList = request.getGroupList();
        List<Long> ucPatientIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(groupList)) {
            List<PatientVo> patientVoList = new ArrayList<>();
            groupList.forEach(l -> {
                List<PatientGroupUserDetailVO> tempList;
                if (Objects.equals(l.getGroupId(), -1L)) {
                    tempList = list.stream().filter(item -> Objects.equals(item.getSystemGroupFlag(), l.getActivityFlag()) && Objects.equals(item.getGroupName(), PatientGroupUserDetailVO.UN_GROUP_NAME)).collect(Collectors.toList());
                } else {
                    tempList = list.stream().filter(item -> Objects.equals(item.getSystemGroupFlag(), l.getActivityFlag()) && Objects.equals(item.getId(), l.getGroupId())).collect(Collectors.toList());
                }
                if (CollUtil.isNotEmpty(tempList) && Objects.equals(tempList.size(), 1)) {
                    patientVoList.addAll(tempList.get(0).getPatientVoList());
                }
            });
            ucPatientIdList = patientVoList.stream().map(PatientVo::getUcPatientId).collect(Collectors.toList());
        }
        return ucPatientIdList;
    }

    @Override
    public DoctorListVO getAllGroupByDoctorId(Long doctorId) {
        List<PatientGroupUserDetailVO> list = patientGroupV2Service.listUserAllGroupAndPatient(doctorId);
        DoctorListVO vo = new DoctorListVO();
        List<PatientGroupVO> groupList = new ArrayList<>();
        list.forEach(l -> {
            PatientGroupVO group = new PatientGroupVO();
            BeanUtils.copyProperties(l, group);
            group.setGroupCount(Long.valueOf(Optional.ofNullable(l.getGroupCount()).orElse(0)));
            groupList.add(group);
        });
        vo.setGroupList(groupList);
        return vo;
    }

    private List<PatientGroupVO> listDeal(List<PatientGroupVo> groupVoList) {
        List<PatientGroupVO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(groupVoList)) {
            groupVoList.forEach(l -> {
                PatientGroupVO vo = new PatientGroupVO();
                BeanUtils.copyProperties(l, vo);
                list.add(vo);
            });
        }
        return list;
    }

}
