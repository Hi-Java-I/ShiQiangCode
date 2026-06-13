package cn.strong.letao.work.task.align.factory;

import cn.strong.letao.work.task.align.strategy.ITaskAlignInfoStrategyService;
import cn.strong.letao.work.task.dto.TaskAlignInfoParamDTO;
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
public class TaskAlignInfoStrategyFactory implements ApplicationContextAware {

    // 存放对应的类型和实现类
    private static final Map<String, ITaskAlignInfoStrategyService> TASK_ALIGN_INFO_STRATEGY_SERVICE_MAP = new ConcurrentHashMap<>();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, ITaskAlignInfoStrategyService> tempMap = applicationContext.getBeansOfType(ITaskAlignInfoStrategyService.class);

        tempMap.values().forEach(strategyService -> TASK_ALIGN_INFO_STRATEGY_SERVICE_MAP.put(strategyService.getAlignInfoStrategy(), strategyService));
    }

    // 工厂方法
    public void process(TaskAlignInfoParamDTO taskAlignInfoParamDTO){

        //根据不同类型，获取不同的实现类
        ITaskAlignInfoStrategyService taskAlignInfoStrategyService = TASK_ALIGN_INFO_STRATEGY_SERVICE_MAP.get(taskAlignInfoParamDTO.getAlignInfoStrategy());

        if (taskAlignInfoStrategyService != null) {
            taskAlignInfoStrategyService.process(taskAlignInfoParamDTO);
        }
    }
}
