package cn.strong.letao.work.task.service.impl;

import cn.strong.letao.work.task.dao.TaskServiceConfigDao;
import cn.strong.letao.work.task.pojo.TaskServiceConfigPO;
import cn.strong.letao.work.task.service.ITaskServiceConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

@Service
public class TaskServiceConfigServiceImpl implements ITaskServiceConfigService {
    private static Logger logger = LoggerFactory.getLogger(TaskServiceConfigServiceImpl.class);
    @Resource
    private TaskServiceConfigDao serviceConfigDao;

    @Override
    public TaskServiceConfigPO getOrSaveThisTaskServiceConfig(TaskServiceConfigPO serviceConfigEntity) {
        TaskServiceConfigPO serviceConfig = serviceConfigDao.getServiceConfig(serviceConfigEntity.getOrgRootId(),serviceConfigEntity.getSystemId());
        if(Objects.isNull(serviceConfig)) {
            boolean save = serviceConfigDao.save(TaskServiceConfigPO.entityToDto(serviceConfigEntity));
            if(!save) {
                logger.info("入驻信息植入：systemId：" + serviceConfigEntity.getId() + "_orgRootId：" + serviceConfigEntity.getOrgRootId());
                return serviceConfigEntity;
            }
        }
        return serviceConfig;
    }
}
