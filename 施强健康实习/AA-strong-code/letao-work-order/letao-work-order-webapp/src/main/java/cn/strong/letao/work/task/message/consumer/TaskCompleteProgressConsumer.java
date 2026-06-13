//package cn.strong.letao.work.task.message.consumer;
//
//import cn.hutool.core.util.NumberUtil;
//import cn.strong.letao.work.order.config.MqProperties;
//import cn.strong.letao.work.order.constants.WorkOrderState;
//import cn.strong.letao.work.task.entity.WorkorderInfo;
//import cn.strong.letao.work.task.dao.WorkorderInfoService;
//import cn.strong.letao.work.task.pojo.TaskEventMessage;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//import java.math.BigDecimal;
//import java.util.List;
//import java.util.Objects;
//
///**
// * 任务完成进度消费监听器
// *
// * @author Mars
// * @date 2023/4/14 21:21
// */
//@Component
//@RocketMQMessageListener(topic = "${letao.task.topic:letao_task_topic}",
//        selectorExpression = MqProperties.TASK_COMPLETE_PROGRESS_TAG,
//        consumerGroup = "${task.completeprogress.consumer.group:task_completeprogress_consumer_group}")
//@Slf4j
//public class TaskCompleteProgressConsumer implements RocketMQListener<TaskEventMessage> {
//
//    @Resource
//    private WorkorderInfoService workorderInfoService;
//
//    @Override
//    public void onMessage(TaskEventMessage message) {
//        log.info("taskCompleteProgressConsumer接收message={}", message);
//        Long parentId = message.getParentId();
//        if (Objects.isNull(parentId) || parentId <= 0L) {
//            return;
//        }
//
//        WorkorderInfo parentTaskInfo = workorderInfoService.getById(parentId);
//        if (Objects.isNull(parentTaskInfo)) {
//            return;
//        }
//
//        // 根据父类获取子类
//        List<WorkorderInfo> taskInfoList = workorderInfoService.getWorkOrderByParentId(parentId);
//        long finishChildTaskNum = taskInfoList.stream().filter(e -> Objects.equals(WorkOrderState.FINISHED.getCode(), e.getState())).count();
//        long totalChildTaskNum = taskInfoList.stream().filter(e -> !Objects.equals(WorkOrderState.REVOKE.getCode(), e.getState())).count();
//
//        BigDecimal taskCompleteProgress = computeTaskCompleteProgress(finishChildTaskNum, totalChildTaskNum);
//        if (Objects.equals(taskCompleteProgress, parentTaskInfo.getTaskCompleteProgress())) {
//            return;
//        }
//
//        WorkorderInfo updateTaskInfo = new WorkorderInfo();
//        updateTaskInfo.setId(parentId);
//        updateTaskInfo.setTaskCompleteProgress(taskCompleteProgress);
//        workorderInfoService.updateById(updateTaskInfo);
//    }
//
//    private BigDecimal computeTaskCompleteProgress(long finishChildTaskNum, long totalChildTaskNum) {
//        if (totalChildTaskNum == 0) {
//            return BigDecimal.ZERO;
//        }
//
//        return NumberUtil.div(finishChildTaskNum + "", totalChildTaskNum + "", 2);
//    }
//}
