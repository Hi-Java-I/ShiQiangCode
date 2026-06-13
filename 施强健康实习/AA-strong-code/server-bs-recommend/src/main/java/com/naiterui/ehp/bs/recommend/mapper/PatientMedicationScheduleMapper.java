package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 患者用药计划表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2023-06-20
 */
public interface PatientMedicationScheduleMapper extends BaseMapper<PatientMedicationSchedule> {


    /**
     * 复诊提醒工单：复诊提醒时间（用药周期大于7天，用药结束提前三天上午8点推送；用药周期小于或等于7天的数据
     * @return
     */
    List<PatientMedicationSchedule> getFollowUpRemindSchedule();


    List<PatientMedicationSchedule> listByRecomCreatTime(@Param("patientId") Date recomCreatedAt);

    List<PatientMedicationSchedule> getFutureNotJudgeSchedule(@Param("lastDay") Integer lastDay);

}
