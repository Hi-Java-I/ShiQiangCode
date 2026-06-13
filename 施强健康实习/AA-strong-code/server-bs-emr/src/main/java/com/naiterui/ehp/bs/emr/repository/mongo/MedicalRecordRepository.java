package com.naiterui.ehp.bs.emr.repository.mongo;

import com.naiterui.common.repository.core.BaseMongoRepository;
import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author wangzehao
 * @date 2018/10/16 2:01 PM
 * @since 1.0.0
 */
@Repository
public interface MedicalRecordRepository extends BaseMongoRepository<MedicalRecord, String> {

    /**
     * 通过医生ID，推荐信息查询病历信息
     *
     * @param doctorId    医生ID
     * @param recommendId 推荐ID
     *
     * @return
     */
    @Query("{$and:[{'doctorId' : ?#{#doctorId} }," +
            "{$or:[{ 'recordRecom.recommendId' : ?#{#recommendId} },{ 'recordDoctor.recom.recommendId' : ?#{#recommendId} }]}]}")
    MedicalRecord findByDoctorIdAndRecommendId(@Param("doctorId") Long doctorId, @Param("recommendId") Long recommendId);

    /**
     * 根据推荐id查询医生填写病历
     *
     * @param recommendId
     *
     * @return
     */
    @Query("{'recordDoctor.recom.recommendId' : ?#{#recommendId} }")
    MedicalRecord getMRByRecomId(@Param("recommendId") Long recommendId);

    /**
     * 根据患者填写量表编号查询病历
     *
     * @return
     */
    @Query("{'recordScale.extBizId' : ?#{#extBizId} }")
    MedicalRecord getMRByPatientScaleId(@Param("extBizId") String extBizId);

    @Query(value = "{ $and: [{" +
            "'doctorId' : ?#{#doctorId} , " +
            "'patientId' : ?#{#patientId} , " +
            "'caseType' : { $in : ?#{#caseType}} ," +
            "'createAt' : { $gte : ?#{#startTime}, $lte : ?#{#endTime}} " +
            "}] }", exists = true)
    Boolean existsMedicalRecord(@Param("doctorId") Long doctorId,
                                @Param("patientId") Long patientId,
                                @Param("caseType") List<Integer> caseType,
                                @Param("startTime") Date startTime,
                                @Param("endTime") Date endTime);

    @Query(value = "{'doctorId' : ?#{#doctorId} , 'patientId' : ?#{#patientId} , 'caseType' : { $in : ?#{#caseType}} }", exists = true)
    boolean existMedicalRecordByPatient(@Param("doctorId") Long doctorId,
                                        @Param("patientId") Long patientId,
                                        @Param("caseType") List<Integer> caseType);


    @Query(value = "{'doctorId' : ?#{#doctorId} , 'ucPatientId' : ?#{#ucPatientId} , 'caseType' : { $in : ?#{#caseType}} }", exists = true)
    boolean existMedicalRecordByUcPatient(@Param("doctorId") Long doctorId,
                                        @Param("ucPatientId") Long ucPatientId,
                                        @Param("caseType") List<Integer> caseType);

    @Query(value = "{'doctorId' : ?#{#doctorId} , 'patientId' : ?#{#patientId} , 'caseType' : { $in : ?#{#caseType}} , 'chineseMedicine' : ?#{#chineseMedicine} }", exists = true)
    boolean existChineseMedicalRecordByPatient(@Param("doctorId") Long doctorId,
                                        @Param("patientId") Long patientId,
                                        @Param("caseType") List<Integer> caseType,
                                               @Param("chineseMedicine") Integer chineseMedicine);

    @Query(value = "{'doctorId' : ?#{#doctorId} , 'ucPatientId' : ?#{#ucPatientId} , 'caseType' : { $in : ?#{#caseType}} , 'chineseMedicine' : ?#{#chineseMedicine} }", exists = true)
    boolean existChineseMedicalRecordByUcPatient(@Param("doctorId") Long doctorId,
                                               @Param("ucPatientId") Long ucPatientId,
                                               @Param("caseType") List<Integer> caseType,
                                               @Param("chineseMedicine") Integer chineseMedicine);


    @Query("{ 'recordScale.extBizId' : ?#{#extBizId} }")
    Optional<MedicalRecord> findByExtBizId(@Param("extBizId") String extBizId);

    /**
     * 根据患者线上诊室病历id获取医生病历
     *
     * @param recordId
     *
     * @return
     */
    @Query("{ 'recordConsult.recordId' : ?#{#recordId} }")
    MedicalRecord findByPtRecordId(@Param("recordId") String recordId);


    @Query("{ 'patientId' : ?#{#patientId} ,'doctorId' : ?#{#doctorId}  , 'caseType' : " + MedicalRecord.CASETYPE_DOCTORRECORD + "}")
    Page<MedicalRecord> getCasePageByPatientAndDoctorId(@Param("patientId") Long patientId, @Param("doctorId") Long doctorId, Pageable pageable);

    @Query("{ 'ucPatientId' : ?#{#patientId} ,'caseType' : " + MedicalRecord.CASETYPE_DOCTORRECORD + "}")
    Page<MedicalRecord> getCasePageByPatient(@Param("patientId") Long patientId,  Pageable pageable);

    @Query(value = "{'ucPatientId' : ?#{#ucPatientId} ,'doctorId' : ?#{#doctorId}, 'caseType' : ?#{#caseType} , 'chineseMedicine' : { $in : ?#{#chineseMedicine}} }", exists = true)
    boolean patientIfExistRecord(@Param("ucPatientId") Long ucPatientId, @Param("doctorId") Long doctorId, @Param("caseType")Integer caseType, @Param("chineseMedicine")List<Integer> chineseMedicine);

    /**
     * 通过处方ID查询
     * @param recomId
     * @return
     */
    @Query("{'recordRecom.recommendId' : ?#{#recomId} }")
    MedicalRecord getByRecomId(@Param("recomId") Long recomId);

    @Query(value = "{'ucPatientId' : ?#{#ucPatientId} , 'caseType' : { $in : ?#{#caseType} } , 'patientProfileId' : ?#{#patientProfileId} }", exists = true)
    Page<MedicalRecord> findByUcPatientIdAndCaseTypeInAndPatientProfileId(@Param("ucPatientId") Long ucPatientId, @Param("caseType") List<Integer> caseType,Pageable pageable,@Param("patientProfileId") Long patientProfileId);

    @Query(value = "{'ucPatientId' : ?#{#ucPatientId} , 'caseType' : { $in : ?#{#caseType} } }", exists = true)
    Page<MedicalRecord> findByUcPatientIdAndCaseTypeIn(@Param("ucPatientId") Long ucPatientId, @Param("caseType") List<Integer> caseType,Pageable pageable);



    @Query(value = "{'id' : { $in : ?#{#id}} }", exists = true)
    List<MedicalRecord> findByIdList(@Param("id") List<String> idList);

    @Query(value = "{'ucPatientId' : ?#{#ucPatientId} , 'caseType' : { $in : ?#{#caseType}}, 'patientDelete' : null}", exists = true)
    Page<MedicalRecord> findPatientNotDeletedByUcPatientIdAndCaseTypeIn(@Param("ucPatientId") Long ucPatientId, @Param("caseType") List<Integer> caseType,Pageable pageable);

    @Query(value = "{'ucPatientId' : ?#{#ucPatientId} , 'caseType' : { $in : ?#{#caseType}}, 'patientDelete' : null , 'patientProfileId' : ?#{#patientProfileId}}", exists = true)
    Page<MedicalRecord> findPatientNotDeletedByUcPatientIdAndCaseTypeInAndPatientProfileId(@Param("ucPatientId") Long ucPatientId, @Param("caseType") List<Integer> caseType,Pageable pageable,@Param("patientProfileId") Long patientProfileId);



    @Query(value = "{'ucDoctorId' : ?#{#ucDoctorId} ,'ucPatientId' : ?#{#ucPatientId} , 'caseType' : { $in : ?#{#caseType}}}", exists = true)
    Page<MedicalRecord> findByUcDoctorIdAndUcPatientIdAndCaseTypeIn(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("caseType") List<Integer> caseType, Pageable pageable);

    @Query(value = "{'ucDoctorId' : ?#{#ucDoctorId} ,'ucPatientId' : ?#{#ucPatientId} , 'caseType' : { $in : ?#{#caseType}} , 'patientProfileId' : ?#{#patientProfileId}}", exists = true)
    Page<MedicalRecord> findByUcDoctorIdAndUcPatientIdAndCaseTypeInAndPatientProfileId(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("caseType") List<Integer> caseType, Pageable pageable,@Param("patientProfileId") Long patientProfileId);



    /**
     * 根据诊断类型，诊断名称和患者id筛选符合条件的记录
     * @param patientIds
     * @param diagnosisName
     * @param chineseMedicine
     * @return
     */
    @Query("{'patientId' : { $in : ?#{#patientIds}} , " +
            "'chineseMedicine' : ?#{#chineseMedicine} , " +
            "'recordDoctor.diagnosisList' : ?#{#diagnosisName} , " +
            "'caseType' : " + MedicalRecord.CASETYPE_DOCTORRECORD + "}")
    List<MedicalRecord> getPatientRecordList(@Param("patientIds") List<Long> patientIds,
                                             @Param("diagnosisName") String diagnosisName,
                                             @Param("chineseMedicine")Integer chineseMedicine);

    /**
     * 根据患者id查询所有线上病历
     * @param patientId
     * @param doctorId
     * @return
     */
    @Query("{'patientId' : ?#{#patientId}, 'doctorId' : ?#{#doctorId}, 'caseType' : " + MedicalRecord.CASETYPE_DOCTORRECORD + "}")
    List<MedicalRecord> getMedicalRecordListByPaitentIdAndDoctorId(@Param("patientId") Long patientId,
                                                                   @Param("doctorId") Long doctorId);

    @Query("{'patientProfileId' : ?#{#patientProfileId}, 'patientId' : ?#{#patientId}, 'doctorId' : ?#{#doctorId}, 'caseType' : " + MedicalRecord.CASETYPE_DOCTORRECORD + "}")
    List<MedicalRecord> getMedicalRecordListByPaitentIdAndDoctorId(@Param("patientId") Long patientId,
                                                                   @Param("doctorId") Long doctorId,@Param("patientProfileId") Long patientProfileId);



    List<MedicalRecord> findAllByDoctorIdAndCaseTypeIn(@Param("doctorId")Long doctorId,@Param("caseType") List<Integer> caseType);


    List<MedicalRecord> findAllByUcDoctorIdAndUcPatientIdAndCaseTypeIn(@Param("ucDoctorId")Long ucDoctorId, @Param("ucPatientId")Long ucPatientId, @Param("caseType") List<Integer> caseType);

    List<MedicalRecord> findAllByDoctorIdAndPatientIdInAndCaseTypeIn(@Param("doctorId")Long doctorId, @Param("patientId")List<Long> patientIds, @Param("caseType") List<Integer> caseType);

    List<MedicalRecord> findAllByDoctorIdAndPatientIdAndCaseTypeIn(@Param("doctorId")Long doctorId, @Param("patientId")Long patientIds, @Param("caseType") List<Integer> caseType);

    @Query("{ 'createAt' : { $gt: ?0 }, 'ucDoctorId': ?1, 'ucPatientId': ?2, 'caseType': { $in: ?3 } }")
    List<MedicalRecord> findAllByCreateAtGreaterThanUcDoctorIdAndUcPatientIdAndCaseTypeIn(@Param("createAt") Date createAt, @Param("ucDoctorId")Long ucDoctorId, @Param("ucPatientId")Long ucPatientId, @Param("caseType") List<Integer> caseType);

}
