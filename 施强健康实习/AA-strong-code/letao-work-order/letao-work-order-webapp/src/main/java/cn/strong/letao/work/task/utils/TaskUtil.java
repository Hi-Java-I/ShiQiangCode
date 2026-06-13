package cn.strong.letao.work.task.utils;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.constants.task.TaskRoleEnum;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.config.TaskStatusConfig;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

import static cn.strong.letao.work.order.constants.task.TaskConstants.REMARK;

/**
 * @author Mars
 * @date 2023/4/10 14:07
 */
@Component
public class TaskUtil {

    @Resource
    private TaskStatusConfig taskStatusConfig;

    public List<Integer> getTaskPreStatusListOrDefault(Long systemSource, TaskEventEnum taskEventEnum, Integer... taskStatus) {
        Map<Long, Map<TaskEventEnum, List<Integer>>> systemSourceAndTaskPreStatusMap = taskStatusConfig.getSystemSourceAndTaskPreStatusMap();
        if (CollectionUtils.isEmpty(systemSourceAndTaskPreStatusMap)) {
            return Arrays.asList(taskStatus);
        }
        return Optional.ofNullable(systemSourceAndTaskPreStatusMap.get(systemSource))
                .map(map -> map.get(taskEventEnum))
                .orElse(Arrays.asList(taskStatus));
    }

    public Integer getTargetStateOrDefault(Long systemSource, Integer defaultTaskStatus) {
        Map<Long, Integer> systemSourceAndInitStatusMap = taskStatusConfig.getSystemSourceAndInitStatusMap();
        if (CollectionUtils.isEmpty(systemSourceAndInitStatusMap)) {
            return defaultTaskStatus;
        }
        return systemSourceAndInitStatusMap.getOrDefault(systemSource, defaultTaskStatus);
    }

    public static String getProcessContent(String extra, String remark) {
        JSONObject extraJson = null;
        if (Objects.nonNull(extra)) {
            extraJson = JSON.parseObject(extra);
        }
        if (Objects.isNull(extraJson)) {
            extraJson = new JSONObject();
        }

        extraJson.put(REMARK, remark);
        return JsonUtils.toJSONString(extraJson);
    }

    public static boolean noHasBelongUserTask(TaskInfo dbTaskInfo) {
        return isDefaultBelongUserId(dbTaskInfo.getBelongUserId());
    }

    public static boolean isDefaultBelongUserId(Long belongUserId) {
        return Objects.equals(belongUserId, 0L);
    }

    public static List<Long> getChargeUserIds(Map<Integer, List<Long>> otherRoleMap) {
        return Optional.ofNullable(otherRoleMap)
                .map(map -> map.get(TaskRoleEnum.CHARGE_USER.getCode()))
                .orElse(null);
    }

    public static Long getRootTaskId(TaskInfo taskInfo) {
        if (taskInfo.getParentId() <= 0) {
            return taskInfo.getId();
        }

        String parentPath = taskInfo.getParentPath();
        if (StringUtils.isEmpty(parentPath) || parentPath.length() <= 2) {
            return null;
        }

        String taskIdStr = parentPath.substring(2, parentPath.indexOf("-", 2));
        return Long.valueOf(taskIdStr);
    }

    public static Long getParentTaskId(String parentPath) {
        String[] taskIdArr = parentPath.split("-");
        String parentTaskIdStr = taskIdArr[taskIdArr.length - 1];
        return Long.valueOf(parentTaskIdStr);
    }

}
