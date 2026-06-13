package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.domain.activity.request.QueryGroupPatientListRequest;
import com.naiterui.ehp.bp.domain.group.DoctorListVO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.vo.PatientGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientVo;
import com.naiterui.ehp.bs.doctor.vo.usercenter.PatientGroupUserDetailVO;

import java.util.List;

/**
 * @author liping
 * @since 2023/4/25
 */
public interface IAssistantOperateGroupService {

    List<PatientGroupVo> getDoctorAllGroup(Long doctorId, Long patientId);

    PatientGroupUserDetailVO getGroupPatientList(Long doctorId, Long groupId, Boolean systemGroupFlag);

    List<PatientGroupVo> listAllGroup(Long doctorId);

    void addGroup(Integer operType, Long doctorId, String groupName);

    List<PatientVo> inGroup(Long doctorId, Long groupId);

    ResponseVO<Void> addUser(Long doctorId, Long groupId, Long ucUserId, Integer operType, String patientIds, Boolean systemGroupFlag);

    ResponseVO<Void> removeUser(Long doctorId, Long groupId, Long ucUserId, Integer operType, String patientIds, Boolean systemGroupFlag);

    List<Long> inGroupPatientIdList(Long doctorId, Long groupId, Boolean systemGroupFlag);

    void removeGroup(Integer operType, Long doctorId, String ids);

    ResponseVO<Void> doctorModifyPatientGroup(Long doctorId, Long patientId, Long ucUserId, Integer operType, String groupIds, Long activityGroupId);

    void updateGroup(Integer operType, Long doctorId, Long groupId, String groupName);

    List<DoctorListVO> getAllDoctorAndGroup(List<Long> doctorIdList);

    List<Long> inSelectGroupUcPatientIdList(QueryGroupPatientListRequest request);

    DoctorListVO getAllGroupByDoctorId(Long doctorId);

}
