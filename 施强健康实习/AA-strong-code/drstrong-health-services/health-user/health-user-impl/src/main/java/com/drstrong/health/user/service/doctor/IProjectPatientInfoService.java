package com.drstrong.health.user.service.doctor;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.ProjectPatientInfoDTO;
import com.drstrong.health.user.dto.DoctorTeamPatientInfoDTO;
import com.drstrong.health.user.dto.request.DoctorTeamChatRecordRequest;
import com.drstrong.health.user.dto.request.activity.DoctorTeamPatientInfoListRequest;
import com.drstrong.health.user.entity.ProjectPatientInfoEntity;
import com.drstrong.health.user.vo.doctor.DoctorTeamPatientInfoVO;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/5/14 15:24
 */
public interface IProjectPatientInfoService extends IService<ProjectPatientInfoEntity> {

    Long initDoctorTeamPatientInfo(DoctorTeamPatientInfoDTO dto);

    void updateBindStatus(DoctorTeamPatientInfoDTO dto);

    void updateBatchBindStatus(DoctorTeamPatientInfoDTO dto);

    void bindDoctorId(DoctorTeamPatientInfoDTO dto);

    List<DoctorTeamPatientInfoVO> queryDoctorTeamPatientInfoByIds(List<Long> ids);


    List<DoctorTeamPatientInfoVO> queryDoctorTeamPatientInfo(DoctorTeamPatientInfoListRequest request);

    DoctorTeamPatientInfoVO getDoctorTeamPatientInfo(DoctorTeamChatRecordRequest request);

    ProjectPatientInfoEntity getLastInfo(Long ucPatientId, Long projectId);

    ProjectPatientInfoDTO getPatientPool(Long ucDoctorId, Long ucPatientId);

    List<ProjectPatientInfoDTO> patientPoolInfo(Long ucDoctorId, Long ucPatientId, Long projectId, Integer bindStatus);

    List<ProjectPatientInfoEntity> listBindingInfo(Long ucPatientId, Long projectId);

    List<ProjectPatientInfoEntity> getLastInfoByProjectList(Long ucPatientId, List<Long> projectIds);
}
