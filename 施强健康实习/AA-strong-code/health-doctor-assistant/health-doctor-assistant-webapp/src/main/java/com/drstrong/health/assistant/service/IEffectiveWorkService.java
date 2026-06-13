package com.drstrong.health.assistant.service;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.dto.DataAnalyseSumDTO;
import com.drstrong.health.assistant.entity.DataAnalyse;
import com.drstrong.health.assistant.entity.EffectiveWork;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.mq.WorkCompleteMsg;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 有效工单表 服务类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
public interface IEffectiveWorkService extends IService<EffectiveWork> {

    List<EffectiveWork> getByGroupIdAndTime(String groupId, Date start, Date end);


    List<DataAnalyseSumDTO> getDataAnalyseSumDTO(LocalDateTime timeFrom,LocalDateTime timeTo);


    void updateEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info,Boolean isEffective);

    void doIsValid(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info);

    void doNotValid(WorkCompleteMsg workCompleteMsg);
}
