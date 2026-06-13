package cn.strong.letao.work.order.core.overdueEventHandler;

import cn.strong.letao.work.order.constants.OperateActionEnum;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;

@Api("预期公用事件处理器")
@Component
@Slf4j
public class OverdueCommonEventHandler {
    /**
     * 过期-工单记录
     * @param content 工单记录
     * @return 工单内容
     */
    WorkOrderContent overdueWorkOrderLog(WorkOrderContent content, String processorName) {
        if(content==null){
            content=new WorkOrderContent();
        }
        content.setOperateTime(new Date());
        content.setProcessorName(processorName);
        content.setOperateAction(OperateActionEnum.OVERDUE.getCode());
        content.setDetail("BD工单已过期");
        content.setOperateAccount("系统");
        return content;
    }
}
