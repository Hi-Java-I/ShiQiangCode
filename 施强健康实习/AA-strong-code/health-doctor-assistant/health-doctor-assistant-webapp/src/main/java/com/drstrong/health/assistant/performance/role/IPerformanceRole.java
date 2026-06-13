package com.drstrong.health.assistant.performance.role;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.common.mq.WorkCompleteMsg;


public interface IPerformanceRole {

     boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info);

     boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Object... dataList);

     void saveLog(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Object... dataList);

}
