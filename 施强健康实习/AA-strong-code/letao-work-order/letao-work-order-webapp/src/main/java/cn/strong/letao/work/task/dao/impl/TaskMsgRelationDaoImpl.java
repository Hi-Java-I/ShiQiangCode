package cn.strong.letao.work.task.dao.impl;

import cn.strong.letao.work.task.dao.TaskMsgRelationDao;
import cn.strong.letao.work.task.dao.mapper.TaskMsgRelationMapper;
import cn.strong.letao.work.task.entity.TaskMsgRelation;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-04-10
 */
@Service
public class TaskMsgRelationDaoImpl extends CustomServiceImpl<TaskMsgRelationMapper, TaskMsgRelation> implements TaskMsgRelationDao {

    @Override
    public void deleteByIds(List<TaskMsgRelation> taskMsgRelations) {

    }
}
