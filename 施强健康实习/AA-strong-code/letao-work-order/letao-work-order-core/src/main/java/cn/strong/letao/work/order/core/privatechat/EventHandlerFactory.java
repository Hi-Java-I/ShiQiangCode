package cn.strong.letao.work.order.core.privatechat;

import cn.strong.common.utils.Asserts;
import cn.strong.letao.work.order.model.request.WorkOrderEventRequest;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 事件处理工厂
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/20 15:42.
 */
@Component
@Slf4j
public class EventHandlerFactory {
    @Resource
    private List<PrivateChatWorkOrderEventHandler> eventHandlers;

    public Event handle(Integer eventType, String request) {
        Asserts.notNull(eventType, "eventType不能为空");
        Event event = null;
        for (PrivateChatWorkOrderEventHandler handler : eventHandlers) {
            if (handler.getEventType() != null && handler.getEventType().getCode().equals(eventType)) {
                event = Event.create(handler.parseRequest(request));
                log.info("工单事件处理，eventType={},request：{}", eventType, JSON.toJSONString(event.request()));
                handler.handle(event);
                break;
            }
        }
        Asserts.notNull(event, "不支持的事件类型，eventType=" + eventType);
        return event;
    }

    public Event handle(WorkOrderEventRequest request) {
        Asserts.notNull(request, "request不能为空");
        Event event = null;
        for (PrivateChatWorkOrderEventHandler handler : eventHandlers) {
            if (handler.getEventType() != null && handler.getEventType().getCode().equals(request.getEventType())) {
                event = Event.create(request);
                handler.handle(event);
                break;
            }
        }
        Asserts.notNull(event, "不支持的事件类型，eventType=" + request.getEventType());
        return event;
    }

}
