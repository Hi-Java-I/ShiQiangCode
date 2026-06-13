package cn.strong.letao.work.task.dao.impl;

import cn.strong.leke.common.utils.CollectionUtils;
import cn.strong.letao.work.task.pojo.TaskServiceConfigPO;
import cn.strong.letao.work.task.entity.TaskServiceConfig;
import cn.strong.letao.work.task.dao.mapper.TaskServiceConfigMapper;
import cn.strong.letao.work.task.dao.TaskServiceConfigDao;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TaskServiceConfigDaoImpl extends CustomServiceImpl<TaskServiceConfigMapper, TaskServiceConfig> implements TaskServiceConfigDao {
    @Resource
    private TaskServiceConfigMapper taskServiceConfigMapper;

    /**
     * 获取机构对应服务相关配置信息
     * @param orgRootId
     * @param serviceId
     * @return
     */
    @Override
    public TaskServiceConfigPO getServiceConfig(Long orgRootId,Long systemId) {
        QueryWrapper<TaskServiceConfig> qw = new QueryWrapper<>();
        qw.eq("org_root_id",orgRootId);
        qw.eq("system_id",systemId);
        List<TaskServiceConfig> taskServiceConfigs = taskServiceConfigMapper.selectList(qw);
        if(CollectionUtils.isEmpty(taskServiceConfigs)) {
            return null;
        }
        TaskServiceConfig taskServiceConfig = taskServiceConfigs.get(0);
        return TaskServiceConfigPO.dtoToEntity(taskServiceConfig);
    }
}
