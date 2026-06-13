package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.followup.FollowUpMedicationScheduleVO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.followup.remote.domain.dto.FollowUpPlansDaDTO;
import com.drstrong.health.followupengine.remote.domain.dto.DoctorFollowupMedicationScheduleDTO;
import com.drstrong.health.order.model.dto.OrderDeliveryDTO;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

public interface IPatientMedicationScheduleService  extends IService<PatientMedicationSchedule> {
    /**
     * 通过开始时间获取线上有效用药周期
     * @param dateFrom
     * @param dateTo
     * @return
     */
    List<OrderDeliveryDTO> selectOrderDeliveryDTOList( Date dateFrom, Date dateTo);

    /**
     * 处理医生随访对患者用药计划的影响
     * @param doctorFollowupMedicationScheduleDTO
     * @return
     */
    Boolean handleDoctorFollowupMedicationSchedule(DoctorFollowupMedicationScheduleDTO doctorFollowupMedicationScheduleDTO);

    /**
     * 根据处方笺编号查询用药计划
     * @param serialNumber
     * @return
     */
    PatientMedicationSchedule getBySerialNumber(String serialNumber);

    /**
     * 根据处方笺编号批量查询用药计划
     * @param serialNumbers
     * @return
     */
    List<PatientMedicationSchedule> getBySerialNumbers(Set<String> serialNumbers);

    List<PatientMedicationSchedule> getByPrescriptionId(Collection<Long> recommendIds);

    /**
     * 查询处方开具时间为某天的所有用药计划
     * @param recomCreatedAt
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    List<PatientMedicationSchedule> listByRecomCreatTime(Date recomCreatedAt, Long ucDoctorId, Long ucPatientId);

    List<PatientMedicationSchedule> getFollowUpRemindSchedule();

    List<PatientMedicationSchedule> getFutureNotJudgeSchedule();

    PageResult<FollowUpMedicationScheduleVO> pagingPatientMedicationSchedule(FollowUpPlansDaDTO dto);

    FollowUpMedicationScheduleVO getPatientMedicationScheduleById(Long medicationScheduleId);

    FollowUpMedicationScheduleVO getPatientMedicationScheduleByRecomIdAndRecomType(Long recomId, Integer recomType);

    /**
     * 根据用药计划查询用药结束时间
     * @param medicationScheduleId
     * @return
     */
    Date queryMedicationEndTimeByMedicationScheduleId(Long medicationScheduleId);
}
