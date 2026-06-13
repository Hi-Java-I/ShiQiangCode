package com.naiterui.ehp.bs.emr.repository.mongo;

import com.naiterui.common.repository.core.BaseMongoRepository;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * @author wangzehao
 * @date 2018/10/16 2:01 PM
 * @since 1.0.0
 */
@Repository
public interface PatientDiseaseRepository extends BaseMongoRepository<PatientDisease, String> {

    /**
     * 根据医生和患者id获取最新的病情描述
     * @param doctorId
     * @param patientId
     * @return
     */
    PatientDisease findByDoctorIdAndPatientId(@Param("doctorId") Long doctorId, @Param("patientId") Long patientId);

    /**
     * 根据医生和患者id获取最新的病情描述列表
     * @param doctorId
     * @param patientId
     * @return
     */
    List<PatientDisease> findAllByDoctorIdAndPatientId(@Param("doctorId") Long doctorId, @Param("patientId") Long patientId);

    List<PatientDisease> findAllByDoctorIdAndPatientIdIn(@Param("doctorId") Long doctorId, @Param("patientIds") Set<Long> patientIds);

    /**
     * 根据医生和患者用户中心id获取最新的病情描述列表
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    List<PatientDisease> findAllByUcDoctorIdAndUcPatientId(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    List<PatientDisease> findAllByUcPatientIdIn(@Param("ucPatientId") List<Long> ucPatientIds);


    /**
     * 【用户中心  根据医生和患者Id获取病情描述列表】
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    List<PatientDisease> findAllByUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);


    /**
     * 【2.2.0 患者端获取患者线下病历列表】
     * @param ucPatientId
     * @param pageRequest
     * @return
     */
    Page<PatientDisease> findAllByUcPatientId(@Param("ucPatientId") Long ucPatientId, Pageable pageRequest);


    Page<PatientDisease> findAllByUcDoctorIdAndUcPatientId(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, Pageable pageRequest);

    Page<PatientDisease> findAllByUcPatientIdAndPatientPermissionIn(@Param("ucPatientId") Long ucPatientId, @Param("permission")List<Integer> permission,Pageable pageRequest);

    List<PatientDisease> findAllByIdIn(@Param("id") List<String> idList);

    Page<PatientDisease> findAllByUcPatientIdAndDoctorAssistantPermissionIn(@Param("ucPatientId") Long ucPatientId, @Param("permission")List<Integer> permission,Pageable pageRequest);

    Page<PatientDisease> findAllByUcDoctorIdAndUcPatientIdAndAssistPermissionIn(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("permission")List<Integer> permission,Pageable pageRequest);

    List<PatientDisease> findAllPatientDiseaseByDoctorIdAndPatientId(@Param("doctorId") Long doctorId, @Param("patientId") Long patientId);

    List<PatientDisease> findAllByPreOfflineCaseId(@Param("preOfflineCaseId") String preOfflineCaseId);

    @Query("{ 'preOfflineCaseId' : { $exists: true }, 'preOfflineCaseId' : { $ne: null } }")
    List<PatientDisease> findAllByPreOfflineCaseIdIsNotNull();

    List<PatientDisease> findAllByCreateAtGreaterThanAndUcDoctorIdAndUcPatientId(@Param("createAt") Date createAt, @Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);
    Page<PatientDisease> findAllByUcDoctorIdAndUcPatientIdAndDoctorHelperPermissionIn(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("permission") List<Integer> permission, PageRequest pageRequest);

    Optional<PatientDisease> findFirstByUploaderTypeAndUploaderIdAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(@Param("uploaderType") Integer uploaderType, @Param("uploaderId") Long uploaderId, @Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    Optional<PatientDisease> findFirstByUploaderTypeAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(@Param("uploaderType") Integer uploaderType, @Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    List<PatientDisease> findAllByUcPatientIdAndPatientPermissionIn(@Param("ucPatientId") Long ucPatientId, @Param("permission")List<Integer> permission);

    List<PatientDisease> findAllByUcPatientIdAndDoctorAssistantPermissionIn(@Param("ucPatientId") Long ucPatientId, @Param("permission")List<Integer> permission);

    List<PatientDisease> findAllByUcDoctorIdAndUcPatientIdAndAssistPermissionIn(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("permission")List<Integer> permission);


}
