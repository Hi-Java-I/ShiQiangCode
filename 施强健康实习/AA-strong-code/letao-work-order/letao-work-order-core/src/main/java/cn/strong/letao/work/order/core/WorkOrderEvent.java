package cn.strong.letao.work.order.core;

import java.io.Serializable;

public interface WorkOrderEvent<REQ, RESP> extends Serializable {
    /**
     * 事件请求
     *
     * @return
     */
    REQ request();

    /**
     * 事件响应
     */
    RESP response();

    /**
     * 设置响应结果
     *
     * @param response
     */
    void response(Object response);

    class WorkOrderEventImpl implements WorkOrderEvent<Object,Object> {
        private Object request;
        private Object response;

        @Override
        public Object request() {
            return request;
        }

        @Override
        public Object response() {
            return response;
        }

        @Override
        public void response(Object response) {
            this.response = response;
        }
    }

    public static WorkOrderEvent create(Object request) {
        WorkOrderEventImpl workOrderEvent = new WorkOrderEventImpl();
        workOrderEvent.request = request;
        return workOrderEvent;
    }

}
