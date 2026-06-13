package com.drstrong.health.assistant.dao;

import com.drstrong.health.assistant.dto.ShiftStatusChangeRowDTO;
import com.drstrong.health.assistant.entity.DaShiftStatusLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.model.dto.DoctorAssistantSumWorkTimeDTO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 医生助手坐班状态日志表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
public interface DaShiftStatusLogMapper extends BaseMapper<DaShiftStatusLog> {

    DaShiftStatusLog getLatestLog(@Param("ucUserId") Long ucUserId);

    List<DoctorAssistantSumWorkTimeDTO> getDoctorAssistantSumWorkTimeDTO(@Param("beginTime") LocalDateTime beginTime, @Param("endTime") LocalDateTime endTime);

    List<DaShiftStatusLog> getDoctorAssistantLatestLog(@Param("ucUserIdList") List<Long> ucUserIdList);

    Integer countTodayRest(@Param("ucUserId") Long ucUserId, @Param("start") Date start, @Param("end") Date end);

    DaShiftStatusLog getLatestRestStart(@Param("ucUserId") Long ucUserId);

    DaShiftStatusLog getFirstWorkAfterRest(@Param("ucUserId") Long ucUserId, @Param("restStartTime") Date restStartTime);

    List<ShiftStatusChangeRowDTO> selectShiftStatusChanges(@Param("start") Date start, @Param("end") Date end);
}

