package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.mapper.AiSceneMapper;
import com.drstrong.ai.assistant.mapper.query.AiSceneQuery;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.model.enums.SceneStateEnum;
import com.drstrong.ai.assistant.pojo.DO.AiKeyWordDO;
import com.drstrong.ai.assistant.pojo.DO.AiSceneDO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2025/10/18 15:12
 */
@Component(value = NodeConstant.QUERY_ENABLE_OR_IN_PROGRESS_AI_SCENE_NODE)
@Slf4j
public class QueryEnableOrInProgressAiSceneAction extends AbstractNodeAction {

    @Resource
    private AiSceneMapper aiSceneMapper;

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        // 查询进行中或者启用中的ai场景
        Map<String, Object> paramMap = new HashMap<>();
        Chat chat = (Chat) overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        List<AiSceneDO> aiSceneDOS = listAiScene(chat);
        if (CollUtil.isEmpty(aiSceneDOS)) {
            paramMap.put(GraphParamConstant.ENABLE_AI_SCENE, StrUtil.EMPTY);
            paramMap.put(GraphParamConstant.IN_PROGRESS_AI_SCENE, StrUtil.EMPTY);
            return paramMap;
        }
        // 启用的场景
        String collect = aiSceneDOS.stream().filter(i -> SceneStateEnum.ENABLE.getState().equals(i.getSceneState()))
                .map(AiSceneDO::getSceneCode).collect(Collectors.joining(";"));
        paramMap.put(GraphParamConstant.ENABLE_AI_SCENE, collect);
        // 进行中的场景
        String inProgressCode = aiSceneDOS.stream().filter(i -> SceneStateEnum.IN_PROGRESS.getState().equals(i.getSceneState()))
                .map(AiSceneDO::getSceneCode).findFirst().orElse(null);
        paramMap.put(GraphParamConstant.IN_PROGRESS_AI_SCENE, inProgressCode);
        return paramMap;
    }

    private List<AiSceneDO> listAiScene(Chat chat) {
        AiSceneQuery aiSceneQuery = new AiSceneQuery();
        aiSceneQuery.setSceneStates(Arrays.asList(SceneStateEnum.IN_PROGRESS.getState(), SceneStateEnum.ENABLE.getState()));
        aiSceneQuery.setPatientUserId(chat.getPatientUcUserId());
        aiSceneQuery.setDoctorUserId(chat.getDoctorUcUserId());
        return aiSceneMapper.querySceneList(aiSceneQuery);
    }

}
