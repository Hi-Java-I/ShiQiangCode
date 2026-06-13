package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.fastjson.JSON;
import com.drstrong.ai.assistant.core.tools.ScaleCenterTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/11/21 17:23
 * @ClassName: QueryScaleResultNode
 * @Description : 查询量表测评结果节点
 */
@Component(value = NodeConstant.QUERY_SCALE_RESULT_NODE)
@Slf4j
public class QueryScaleResultNode extends AbstractNodeAction {

    @Resource
    private ScaleCenterTool scaleCenterTool;

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String, Object> paramMap = new HashMap<>();
        Chat chat = (Chat) overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        ScaleCenterTool.ScaleCenterRequest scaleCenterRequest = new ScaleCenterTool.ScaleCenterRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId());
        String scaleCenterInfo = scaleCenterTool.apply(scaleCenterRequest);
        paramMap.put(GraphParamConstant.SCALE_FILL_RESULT, scaleCenterInfo);

        // 解析是否推荐药品和推荐药品信息
        Map<String, Object> scaleResultMap = JSON.parseObject(scaleCenterInfo, Map.class);
        boolean needDrugRecommend = Boolean.parseBoolean((String) scaleResultMap.getOrDefault("是否推荐药品", "false"));
        String recommendDrugInfo = (String) scaleResultMap.getOrDefault("推荐药品信息", "");

        // 设置判断标志
        paramMap.put(GraphParamConstant.NEED_DRUG_RECOMMEND, needDrugRecommend);
        paramMap.put(GraphParamConstant.MEDICINE_INFO, recommendDrugInfo);
        // 默认值，以免后续判断，进入不了RAG，导致报错
        paramMap.put(GraphParamConstant.MEDICINE_KNOWLEDGE_PARAM, "");

        log.info("推荐药品判断 - 是否有推荐药品: {}, 推荐药品信息: {}", needDrugRecommend, recommendDrugInfo);
        return paramMap;
    }
}
