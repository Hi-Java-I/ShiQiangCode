package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.order.model.request.task.TaskTypeQueryRequest;
import cn.strong.letao.work.task.entity.TaskTypeConfig;
import cn.strong.letao.work.task.dto.TaskTypeConfigParentRelation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-24
 */
public interface TaskTypeConfigDao extends IService<TaskTypeConfig> {

    List<TaskTypeConfig> getTypeList(TaskTypeQueryRequest queryRequest);

    List<TaskTypeConfigParentRelation> getRootTypeConfig(Set<Long> typeIds);

    TaskTypeConfig create(TaskTypeConfig taskTypeConfig);
}
