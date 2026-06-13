package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.user.dto.UcBindDoctorInfoDTO;
import com.drstrong.health.user.entity.PatientPersonalDoctor;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Mapper;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 私人医生记录。患者扫医生二维码后申请该医生为自己的私人医生时，记录该数据。患者端获取私人医生列表、医生端获取患者列表、后 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
@Mapper
public interface PatientPersonalDoctorDao extends BaseMapper<PatientPersonalDoctor> {

    Page<UcBindDoctorInfoDTO> selectDoctorAndPatientRelationSource(Page<UcBindDoctorInfoDTO> entityPage, Long ucPatientId);

    Integer getPatientBindDoctorCount(@Param("ucPatientId") Long ucPatientId);

    List<PatientPersonalDoctor> selectPatientBindingUnConsult(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    List<PatientPersonalDoctor> selectPatientBindingByUcPatientIds(@Param("ucPatientIds") List<Long> ucPatientIds);
}

