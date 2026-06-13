package cn.strong.letao.work.task.component;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.work.task.constant.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.component.ITaskBusinessComponent;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.request.task.TaskAddProcessEventReq;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskBaseEventReq;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.facade.OrgUserFacade;
import cn.strong.letao.work.task.facade.TaskFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * 任务添加附件和备注 业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskAddProcessComponent implements ITaskBusinessComponent<TaskAddProcessEventReq, Boolean> {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private OrgUserFacade orgUserFacade;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Override
    public void checkParams(TaskBaseAO<TaskAddProcessEventReq, Boolean> request) {
        Asserts.notNull(request);
        Asserts.notNull(request.getReq(), "请求不能为空");
        Asserts.notNull(request.getReq().getTaskId(), "任务id不能为空");
        Asserts.notNull(request.getReq().getContentInfo(), "任务内容信息不能为空");
    }

    @Override
    public void execute(TaskBaseAO<TaskAddProcessEventReq, Boolean> request) {
        TaskAddProcessEventReq req = request.getReq();
        TaskInfo dbTaskInfo = taskInfoDao.getById(req.getTaskId());
        String processTitle = getProcessTitle(request);
        // 2、保存务流程
        taskFacade.saveWorkOrderProcess(dbTaskInfo, processTitle, req.getContentInfo(), TaskEventEnum.ADD_PROCESS.getCode());
        request.setResult(Boolean.TRUE);
    }

    private String getProcessTitle(TaskBaseAO<TaskAddProcessEventReq, Boolean> request) {
        TaskBaseEventReq req = request.getReq();
        if (Objects.nonNull(req.getProcessTitle())) {
            return req.getProcessTitle();
        }
        if (BooleanUtil.isTrue(req.getHasDefaultUserProcessTitle())) {
            TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
            Long operatorId = taskAuthInfo.getOperatorId(); // 任务执行人

            Map<Long, OrgUserResponse> orgUserMap = orgUserFacade.getOrgUserMap(taskAuthInfo.getOrgRootId(), operatorId);
            UserInfoBO belongUserBO = orgUserFacade.getUserInfo(orgUserMap.get(operatorId));
            return getProcessTitle(belongUserBO);
        }
        return ProcessTitleConstant.DEFAULT_TASK_ADD_CONTENT;
    }

    private String getProcessTitle(UserInfoBO belongUserBO) {
        String belongUserName = belongUserBO.getUserName();
        String belongJobName = belongUserBO.getJobName();
        return String.format(ProcessTitleConstant.TASK_ADD_CONTENT, belongUserName, belongJobName);
    }

}