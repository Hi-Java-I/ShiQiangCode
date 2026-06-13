package com.drstrong.health.cure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.response.cure.ConsultReservationConfirmedResponse;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 咨询预约信息 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-11-10
 */
public interface ConsultReservationInfoMapper extends BaseMapper<ConsultReservationInfo> {

    /**
     * 通过医生、时间查询医生进行中的电话咨询
     *
     * @param ucDoctorId
     * @param localDates
     * @return
     */
    List<ConsultReservationConfirmedResponse> queryConfirmedByUcDoctorIdAndTime(@Param("ucDoctorId") Long ucDoctorId, @Param("localDates") List<LocalDate> localDates);


    /**
     * 确认通话时间重复的问诊预约
     *
     * @param ucDoctorId
     * @param confirmTime
     * @param excludeConsultIds
     * @return
     */
    Integer getConfirmTimeRepeatCount(@Param("ucDoctorId") Long ucDoctorId, @Param("confirmTime") String confirmTime, @Param("excludeConsultIds") List<Long> excludeConsultIds);
}
