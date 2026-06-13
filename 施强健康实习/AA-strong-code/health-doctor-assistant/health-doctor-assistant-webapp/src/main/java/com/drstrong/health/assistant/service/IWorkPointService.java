package com.drstrong.health.assistant.service;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.dto.DataAnalyseSumDTO;
import com.drstrong.health.assistant.entity.WorkPoint;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 工单积分表 服务类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
public interface IWorkPointService extends IService<WorkPoint> {
    List<DataAnalyseSumDTO> getDataAnalyseSumDTO(LocalDateTime timeFrom, LocalDateTime timeTo);

    /**
     * 更新积分的同时更新工单有效
     */
    @Transactional(rollbackFor = Exception.class)
    void updatePointsWithUpdateEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Boolean isEffective, Integer points);
}
