package com.naiterui.ehp.bs.patient.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.QueryDoctorRequest;
import com.drstrong.health.common.vo.DoctorDetailVO;
import com.naiterui.ehp.bs.patient.domain.PatientDoctorBaseInfoVo;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.patient.vo.patient.PatientAssistantVO;
import com.naiterui.ehp.bs.patient.vo.requestparam.QueryDoctorParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/9/21
 * @Description:
 */
@Mapper
public interface PatientDoctorMapper {
    /**
     * 获取医生和医生名字
     *
     * @param patientId
     * @param doctorId
     * @param relationFlag
     * @return
     */
    PatientAssistantVO getPatientAssistantRelation(@Param("doctorId") Long doctorId, @Param("patientId") Long patientId, @Param("relationFlag") Integer relationFlag);

    List<Integer> getServiceOnHospital(@Param("hospitalIdList") List<Integer> hospitalIds);

    List<Long> getBoundPatientByDoctorIds(@Param("doctorIds") List<Long> doctorIds);

    List<Long> getBoundUcPatientByUcDoctorId(@Param("ucDoctorId") Long ucDoctorId);

    List<Long> getBoundDoctorByUcPatientIds(@Param("ucPatientIds") List<Long> ucPatientIds);

    IPage<DoctorVO> getMyDoctorByUcPatientId(Page<?> page, @Param("ucPatientId") Long ucPatientId, @Param("ucDoctorIds") List<Long> ucDoctorIds);


    Page<DoctorVO> getRecommendDoctor(@Param("param") QueryDoctorParam queryDoctorParam, Page<DoctorVO> page);

    Integer getPatientBindDoctorCount(@Param("ucPatientId") Long ucPatientId);

    List<DoctorDetailVO> getMenopauseDoctorList(@Param("param") QueryDoctorRequest queryDoctorParam);

    PatientDoctorBaseInfoVo queryBaseInfoById(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);
}