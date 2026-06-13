package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.vo.doctor.DoctorDiagnosisInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bo.TreatmentPlanSimpleInfoBO;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.RecomActivityInfoVO;
import com.naiterui.ehp.bs.recommend.dto.DoctorUseNumDTO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDrugCycleVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

public interface DrMedicationRecomMapper extends BaseMapper<MedicationRecom> {

    /**
     * 根据医患id，获取最近的一次审核通过的处方信息
     *
     * @param doctorId   医生id
     * @param patientId  患者id
     * @return {@link MedicationRecom}
     */
    MedicationRecom getLastPassedMedicationRecomByDoctorPatientId(@Param("doctorId") Long doctorId, @Param("patientId")Long patientId);

    List<MedicationRecom> getPassedMedicationRecomByDoctorIdAndPatientIds(@Param("doctorId") Long doctorId, @Param("patientIds") Set<Long> patientIds);


    IPage<MedicationRecom> selectByUcPatientIdAndOriginRecom(
            Page<MedicationRecom> medicationRecomPage,
            @Param("originRecom") Long originRecom,
            @Param("ucPatientIds") List<Long> ucPatientIds,
            @Param("statusList") List<Integer> statusList,
            @Param("refundStatusList") List<Integer> refundStatusList,
            @Param("ucDoctorId") Long ucDoctorId
    );

    /**
     * 获取线上处方临观活动信息
     *
     * @param recomIds
     * @return {@link List}<{@link RecomActivityInfoVO}>
     */
    List<RecomActivityInfoVO> getRecomActivityInfoByRecomIds(@Param("ids") List<Long> recomIds);

    List<RecomActivityInfoVO> queryRecomActivityInfoBySerialNumbers(@Param("serialNumbers") Set<String> serialNumbers);

    /**
     * 根据医生id获取建档的线上患者id
     *
     * @param doctorId 医生老id
     * @return
     */
    List<Long> getOnlinePatientIdArchiveListByDoctorId(@Param("doctorId") Long doctorId);

    MedicationRecom getLastPassedMedicationRecomByUcDoctorPatientId(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    MedicationRecom getLastPassedMedicationRecomByUcDoctorPatientIdBusinessTime(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("businessTime") Date businessTime);

    Integer getPresUseNumById(@Param("prescriptionId") Long prescriptionId);

    Integer getPresRecomDoctorUseNumById(@Param("prescriptionId") Long prescriptionId);

    Integer getDoctorUseNumProtocolByPrescriptionSn(@Param("prescriptionSn") String prescriptionSn);

    List<DoctorUseNumDTO> getPresUseNumByIds(@Param("prescriptionIds") List<Long> prescriptionIds);

    List<MedicationRecom> doctorLastPrescriptionTime(@Param("doctorIds") List<Long> ucDoctorIds);

    List<UnifiedPrescriptionInstanceInfoVO> getPatientRecentlyPrescriptionInstance(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("num") Integer num);

    List<UnifiedPrescriptionInstanceInfoVO> getPatientRecentlyPrescriptionInstanceAndPatientProfileId(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("num") Integer num, @Param("patientProfileId") Long patientProfileId);

    List<MedicationRecom> getByDateListAndUcPatientId(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId, @Param("dateList") List<String> dateList);

    List<MedicationRecom> selectConsultSetCancelCure(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    List<MedicationRecomDrugCycleVO> getMedicationDrugCycleBySerialNumbers(@Param("serialNumbers") List<String> serialNumbers);

    List<DoctorDiagnosisInfoVO> getHistoryDiagnosisRecord(@Param("doctorId") Long doctorId, @Param("medicationType") Integer medicationType, @Param("queryTime") String queryTime);

    MedicationRecom getLastRecomIdByUcPatientId(@Param("ucPatientId") Long ucPatientId);

    List<TreatmentPlanSimpleInfoBO> getTreatmentPlanSimpleInfoBO(List<String> serialNumbers);

    List<PrescriptionSkuVO> getMedicineInfoByParentSn(String parentSns);

    List<MedicationRecom> listBySerialNumberNotBuyNotExpiredAndNotInvalid(@Param("serialNumbers") List<String> otherProductsSns);
    List<MedicationRecom> queryDoctorPrescriptionRecord(@Param("ucDoctorId") Long ucDoctorId, @Param("searchKey") String searchKey, @Param("startTime") LocalDateTime startTime,
                                                        @Param("endTime") LocalDateTime endTime, @Param("patientProfileIds") List<Long> patientProfileIds);

}