package cn.strong.letao.work.task.service;

import cn.strong.letao.work.task.pojo.TaskServiceConfigPO;

public interface ITaskServiceConfigService {
    TaskServiceConfigPO getOrSaveThisTaskServiceConfig(TaskServiceConfigPO serviceConfigEntity);
}
