package cn.strong.letao.work.task.check;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.constants.task.TaskRoleEnum;
import cn.strong.letao.work.order.core.engine.component.IBusinessComponent;
import cn.strong.letao.work.task.pojo.BaseTaskEventRequest;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class RoleChecker implements IBusinessComponent<BaseTaskEventRequest> {

    public static  Map<TaskEventEnum, List<TaskRoleEnum>> defaultRoleRelation;
    public final static List<TaskRoleEnum> UPDATE = Arrays.asList(TaskRoleEnum.CREATOR);
    public final static List<TaskRoleEnum> CLAIM = Arrays.asList(TaskRoleEnum.BELONG_USER);
    public final static List<TaskRoleEnum> DEAL = Arrays.asList(TaskRoleEnum.BELONG_USER);
    public final static List<TaskRoleEnum> COMPLETE = Arrays.asList(TaskRoleEnum.BELONG_USER);
    public final static List<TaskRoleEnum> DENY = Arrays.asList(TaskRoleEnum.BELONG_USER);
    public final static List<TaskRoleEnum> REVOKE = Arrays.asList(TaskRoleEnum.CREATOR);
    public final static List<TaskRoleEnum> DELETE = Arrays.asList(TaskRoleEnum.CREATOR);
    public final static List<TaskRoleEnum> ADD_PROCESS = Arrays.asList(TaskRoleEnum.CREATOR,TaskRoleEnum.BELONG_USER,TaskRoleEnum.CHARGE_USER);

    static {
        defaultRoleRelation = new HashMap<>();
        defaultRoleRelation.put(TaskEventEnum.UPDATE,UPDATE);
        defaultRoleRelation.put(TaskEventEnum.CLAIM,CLAIM);
        defaultRoleRelation.put(TaskEventEnum.DEAL,DEAL);
        defaultRoleRelation.put(TaskEventEnum.COMPLETE,COMPLETE);
        defaultRoleRelation.put(TaskEventEnum.DENY,DENY);
        defaultRoleRelation.put(TaskEventEnum.REVOKE,REVOKE);
        defaultRoleRelation.put(TaskEventEnum.DELETE,DELETE);
        defaultRoleRelation.put(TaskEventEnum.ADD_PROCESS,ADD_PROCESS);
    }

    @Override
    public void execute(BaseTaskEventRequest request) {
        /**
        BaseTaskEventReq req = request.getBaseTaskEventReq();
        if(Objects.equals(req.getTaskEventEnum(), TaskEventEnum.CREATE)) {
            return;
        }
        List<TaskRoleEnum> myRoles = taskRoleService.myTaskRole(req.getUserId(), req.getOrgRootId(), req.getSystemSource(), req.getTaskId());
        Boolean isAllow = isAllowRole(req.getTaskEventEnum(), myRoles);
        Asserts.isTrue(isAllow,"您无权进行此操作");
         */
    }
}
