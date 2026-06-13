package cn.strong.letao.work.order.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.Serializable;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/20 10:14.
 */
@Data
@Configuration
public class MqProperties implements Serializable {

    //消息投递拼接字符
    public static final String SEPARATOR = ":";
    //异步事件触发tag
    public static final String EVENT_TAG = "letao_workorder_event_tag";
    //销售工单创建通知tag
    public static final String WORK_ORDER_CREATE_SALE_TAG = "work_order_create_sale_tag";
    //健管工单分配成功通知
    public static final String WORK_ORDER_ALLOCATE_TAG = "work_order_allocate_tag";
    //销售工单失效-异步通知
    public static final String WORK_ORDER_INVALID_TAG = "work_order_invalid_tag";
    //健管工单自动完成-异步通知
    public static final String WORK_ORDER_AUTOCOMPLETE_TAG = "work_order_autocomplete_tag";
    //健管工单待处理自动完成-异步通知
    public static final String WORK_ORDER_PENDING_AUTOCOMPLETE_TAG = "work_order_pending_autocomplete_tag";
    //工单事件完成记录埋点-异步通知
    public static final String WORK_ORDER_EVENT_TRACE_TAG = "work_order_event_trace_tag";
    /**
     * 健管工作痕迹异步处理
     */
    public static final String WORK_RECORD_ASYNC_DEAL_TAG="work_record_async_deal_tag";

    /**
     * 工单-完成-oa
     */
    public static final String WORK_ORDER_COMPLETE_OA_TAG = "work_order_complete_oa_tag";

    private static final long serialVersionUID = 1338930453984287419L;

    /**
     * 乐桃公共topic
     */
    public static String commonTopic;

    public static String taskMsgTopic;

    //事件消费者群
    public static String eventConsumerGroup;
    //健管工单分配完成通知
    public static String healthAllocateNoticeConsumerGroup;
    //销售工单创建成功通知
    public static String healthCreateNoticeConsumerGroup;

    public static String taskMsgConsumerGroup;

    @Value("${letao.work.common.topic:letao_workorder_common_topic}")
    public void setCommonTopic(String topic) {
        commonTopic = topic;
    }

    @Value("${letao.task.msg.topic:letao_task_msg_topic}")
    public void setTaskMsgTopic(String topic) {
        taskMsgTopic = topic;
    }

    @Value("${workorder.event.consumer.group:workorder_event_consumer_group}")
    public void setEventConsumerGroup(String eventConsumer) {
        eventConsumerGroup = eventConsumer;
    }

    @Value("${health.work.order.allocate.notice.consumer.group:health_work_order_allocate_notice_consumer_group}")
    public void setHealthAllocateNoticeConsumer(String healthAllocateNoticeConsumer) {
        healthAllocateNoticeConsumerGroup = healthAllocateNoticeConsumer;
    }

    @Value("${health.work.order.create.notice.consumer.group:health_work_order_create_notice_consumer_group}")
    public void setHealthCreateNoticeConsumer(String healthCreateNoticeConsumer) {
        healthCreateNoticeConsumerGroup = healthCreateNoticeConsumer;
    }

    @Value("${task.msg.consumer.group:task_msg_consumer_group}")
    public void setTaskMsgConsumerGroup(String consumerGroup) {
        taskMsgConsumerGroup = consumerGroup;
    }
}
