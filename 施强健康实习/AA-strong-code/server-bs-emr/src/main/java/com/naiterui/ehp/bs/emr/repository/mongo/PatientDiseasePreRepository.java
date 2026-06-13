package com.naiterui.ehp.bs.emr.repository.mongo;

import com.naiterui.common.repository.core.BaseMongoRepository;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDiseasePre;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author liping
 * @date 2023/07/23
 * @since 1.0.0
 */
@Repository
public interface PatientDiseasePreRepository extends BaseMongoRepository<PatientDiseasePre, String> {

//    PatientDiseasePre findByUcDoctorIdAndUcPatientId(@Param("ucDoctorId") Long ucDoctorId,
//                                                     @Param("ucPatientId") Long ucPatientId);

    @Query("{$and: [{'ucDoctorId' : ?#{#ucDoctorId} }, {'ucPatientId' : ?#{#ucPatientId} }, {$or: [{'dealFlag': null}, {'dealFlag': ?#{#dealFlag}}]}]}")
    List<PatientDiseasePre> findByUcDoctorIdAndUcPatientIdAndDealFlag(@Param("ucDoctorId") Long ucDoctorId,
                                                                      @Param("ucPatientId") Long ucPatientId,
                                                                      @Param("dealFlag") Integer dealFlag);

//    void updateDealFlagById(@Param("id") String id,
//                            @Param("dealFlag") Integer dealFlag);

    @Query("{$and: [{'id' : ?#{#id} }, {$or: [{'dealFlag': null}, {'dealFlag': ?#{#dealFlag}}]}]}")
    PatientDiseasePre findByIdAndDealFlag(@Param("id") String id,
                                          @Param("dealFlag") Integer dealFlag);

    List<PatientDiseasePre> findByCreateAtIsNull();

}
