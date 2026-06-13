package com.drstrong.ai.assistant.core.node.edge;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.mapper.AiSceneConfigMapper;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.enums.BizTypeEnum;
import com.drstrong.ai.assistant.pojo.DO.AiSceneConfigDO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2025/10/18 15:33
 */
@Component(value = EdgeConstant.IN_PROGRESS_JUDGE_EDGE)
@Slf4j
public class InProgressJudgeEdge extends AbstractEdgeAction {

    @Resource
    private AiSceneConfigMapper aiSceneConfigMapper;

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        String inProgressScene = overAllState.value(GraphParamConstant.IN_PROGRESS_AI_SCENE, String.class).orElse(null);
        if (StringUtils.isNotBlank(inProgressScene)) {
            // 返回进行中的智能体
            AiSceneConfigDO aiSceneConfigDO = aiSceneConfigMapper.getBySceneCode(inProgressScene);
            overAllState.input(Map.of(GraphParamConstant.DECISION_EXECUTION_WORKFLOW, Objects.nonNull(aiSceneConfigDO) ? aiSceneConfigDO.getGraphCode() : BizTypeEnum.PATIENT_PRIVATE_CHAT_WORKFLOW.getBizType()));
            return GraphResultConstant.YES;
        }
        // 返回私聊工作流类型
        overAllState.input(Map.of(GraphParamConstant.DECISION_EXECUTION_WORKFLOW, BizTypeEnum.PATIENT_PRIVATE_CHAT_WORKFLOW.getBizType()));
        return GraphResultConstant.YES;
    }

}
