package com.naiterui.ehp.bs.recommend.repository.mongo;



import com.naiterui.common.repository.core.BaseMongoRepository;
import com.naiterui.ehp.bs.recommend.bean.mongo.AssistDrugRemind;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * @author gaoliangliang
 * @date 2019-06-20 21:31
 * @since 1.0.0
 */
public interface IAssistDrugRemindRepository extends BaseMongoRepository<AssistDrugRemind, String> {

    AssistDrugRemind findByRecomId(Long recomId);


    List<AssistDrugRemind> findByPatientIdAndShowFlag(Long patientId, Boolean showFlag, Sort sort);

    Page<AssistDrugRemind> findByPatientIdAndShowFlag(Long patientId, Boolean showFlag, PageRequest pageRequest);

    Page<AssistDrugRemind> findByPatientProfileIdInAndPatientIdAndShowFlag(List<Long> patientProfileIds ,Long patientId, Boolean showFlag, PageRequest pageRequest);

    Page<AssistDrugRemind> findByUcPatientIdAndShowFlag(Long ucPatientId, Boolean showFlag, PageRequest pageRequest);

    Page<AssistDrugRemind> findByPatientProfileIdInAndUcPatientIdAndShowFlag(List<Long> patientProfileIds ,Long ucPatientId, Boolean showFlag, PageRequest pageRequest);


    AssistDrugRemind findFirstByOrderItemId(Long orderItemId);

    AssistDrugRemind findFirstByUcPatientIdAndUcDoctorIdAndRecomId(Long ucPatientId, Long ucDoctorId, Long recomId, Sort sort);

    List<AssistDrugRemind> findAllByDoctorIdAndPatientId( Long doctorId, Long patientId);

    List<AssistDrugRemind> findAllByDoctorId(Long doctorId);
}
