package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.dto.DaShiftStatusRestTimeDTO;
import com.drstrong.health.assistant.entity.DaShiftStatusLog;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.model.dto.DoctorAssistantSumWorkTimeDTO;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 医生助手坐班状态日志表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
public interface IDaShiftStatusLogService extends IService<DaShiftStatusLog> {
    void asyncSave(DaShiftStatusLog daShiftStatusLog);

    @Transactional(rollbackFor = Exception.class)
    DaShiftStatusLog saveDaShiftStatusLogs(DaShiftStatusLog daShiftStatusLog);

    DaShiftStatusLog getLatestLog(Long ucUserId);

    List<DoctorAssistantSumWorkTimeDTO> getDoctorAssistantSumWorkTimeDTO(LocalDateTime beginTime,LocalDateTime endTime);

    DaShiftStatusRestTimeDTO pushDaShiftStatusRestTime(Long ucUserId);

    void asyncPushDaShiftStatusRestTime(Long ucUserId);

    Integer getScheduledRestCount(Long ucUserId);
}
