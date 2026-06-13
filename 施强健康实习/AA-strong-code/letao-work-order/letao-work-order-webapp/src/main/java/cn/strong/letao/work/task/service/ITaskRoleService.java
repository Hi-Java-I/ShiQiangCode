package cn.strong.letao.work.task.service;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.constants.task.TaskRoleEnum;

import java.util.List;
import java.util.Map;

public interface ITaskRoleService {
    List<TaskRoleEnum> myTaskRole(Long userId, Long orgRootId, Long sysId, Long taskId);

    /**
     * 获取对应事件的更新消息的角色，(后续可通过数据库配置
     *
     * @param taskEventEnum
     * @param taskId
     * @return
     */
    List<Integer> getMessageUpdaterRole(TaskEventEnum taskEventEnum, Long taskId);

    /**
     * 获取对应事件的删除消息的角色，(后续可通过数据库配置
     *
     * @param taskEventEnum
     * @param taskId
     * @return
     */
    List<Integer> getMessageDeleterRole(TaskEventEnum taskEventEnum,Long taskId);

    /**
     * 获取任务角色对应用户ID
     * @param taskRoleEnums
     * @param taskId
     * @return
     */
    public List<Long> getRoleUserIds(List<Integer> taskRoleEnums, Long taskId);

    /**
     * 获取任务角色对应用户ID
     * @param taskRoleEnums
     * @param taskId
     * @return
     */
    Map<Integer,List<Long>> getRoleBelongUserIds(List<Integer> taskRoleEnums, Long taskId);

    Map<Integer, List<Long>>  getAllRoleUserIdsMap(Long taskId);
}
