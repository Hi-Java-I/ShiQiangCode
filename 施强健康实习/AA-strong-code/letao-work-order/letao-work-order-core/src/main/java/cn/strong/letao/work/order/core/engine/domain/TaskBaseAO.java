package cn.strong.letao.work.order.core.engine.domain;

import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskConfig;

/**
 * 任务参数对象
 * 
 * @author Mars
 * @date 2023/4/2 19:59
 */
public class TaskBaseAO<R, T> extends AbstractProcessorDomain<R, T> {

    private final HeaderMessage headerMessage;

    public TaskBaseAO(R req, HeaderMessage headerMessage) {
        super(req);
        this.headerMessage = headerMessage;
    }

    public HeaderMessage getHeaderMessage() {
        return headerMessage;
    }

    public TaskConfig getTaskConfig() {
        return headerMessage.getTaskConfig();
    }

    public TaskAuthInfo getTaskAuthInfo() {
        return headerMessage.getTaskAuthInfo();
    }
}