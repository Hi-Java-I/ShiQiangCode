package cn.strong.letao.work.order.core.privatechat;

import cn.strong.letao.work.order.constants.PrivateChatWorkOrderEventType;

/**
 * 私聊工单事件处理器
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/15 13:54.
 */
public interface PrivateChatWorkOrderEventHandler<REQ, RESP> {
    PrivateChatWorkOrderEventType getEventType();


    REQ parseRequest(String request);

    /**
     * 处理私聊工单事件
     *
     * @param event 私聊工单事件
     */
    void handle(Event<REQ, RESP> event);
}
