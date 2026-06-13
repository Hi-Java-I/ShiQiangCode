package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.activity.ActivityGroupPatientDetail;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityGroupCountDTO;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityPatientGroupDTO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 临观分组详情表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2023-03-28
 */
public interface ActivityGroupPatientDetailMapper extends BaseMapper<ActivityGroupPatientDetail> {

    List<ActivityGroupCountDTO> getPatientCountInGroupByDoctorIdAndPatientIdList(@Param("doctorId") Long doctorId, @Param("nowDate") Date nowDate, @Param("patientIdList") List<Long> patientIdList);

    List<ActivityPatientGroupDTO> getPatientGroupListByDoctorId(@Param("doctorId") Long doctorId, @Param("nowDate") Date date);

    List<ActivityPatientGroupDTO> getPatientHistoryGroupListByDoctorId(@Param("doctorId") Long doctorId, @Param("activityTemplateId") Long activityTemplateId);

    List<ActivityPatientGroupDTO> getPatientGroupInfoByDoctorIdAndPatientIdList(@Param("doctorId") Long doctorId, @Param("nowDate") Date nowDate, @Param("patientIdList") List<Long> patientIdList);

}
