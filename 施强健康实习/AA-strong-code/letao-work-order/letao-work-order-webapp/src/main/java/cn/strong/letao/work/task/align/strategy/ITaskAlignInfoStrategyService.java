package cn.strong.letao.work.task.align.strategy;

import cn.strong.letao.work.task.dto.TaskAlignInfoParamDTO;

/**
 * 任务信息对齐更新
 *
 * @author Mars
 * @date 2023/7/17 16:31
 */
public interface ITaskAlignInfoStrategyService {

    String getAlignInfoStrategy();

    void process(TaskAlignInfoParamDTO taskAlignInfoParamDTO);
}
