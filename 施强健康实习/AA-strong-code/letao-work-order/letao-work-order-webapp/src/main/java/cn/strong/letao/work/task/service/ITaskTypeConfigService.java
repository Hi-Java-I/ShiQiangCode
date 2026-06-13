package cn.strong.letao.work.task.service;

import cn.strong.letao.work.order.model.request.task.TaskTypeConfigRequest;
import cn.strong.letao.work.order.model.request.task.TaskTypeQueryRequest;
import cn.strong.letao.work.order.model.response.task.TaskTypeConfigResp;
import cn.strong.letao.work.task.entity.TaskTypeConfig;
import cn.strong.letao.work.task.dto.TaskTypeConfigParentRelation;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 任务类型配置服务
 * @author szz
 * @date 2023/5/23 16:32
 */
public interface ITaskTypeConfigService {

    /**
     * 根据类型分类来源配置路由
     * @param tagType
     * @return
     */
    List<TaskTypeConfigResp> getTypeTreeByTagType(Integer tagType, Long orgRootId,String appId);

    List<TaskTypeConfigResp> getTypeTreeByTagType(Integer tagType, Long orgRootId, Collection<String> appIds);
    /**
     * 不区分机构，根据类型获取配置信息
     */
    List<TaskTypeConfig> getTypeConfigByTagType(Integer tagType);

    List<TaskTypeConfigParentRelation> getTypeConfigRoots(Set<Long> typeIds);

    List<TaskTypeConfig> getSubConfigs(List<Long> taskTypes);

    List<TaskTypeConfigResp> getTypeConfigList(TaskTypeQueryRequest request);

    TaskTypeConfig getTaskConfigById(Long taskTypeId);

    TaskTypeConfigResp create(TaskTypeConfigRequest request);

    Boolean init(Long orgRootId);

    boolean appInit(Long orgRootId, String appId);

    List<Long> getIdsByIdsAndTagType(Set<Long> ids, Integer tagType);
}
