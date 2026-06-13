package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/11/24 15:07
 * @ClassName: DrugRecommendJudgeAction
 * @Description : 是否需要推荐药品action
 */
@Component(value = NodeConstant.DRUG_RECOMMEND_JUDGE_NODE)
@Slf4j
public class DrugRecommendJudgeAction extends AbstractNodeAction {

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        // 这个节点可以做一些额外的处理，如果不需要额外处理，直接返回空map
        Map<String, Object> paramMap = new HashMap<>();
        log.info("执行药品查询判断节点");
        return paramMap;
    }
}