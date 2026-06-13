package cn.strong.letao.work.task.service;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;

public interface IStateCheckConfigService {
    Boolean isAllow(TaskEventEnum taskEventEnum,Integer state, Long systemId, Integer type);
}
