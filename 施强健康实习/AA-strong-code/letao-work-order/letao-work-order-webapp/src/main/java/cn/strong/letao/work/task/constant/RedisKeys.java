package cn.strong.letao.work.task.constant;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/20 09:30.
 */
public interface RedisKeys {
    String TIME_OUT_PRIVATE_CHAT_WORK_ORDER_KEY_PREFIX = "wo:pc:timeout:";

    String SIGN_MQ_CREATE_PRIVATE_CHAT_WORK_ORDER_KEY_PREFIX = "wo:pc:sign:mq:create:";
    String LOCK_MQ_CREATE_PRIVATE_CHAT_WORK_ORDER_KEY_PREFIX = "wo:pc:lock:mq:create:";
    String SIGN_MQ_COMPLETE_PRIVATE_CHAT_WORK_ORDER_KEY_PREFIX = "wo:pc:sign:mq:complete:";
    String LOCK_MQ_COMPLETE_PRIVATE_CHAT_WORK_ORDER_KEY_PREFIX = "wo:pc:lock:mq:complete:";

    String SIGN_EVENT_CREATE_PRIVATE_CHAT_WORK_ORDER_KEY_PREFIX = "wo:pc:sign:event:create:";
    String LOCK_EVENT_CREATE_PRIVATE_CHAT_WORK_ORDER_KEY_PREFIX = "wo:pc:lock:event:create:";

    /**
     * 事件请求唯一值检验key
     */
    String EVENT_ONLY_REQUEST_CHECK_KEY = "event:only:request:check:";


    /**
     * 待办
     */
    String LETAO_UNFINISHED_TASK_CNT = "letao:unfinished:task:cnt:";

    /**
     * 日程
     */
    String LETAO_UNFINISHED_SCHEDULE_CNT = "letao:unfinished:schedule:cnt::";

    /**
     * 分布式锁校验key
     */
    String IDEMPOTENT_CHECK_KEY = "event:idempotent:request:check:";

    /**
     * 私聊工单幂等校验key
     */
    String IDEMPOTENT_REDIS_CHECK_KEY = "private:request:check:";

}
