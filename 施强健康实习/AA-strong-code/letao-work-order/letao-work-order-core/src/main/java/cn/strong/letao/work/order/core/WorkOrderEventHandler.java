package cn.strong.letao.work.order.core;


public interface WorkOrderEventHandler<REQ, RESP> {

    REQ parseRequest(String request);

    /**
     * 处理事件
     */
    void handle(WorkOrderEvent<REQ, RESP> event);

}
