package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.core.engine.component.ITaskBusinessComponent;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.TaskUpdateEventReq;
import cn.strong.letao.work.task.align.factory.TaskAlignInfoStrategyFactory;
import cn.strong.letao.work.task.dto.TaskAlignInfoParamDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 任务信息对齐 核心业务组件
 *
 * @author Mars
 * @date 2023/8/4 17:42
 */
@Component
@Slf4j
public class TaskAlignInfoComponent implements ITaskBusinessComponent<TaskUpdateEventReq, Boolean> {

    private static final List<String> ALIGN_INFO_FIELDS = Arrays.asList("title", "startTime", "timeoutTime");

    @Resource
    private TaskAlignInfoStrategyFactory taskAlignInfoStrategyFactory;

    @Override
    public void execute(TaskBaseAO<TaskUpdateEventReq, Boolean> request) {
        TaskUpdateEventReq req = request.getReq();
        if (StringUtils.isBlank(req.getAlignInfoStrategy()) || CollectionUtils.isEmpty(req.getAlignInfoFields())) {
            return;
        }
        List<String> alignInfoFields = req.getAlignInfoFields();
        boolean containsAny = org.apache.commons.collections4.CollectionUtils.containsAny(alignInfoFields, ALIGN_INFO_FIELDS);
        if (!containsAny) {
            return;
        }

        TaskAlignInfoParamDTO taskAlignInfoParamDTO = new TaskAlignInfoParamDTO();
        taskAlignInfoParamDTO.setAlignInfoStrategy(req.getAlignInfoStrategy());
        taskAlignInfoParamDTO.setAlignInfoFields(req.getAlignInfoFields());
        taskAlignInfoParamDTO.setTaskId(req.getTaskId());

        log.info("开始处理任务信息对齐, taskAlignInfoParamDTO={}", taskAlignInfoParamDTO);
        taskAlignInfoStrategyFactory.process(taskAlignInfoParamDTO);
    }

}