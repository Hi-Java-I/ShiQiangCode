package cn.strong.letao.work.task.dao.impl;

import cn.strong.letao.work.order.model.request.task.TaskTypeQueryRequest;
import cn.strong.letao.work.task.dao.TaskTypeConfigDao;
import cn.strong.letao.work.task.dao.mapper.TaskTypeConfigMapper;
import cn.strong.letao.work.task.entity.TaskTypeConfig;
import cn.strong.letao.work.task.dto.TaskTypeConfigParentRelation;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-24
 */
@Service
public class TaskTypeConfigDaoImpl extends CustomServiceImpl<TaskTypeConfigMapper, TaskTypeConfig> implements TaskTypeConfigDao {
    @Resource
    private TaskTypeConfigMapper mapper;

    @Override
    public List<TaskTypeConfig> getTypeList(TaskTypeQueryRequest queryRequest) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(queryRequest.getOrgRootId()), TaskTypeConfig::getOrgRootId, queryRequest.getOrgRootId())
                .eq(Objects.nonNull(queryRequest.getTagType()), TaskTypeConfig::getTagType, queryRequest.getTagType())
                .eq(Objects.nonNull(queryRequest.getAppId()), TaskTypeConfig::getAppId, queryRequest.getAppId())
                .eq(Objects.nonNull(queryRequest.getBusinessCode()), TaskTypeConfig::getBusinessCode, queryRequest.getBusinessCode())
                .in(Objects.nonNull(queryRequest.getIds()), TaskTypeConfig::getId, queryRequest.getIds())
                .list();
    }

    @Override
    public List<TaskTypeConfigParentRelation> getRootTypeConfig(Set<Long> typeIds) {
        return mapper.getRootTypeConfigs(typeIds);
    }

    @Override
    public TaskTypeConfig create(TaskTypeConfig taskTypeConfig) {
        LambdaQueryWrapper<TaskTypeConfig> qw = new LambdaQueryWrapper<>();
        qw.eq(Objects.nonNull(taskTypeConfig.getOrgRootId()),TaskTypeConfig::getOrgRootId,taskTypeConfig.getOrgRootId())
                .eq(Objects.nonNull(taskTypeConfig.getAppId()),TaskTypeConfig::getAppId,taskTypeConfig.getAppId())
                .eq(Objects.nonNull(taskTypeConfig.getBusinessCode()),TaskTypeConfig::getBusinessCode,taskTypeConfig.getBusinessCode())
                .eq(Objects.nonNull(taskTypeConfig.getTagType()),TaskTypeConfig::getTagType,taskTypeConfig.getTagType());
        this.saveOrUpdate(taskTypeConfig,qw);
        if (Objects.isNull(taskTypeConfig.getId())) {
            taskTypeConfig = this.getOne(qw);
        }
        return taskTypeConfig;
    }
}
