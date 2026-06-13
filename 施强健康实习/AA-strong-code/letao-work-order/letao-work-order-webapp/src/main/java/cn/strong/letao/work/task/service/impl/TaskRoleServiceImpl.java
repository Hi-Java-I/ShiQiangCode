package cn.strong.letao.work.task.service.impl;

import cn.strong.leke.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.constants.task.TaskRoleEnum;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.dao.TaskParticipantDao;
import cn.strong.letao.work.task.pojo.Task;
import cn.strong.letao.work.task.service.ITaskRoleService;
import cn.strong.letao.work.task.service.ITaskService;
import cn.strong.letao.work.task.utils.TaskRoleUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.strong.letao.work.order.constants.task.TaskRoleEnum.*;

/**
 * 任务角色服务
 *
 * @author szz
 * @date 2023/4/3 14:42
 */
@Service
public class TaskRoleServiceImpl implements ITaskRoleService {

    private static Logger logger = LoggerFactory.getLogger(TaskRoleServiceImpl.class);

    public static final List<TaskRoleEnum> defaultRoles = new ArrayList<>();

    static {
        defaultRoles.add(CREATOR);
        defaultRoles.add(BELONG_USER);
        defaultRoles.add(CHARGE_USER);
        defaultRoles.add(CC_USER);
    }

    @Resource
    private ITaskService taskService;
    @Resource
    private TaskParticipantDao taskParticipantDao;

    @Override
    public List<TaskRoleEnum> myTaskRole(Long userId, Long orgRootId, Long sysId, Long taskId) {
        List<TaskRoleEnum> myRoles = new ArrayList<>();
        Task taskInfo = taskService.getTaskInfoById(taskId);
        TaskInfo workorderInfo = taskInfo.getWorkorderInfo();
        if (Objects.equals(workorderInfo.getBelongUserId(), userId)) {
            myRoles.add(BELONG_USER);
        }
        if (Objects.equals(workorderInfo.getCreatedBy(), userId)) {
            myRoles.add(CREATOR);
        }
        Map<Integer, List<Long>> participantUserIdsMap = taskParticipantDao.getAllParticipantUserIdsMap(taskId);
        Map<Integer, List<Long>> roleMap = TaskRoleUtil.participantToRoleEnumMap(participantUserIdsMap);
        List<Long> ids = roleMap.get(CHARGE_USER.getCode());
        if(CollectionUtils.isNotEmpty(ids) && ids.contains(userId)) {
            myRoles.add(CHARGE_USER);
        }
        logger.info("任务:" + taskId + "对应userID:" + userId + "的角色有：【" + myRoles.toString() + "m");
        return myRoles;
    }

    @Override
    public List<Integer> getMessageUpdaterRole(TaskEventEnum taskEventEnum, Long taskId) {
        List<Integer> updaterRoles = new ArrayList<>();
        switch (taskEventEnum) {
            case UPDATE:
                updaterRoles.add(BELONG_USER.getCode());
                break;
            case COMPLETE:
                updaterRoles.add(BELONG_USER.getCode());
        }
        return updaterRoles;
    }

    @Override
    public List<Integer> getMessageDeleterRole(TaskEventEnum taskEventEnum, Long taskId) {
        List<Integer> deleterRoles = new ArrayList<>();
        switch (taskEventEnum) {
            case CREATE:
                deleterRoles.add(BELONG_USER.getCode());
                break;
            case COMPLETE:
                deleterRoles.add(CREATOR.getCode());
                break;
            case DENY:
                deleterRoles.add(BELONG_USER.getCode());
                break;
            case REVOKE:
                deleterRoles.add(CREATOR.getCode());
                deleterRoles.add(BELONG_USER.getCode());
                break;
            case DELETE:
                deleterRoles.add(CREATOR.getCode());
                deleterRoles.add(BELONG_USER.getCode());
        }
        return deleterRoles;
    }

    @Override
    public List<Long> getRoleUserIds(List<Integer> taskRoleEnums, Long taskId) {
        List<Long> userIds = new ArrayList<>();
        if (CollectionUtils.isEmpty(taskRoleEnums)) {
            return userIds;
        }
        Task taskInfoById = taskService.getTaskInfoById(taskId);
        if(taskRoleEnums.contains(CREATOR.getCode())) {
            userIds.add(taskInfoById.getWorkorderInfo().getCreatedBy());
        }
        if(taskRoleEnums.contains(BELONG_USER.getCode())) {
            userIds.add(taskInfoById.getWorkorderInfo().getBelongUserId());
        }
        List<Integer> otherRoles = taskRoleEnums.stream().filter(r -> Objects.equals(r, CREATOR.getCode()) || Objects.equals(r, BELONG_USER.getCode())).collect(Collectors.toList());
        List<Long> participantIds = taskParticipantDao.getUserIdWithParticipantType(taskId, TaskRoleUtil.roleListToParticipantList(otherRoles));
        userIds.addAll(participantIds);
        return userIds;
    }

    @Override
    public Map<Integer, List<Long>> getRoleBelongUserIds(List<Integer> taskRoleEnums, Long taskId) {
        Map<Integer, List<Long>> roleUsers = new HashMap<>();
        if (CollectionUtils.isEmpty(taskRoleEnums)) {
            return roleUsers;
        }
        Task taskInfoById = taskService.getTaskInfoDTOById(taskId);
        if(taskRoleEnums.stream().anyMatch(roleEnum -> Objects.equals(roleEnum,CREATOR.getCode()))) {
            roleUsers.put(TaskRoleEnum.CREATOR.getCode(),Arrays.asList(taskInfoById.getWorkorderInfo().getCreatedBy()));
        }
        if(taskRoleEnums.stream().anyMatch(roleEnum -> Objects.equals(roleEnum,BELONG_USER.getCode()))) {
            roleUsers.put(BELONG_USER.getCode(),Arrays.asList(taskInfoById.getWorkorderInfo().getBelongUserId()));
        }
        List<Integer> otherRoles = taskRoleEnums.stream().filter(r -> Objects.equals(r, CREATOR) || Objects.equals(r, BELONG_USER)).collect(Collectors.toList());
        Map<Integer, List<Long>> userIdRoleMap = taskParticipantDao.getParticipantUserIdsMap(taskId, otherRoles);
        roleUsers.putAll(TaskRoleUtil.participantToRoleEnumMap(userIdRoleMap));
        return roleUsers;
    }

    @Override
    public Map<Integer, List<Long>>  getAllRoleUserIdsMap(Long taskId) {
        Map<Integer, List<Long>> roleUsers = new HashMap<>();
        Task taskInfoById = taskService.getTaskInfoDTOById(taskId);
        roleUsers.put(TaskRoleEnum.CREATOR.getCode(),Arrays.asList(taskInfoById.getWorkorderInfo().getCreatedBy()));
        roleUsers.put(BELONG_USER.getCode(),Arrays.asList(taskInfoById.getWorkorderInfo().getBelongUserId()));
        Map<Integer, List<Long>> participantUserIdsMap = taskParticipantDao.getParticipantUserIdsMap(taskId, new ArrayList<>());
        roleUsers.putAll(TaskRoleUtil.participantToRoleEnumMap(participantUserIdsMap));
        return roleUsers;
    }
}
