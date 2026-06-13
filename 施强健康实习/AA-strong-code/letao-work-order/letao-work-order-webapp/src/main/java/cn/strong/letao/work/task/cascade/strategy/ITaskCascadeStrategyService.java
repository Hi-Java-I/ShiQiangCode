package cn.strong.letao.work.task.cascade.strategy;

import cn.strong.letao.work.task.dto.TaskCascadeParamDTO;

/**
 * 父子任务级联更新
 *
 * @author Mars
 * @date 2023/7/17 16:31
 */
public interface ITaskCascadeStrategyService {

    String getCascadeStrategy();

    void process(TaskCascadeParamDTO taskCascadeParamDTO);
}
