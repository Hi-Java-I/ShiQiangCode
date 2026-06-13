package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.task.entity.TaskMsgRelation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-04-10
 */
public interface TaskMsgRelationDao extends IService<TaskMsgRelation> {

    void deleteByIds(List<TaskMsgRelation> taskMsgRelations);
}
