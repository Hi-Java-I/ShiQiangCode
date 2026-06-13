package cn.strong.letao.work.task.dao.impl;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.task.TaskRelationTypeEnum;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.request.task.PersonScheduleGroupRequest;
import cn.strong.letao.work.order.model.request.task.ExtraInfoDTO;
import cn.strong.letao.work.order.model.response.task.PersonScheduleGroupResponse;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.dao.PersonScheduleGroupDao;
import cn.strong.letao.work.task.dao.mapper.PersonScheduleGroupMapper;
import cn.strong.letao.work.task.entity.PersonScheduleGroup;
import cn.strong.letao.work.task.entity.TaskRelation;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * <p>
 * 个人日程分组 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2023-09-06 16:04:14
 */
@Service
public class PersonScheduleGroupDaoImpl extends CustomServiceImpl<PersonScheduleGroupMapper, PersonScheduleGroup> implements PersonScheduleGroupDao {

    @Resource
    private TaskRelationDaoImpl taskRelationDao;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Override
    public List<PersonScheduleGroupResponse> getGroupList(Long userId) {
        List<PersonScheduleGroupResponse> list = Lists.newArrayList();
        QueryWrapper<PersonScheduleGroup> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(PersonScheduleGroup::getCreatedBy, userId)
                .eq(PersonScheduleGroup::getIsDeleted, false);
        List<PersonScheduleGroup> selectList = baseMapper.selectList(queryWrapper);

        if (CollectionUtils.isNotEmpty(selectList)) {
            selectList.forEach(w -> list.add(new PersonScheduleGroupResponse(w.getId(), w.getGroupName(), w.getGroupRemark(), Boolean.FALSE)));
        }
        return list;
    }

    @Override
    public List<PersonScheduleGroupResponse> getGlobalGroupList() {
        List<PersonScheduleGroupResponse> list = Lists.newArrayList();
        List<PersonScheduleGroup> selectList = this.lambdaQuery()
                .eq(PersonScheduleGroup::getCreatedBy, 0L)
                .list();
        if (CollectionUtils.isNotEmpty(selectList)) {
            selectList.forEach(w -> list.add(new PersonScheduleGroupResponse(w.getId(), w.getGroupName(), w.getGroupRemark(), Boolean.TRUE)));
        }
        return list;
    }

    @Override
    public Boolean addGroup(PersonScheduleGroupRequest request, Long orgId) {
        PersonScheduleGroup group = new PersonScheduleGroup();
        BeanUtils.copyProperties(request, group);
        group.setOrgRootId(orgId);
        return baseMapper.insert(group) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean deleteGroup(Long id, Long userId) {
        PersonScheduleGroup group = baseMapper.selectById(id);
        Asserts.notNull(group, "分组不存在");
        Asserts.isTrue(Objects.equals(group.getCreatedBy(), userId), "对不起，您暂无权限操作");

        processRelationTaskToDefaultPersonSchedule(id);

        return baseMapper.deleteById(id) > 0;
    }

    private void processRelationTaskToDefaultPersonSchedule(Long id) {
        List<TaskRelation> taskRelations = taskRelationDao.queryByRelationIdAndRelationType(id, TaskRelationTypeEnum.PERSON_SCHEDULE_GROUP.getCode());
        if (CollectionUtils.isEmpty(taskRelations)) {
            return;
        }
        Set<Long> taskIds = CollectionUtils.convertToSet(taskRelations, TaskRelation::getTaskId);
        List<TaskInfo> taskInfoList = taskInfoDao.listByIds(taskIds);

        List<PersonScheduleGroupResponse> globalGroupList = getGlobalGroupList();
        Asserts.notEmpty(globalGroupList, "默认分组不存在");
        Long defaultPersonScheduleGroupId = globalGroupList.get(0).getId();
        Asserts.notNull(defaultPersonScheduleGroupId, "默认分组ID不存在");

        List<TaskInfo> updateTaskInfoList = Lists.newArrayList();
        for (TaskInfo taskInfo : taskInfoList) {
            TaskInfo updateTaskInfo = new TaskInfo();
            ExtraInfoDTO extraInfoDTO = JsonUtils.parseObject(taskInfo.getExtraInfo(), ExtraInfoDTO.class);
            extraInfoDTO.setPersonScheduleGroupId(defaultPersonScheduleGroupId);
            updateTaskInfo.setId(taskInfo.getId());
            updateTaskInfo.setExtraInfo(JsonUtils.toJSONString(extraInfoDTO));
            updateTaskInfoList.add(updateTaskInfo);
        }
        if (CollectionUtils.isNotEmpty(updateTaskInfoList)) {
            taskInfoDao.updateBatchById(updateTaskInfoList);
        }

        taskRelations.forEach(taskRelation -> taskRelation.setRelationId(defaultPersonScheduleGroupId));
        taskRelationDao.updateBatchById(taskRelations);
    }

    @Override
    public Boolean editGroup(PersonScheduleGroupRequest request, Long userId) {
        PersonScheduleGroup group = baseMapper.selectById(request.getId());
        Asserts.notNull(group, "分组不存在");
        Asserts.isTrue(Objects.equals(group.getCreatedBy(), userId), "对不起，您暂无权限操作");
        BeanUtils.copyProperties(request, group);
        return baseMapper.updateById(group) > 0;
    }
}
