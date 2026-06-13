package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.user.controller.dataInitialization.PatientDTO;
import com.drstrong.health.user.dto.PatientBaseInfoDTO;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.entity.PatientEntity;
import com.drstrong.health.user.vo.patient.PatientVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:07:45
 */
@Mapper
public interface PatientDao extends BaseMapper<PatientEntity> {
    List<PatientEntity> selectByUcUserIds(List<Long> ucUserIdList);

    List<PatientEntity> selectByUcUserId(Long ucUserId);

    List<PatientEntity> selectByPatientIds(List<Long> patientIds);

    void resetUcUserData();

    void updateUcUserIdByUcUserMobile();

    void updateUcUserIdByUcUserUnionId();

    Long getInitUcUserIdPendingCount();

    List<PatientEntity> getWxUnionIdAndUcUserId();

    List<PatientDTO> getList();

    PatientEntity selectOneByUcUserId(Long ucUserId);

    PatientEntity selectOneByIdCard(String idCard);

    PatientEntity selectOneById(Long patientId);

    List<PatientBaseInfoDTO> getByDoctorIdAndName(@Param("doctorId")Long doctorId, @Param("name")String patientName);

    List<PatientBaseInfoDTO> getDoctorNameByKey(@Param("doctorId")Long doctorId, @Param("key")String key);

    /**
     * 通过患者姓名(nikeName)(uc_user_id)模糊查询
     * @param name 模糊查询姓名
     * @return ucUserID
     */
    List<Long> selectUcUserIdByLikeName(String name);

    List<PatientEntity> selectByUnionIds(List<String> unionIdList);

    List<PatientEntity> selectPatientUnBindingDoctorByDate(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    List<CureConsultPatientDateVO> selectConsultUnRecommend(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    PatientVO selectPatientById(Long id);

    List<PatientEntity> selectUcUserIdByLikeNameAndUcId(@Param("name") String name, @Param("ucIdList") List<Long> ucIdList);

    List<CureConsultPatientDateVO> selectConsultUnhealthPrescrip(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    List<PatientEntity> selectPatientByPhoneList(List<String> phoneList);
}
