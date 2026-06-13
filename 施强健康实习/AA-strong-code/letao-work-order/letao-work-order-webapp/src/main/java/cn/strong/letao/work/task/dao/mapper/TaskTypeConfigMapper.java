package cn.strong.letao.work.task.dao.mapper;

import cn.strong.letao.work.task.entity.TaskTypeConfig;
import cn.strong.letao.work.task.dto.TaskTypeConfigParentRelation;
import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-24
 */
public interface TaskTypeConfigMapper extends CustomBaseMapper<TaskTypeConfig> {

    List<TaskTypeConfigParentRelation> getRootTypeConfigs(@Param("typeIds") Set<Long> typeIds);
}
