package cn.strong.letao.work.task.cascade.factory;

import cn.strong.letao.work.task.cascade.strategy.ITaskCascadeStrategyService;
import cn.strong.letao.work.task.dto.TaskCascadeParamDTO;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Mars
 * @date 2023/7/17 16:58
 */
@Component
public class TaskCascadeStrategyFactory implements ApplicationContextAware {

    // 存放对应的类型和实现类
    private static final Map<String, ITaskCascadeStrategyService> TASK_CASCADE_STRATEGY_SERVICE_MAP = new ConcurrentHashMap<>();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, ITaskCascadeStrategyService> tempMap = applicationContext.getBeansOfType(ITaskCascadeStrategyService.class);

        tempMap.values().forEach(strategyService -> TASK_CASCADE_STRATEGY_SERVICE_MAP.put(strategyService.getCascadeStrategy(), strategyService));
    }

    // 工厂方法
    public void process(TaskCascadeParamDTO taskCascadeParamDTO){

        //根据不同类型，获取不同的实现类
        ITaskCascadeStrategyService taskCascadeStrategyService= TASK_CASCADE_STRATEGY_SERVICE_MAP.get(taskCascadeParamDTO.getCascadeStrategy());

        if (taskCascadeStrategyService != null) {
            taskCascadeStrategyService.process(taskCascadeParamDTO);
        }
    }
}
