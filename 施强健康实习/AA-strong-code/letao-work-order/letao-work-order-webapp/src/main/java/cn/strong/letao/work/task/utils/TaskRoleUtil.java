package cn.strong.letao.work.task.utils;

import cn.strong.letao.work.order.constants.task.TaskParticipantTypeEnum;
import cn.strong.letao.work.order.constants.task.TaskRoleEnum;

import java.util.*;

public class TaskRoleUtil {
    private TaskRoleUtil() {}

    public static Integer participantToRoleEnum(Integer participantType) {
        if(Objects.equals(participantType, TaskParticipantTypeEnum.CHARGE_ER.getCode())) {
            return TaskRoleEnum.CHARGE_USER.getCode();
        }else if(Objects.equals(participantType, TaskParticipantTypeEnum.CC_ER.getCode())) {
            return TaskRoleEnum.CC_USER.getCode();
        }
        return -1;
    }

    public static Map<Integer, List<Long>> participantToRoleEnumMap(Map<Integer, List<Long>> participantUserIdsMap) {
        Map<Integer, List<Long>> roleMap = new HashMap<>();
        for (Integer participantType : participantUserIdsMap.keySet()) {
            if (Objects.equals(participantType, TaskParticipantTypeEnum.CHARGE_ER.getCode())) {
                roleMap.put(TaskRoleEnum.CHARGE_USER.getCode(),participantUserIdsMap.get(participantType));
            } else if (Objects.equals(participantType, TaskParticipantTypeEnum.CC_ER.getCode())) {
                roleMap.put(TaskRoleEnum.CC_USER.getCode(),participantUserIdsMap.get(participantType));
            }
        }
        return roleMap;
    }

    public static List<Integer> roleListToParticipantList(List<Integer> otherRoles) {
        List<Integer> participantIds = new ArrayList<>();
        for (Integer roleId : otherRoles) {
            if (Objects.equals(roleId, TaskRoleEnum.CHARGE_USER.getCode())) {
                participantIds.add(TaskParticipantTypeEnum.CHARGE_ER.getCode());
            } else if (Objects.equals(roleId, TaskRoleEnum.CC_USER.getCode())) {
                participantIds.add(TaskParticipantTypeEnum.CC_ER.getCode());
            }
        }
        return participantIds;
    }
}
