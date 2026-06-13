package com.naiterui.ehp.bs.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.pool.PatientPoolParam;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface PatientMapper extends BaseMapper<Patient> {

    Patient getPatientByOpenId(String openId);

    Patient getPatientByUnionId(String unionId);

    Patient getByPhone(@EncryptField String phoneNum);

    List<Patient> getByPhones(@EncryptField @Param("patientPhoneNums") List<String> patientPhoneNums);

    Patient getByPhoneAndAgencyId(@EncryptField @Param("phoneNum") String phoneNum, @Param("agencyId") Integer agencyId);

    Patient getPatientByUcUserId(Long ucUserId);

    List<Patient> queryPatientByIds(@Param("ucUserIds") Set<Long> ucUserIds);

    Patient getPatientByUcUserIdAndAgencyId(@Param("ucUserId") Long ucUserId,@Param("agencyId") Integer agencyId);

    Integer getLoginCount(Long ucPatientId);

    Integer getCountByUcUserId(Long ucPatientId);

    IPage<PatientPoolVO> getPatientPoolList(Page<?> page, @Param("patientPoolParam") PatientPoolParam patientPoolParam);

    IPage<PatientPoolVO> getPatientPoolListByDoctorIds(Page<?> page, @Param("patientPoolParam") PatientPoolParam patientPoolParam);

    void updatePatientNamePY(@Param("id") Long id, @Param("fullNamePinyin") String fullNamePinyin, @Param("firstNamePinyin") String firstNamePinyin);

    void updateBaseInfoById(@Param("patient") Patient patient);
}
