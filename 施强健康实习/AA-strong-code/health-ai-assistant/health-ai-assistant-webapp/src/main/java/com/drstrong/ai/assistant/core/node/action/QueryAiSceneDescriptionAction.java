package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.mapper.AiKeyWordMapper;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiKeyWordDO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2025/10/18 15:14
 */
@Component(value = NodeConstant.QUERY_AI_SCENE_DESCRIPTION_NODE)
@Slf4j
public class QueryAiSceneDescriptionAction extends AbstractNodeAction {

    @Resource
    private AiKeyWordMapper aiKeyWordMapper;

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        // 查询ai场景描述
        Map<String, Object> paramMap = new HashMap<>();
        List<String> aiSceneCodes = overAllState.value(GraphParamConstant.ENABLE_AI_SCENE, String.class).map(i->List.of(i.split(";"))).orElse(new ArrayList<>());
        List<AiKeyWordDO> aiKeyWordDOS = aiKeyWordMapper.listByKeyWordTypes(aiSceneCodes);
        if (CollUtil.isEmpty(aiKeyWordDOS)) {
            paramMap.put(GraphParamConstant.AI_SCENE_DESCRIPTION, StrUtil.EMPTY_JSON);
        }
        Map<String, String> collect = aiKeyWordDOS.stream().collect(Collectors.toMap(AiKeyWordDO::getKeyWordType, AiKeyWordDO::getKeyWord, (v1, v2) -> v1));
        paramMap.put(GraphParamConstant.AI_SCENE_DESCRIPTION, collect);
        return paramMap;
    }
}
