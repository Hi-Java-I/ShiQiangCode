package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Author Zan
 * @Create 2025/11/24 14:56
 * @ClassName: DrugRecommendJudgeEdge
 * @Description : 推荐药品判断Edge
 */
@Component(value = EdgeConstant.DRUG_RECOMMEND_JUDGE_EDGE)
@Slf4j
public class DrugRecommendJudgeEdge extends AbstractEdgeAction {

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        // 从state中获取推荐药品信息
        Boolean needDrugRecommend = (Boolean) overAllState.data().get(GraphParamConstant.NEED_DRUG_RECOMMEND);
        String drugRecommendInfo = (String) overAllState.data().get(GraphParamConstant.MEDICINE_INFO);

        log.info("药品查询判断 - 是否有推荐药品: {}, 推荐药品信息: {}", needDrugRecommend, drugRecommendInfo);

        if (ObjectUtil.isNotNull(needDrugRecommend) && needDrugRecommend && StrUtil.isNotBlank(drugRecommendInfo)) {
            return GraphResultConstant.NEED_MEDICINE_QUERY;
        } else {
            return GraphResultConstant.SKIP_MEDICINE_QUERY;
        }
    }
}
