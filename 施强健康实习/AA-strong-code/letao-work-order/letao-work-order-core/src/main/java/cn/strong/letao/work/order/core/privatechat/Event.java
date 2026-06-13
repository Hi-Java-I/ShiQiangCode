package cn.strong.letao.work.order.core.privatechat;

import java.io.Serializable;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/15 14:05.
 */
public interface Event<REQ, RESP> extends Serializable {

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

    class EventImpl implements Event<Object,Object> {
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

    public static Event create(Object request) {
        EventImpl event = new EventImpl();
        event.request = request;
        return event;
    }


}
