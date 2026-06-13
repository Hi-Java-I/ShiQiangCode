package com.drstrong.ai.assistant.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.memory.jdbc.JdbcChatMemoryRepository;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.ai.assistant.convert.AiSceneConvert;
import com.drstrong.ai.assistant.core.graph.GraphFactory;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.gateway.RecommendGateway;
import com.drstrong.ai.assistant.mapper.AiSceneConfigMapper;
import com.drstrong.ai.assistant.mapper.AiSceneMapper;
import com.drstrong.ai.assistant.mapper.query.AiSceneQuery;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.enums.BizTypeEnum;
import com.drstrong.ai.assistant.model.enums.SceneStateEnum;
import com.drstrong.ai.assistant.model.request.AiSceneCloseRequest;
import com.drstrong.ai.assistant.model.request.AiSceneEnableRequest;
import com.drstrong.ai.assistant.model.request.AiSceneListRequest;
import com.drstrong.ai.assistant.model.request.AiSceneSaveRequest;
import com.drstrong.ai.assistant.model.request.ProactiveServiceRequest;
import com.drstrong.ai.assistant.model.request.SceneInfoRequest;
import com.drstrong.ai.assistant.model.response.AiSceneResponse;
import com.drstrong.ai.assistant.pojo.DO.AiSceneConfigDO;
import com.drstrong.ai.assistant.pojo.DO.AiSceneDO;
import com.drstrong.ai.assistant.service.AiSceneService;
import com.drstrong.ai.assistant.service.ChatService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 医患场景service impl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:08 2025/7/3
 * @description ：医患场景service impl
 */
@Service
@Slf4j
public class AiSceneServiceImpl extends ServiceImpl<AiSceneMapper, AiSceneDO> implements AiSceneService {

    @Resource
    private AiSceneMapper aiSceneMapper;

    @Resource
    private AiSceneConfigMapper aiSceneConfigMapper;

    @Resource
    private JdbcChatMemoryRepository chatMemoryRepository;

    @Resource
    private ChatService chatService;

    @Resource
    private RecommendGateway recommendGateway;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiSceneResponse saveAiScene(AiSceneSaveRequest saveRequest) {
        if (Objects.nonNull(saveRequest.getSceneState()) && !SceneStateEnum.whetherInitState(saveRequest.getSceneState())) {
            log.warn("场景保存失败，场景状态错误,saveRequest:{}", JSONObject.toJSONString(saveRequest));
            throw new RuntimeException("场景状态错误");
        }
        //查询当前是否处于该场景，如果属于该场景，则关闭再注册，实现延期的目的
        AiSceneDO existAiScene = aiSceneMapper.queryScene(AiSceneConvert.INSTANCE.convertReqToQuery(saveRequest));
        if (Objects.nonNull(existAiScene)) {
            existAiScene.setSceneEndTime(new Date());
            existAiScene.setSceneState(SceneStateEnum.END.getState());
            aiSceneMapper.updateById(existAiScene);
        }
        Date startDate = new Date();
        AiSceneDO aiSceneDO = AiSceneConvert.INSTANCE.convertReqToDo(saveRequest).setSceneStartTime(startDate);
        AiSceneConfigDO aiSceneConfigDO = aiSceneConfigMapper.getBySceneCode(aiSceneDO.getSceneCode());
        Optional.ofNullable(aiSceneConfigDO).map(AiSceneConfigDO::getSceneValidityType).orElseThrow(() -> new RuntimeException("场景配置不存在"));
        aiSceneDO.calculateEndTime(aiSceneConfigDO.getSceneValidityType(), aiSceneConfigDO.getSceneValidity());
        Chat chat = new Chat().setChatId(UUID.randomUUID().toString())
                .setDoctorUcUserId(saveRequest.getDoctorUserId())
                .setPatientUcUserId(saveRequest.getPatientUserId());
        String serviceWay = GraphFactory.getGraphByBizType(BizTypeEnum.REMARK_INTENTION_SERVICE.getBizType())
                .invoke(Map.of(GraphParamConstant.REQUEST_PARAM, chat))
                .map(item -> (Flux<ChatResponse>) item.data().get(GraphParamConstant.RESPONSE_PARAM))
                .map(chatResposeFlux -> chatResposeFlux.map(item -> item.getResult().getOutput().getText()))
                .map(stringFlux -> stringFlux.reduce((s1, s2) -> s1 + "" + s2).block()).orElse("全部服务");
        aiSceneDO.setSceneState(Objects.nonNull(saveRequest.getSceneState()) ? saveRequest.getSceneState() : SceneStateEnum.ENABLE.getState());
        aiSceneDO.setServiceWay(serviceWay);
        aiSceneDO.setCreatedBy(0L);
        aiSceneDO.setCreatedAt(new Date());
        aiSceneDO.setChangedBy(0L);
        aiSceneDO.setChangedAt(new Date());
        aiSceneMapper.insert(aiSceneDO);
        return AiSceneConvert.INSTANCE.convertDoToRes(aiSceneDO);
    }

    @Override
    public List<AiSceneResponse> listAiScene(AiSceneListRequest listRequest) {
        List<AiSceneDO> aiSceneDOS = aiSceneMapper.querySceneList(AiSceneConvert.INSTANCE.convertReqToQuery(listRequest));
        return AiSceneConvert.INSTANCE.convertDoToRes(aiSceneDOS);
    }

    @Override
    public Boolean closeAiScene(AiSceneCloseRequest closeRequest) {
        log.info("关闭智能体场景入参：{}", JSONObject.toJSONString(closeRequest));
        AiSceneQuery aiSceneQuery = AiSceneConvert.INSTANCE.convertReqToQuery(closeRequest);
        aiSceneQuery.setNotSceneState(SceneStateEnum.END.getState());
        List<AiSceneDO> aiSceneDOS = aiSceneMapper.querySceneList(aiSceneQuery);
        if (CollUtil.isEmpty(aiSceneDOS)) {
            return Boolean.FALSE;
        }
        aiSceneDOS.forEach(aiSceneDO -> {
            aiSceneDO.setSceneEndTime(new Date());
            aiSceneDO.setSceneState(SceneStateEnum.END.getState());
        });
        this.updateBatchById(aiSceneDOS);
        //关闭业务场景后，需要把AI的会话记录清除，防止下次开启场景时，上下文
        List<String> groupIds = aiSceneDOS.stream()
                .map(AiSceneDO::getSceneInfo)
                .map(item -> JSONUtil.toBean(item, SceneInfoRequest.class))
                .map(SceneInfoRequest::getGroupId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        CompletableFuture.runAsync(() -> groupIds.forEach(groupId -> chatMemoryRepository.deleteByConversationId(groupId)));
        // 异步调用主动触达工作流，拿到返回结果
        CompletableFuture.runAsync(() -> this.triggerProactiveDecision(aiSceneDOS.get(0).getPatientUserId(), aiSceneDOS.get(0).getDoctorUserId()));
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean enableAiScene(AiSceneEnableRequest request) {
        List<AiSceneDO> aiSceneDOS = aiSceneMapper.querySceneList(AiSceneConvert.INSTANCE.convertReqToQuery(request));
        if (CollUtil.isEmpty(aiSceneDOS)) {
            return Boolean.FALSE;
        }
        for (AiSceneDO item : aiSceneDOS) {
            if (!SceneStateEnum.whetherInitState(item.getSceneState())) {
                continue;
            }
            item.setSceneState(SceneStateEnum.ENABLE.getState());
        }
        this.updateBatchById(aiSceneDOS);
        return Boolean.TRUE;
    }

    @Override
    public void inProgressAiScene(String sceneCode, Long patientUserId, Long doctorUserId) {
        // 检验是否已有进行中场景
        AiSceneQuery aiSceneQuery = new AiSceneQuery();
        aiSceneQuery.setSceneState(SceneStateEnum.IN_PROGRESS.getState());
        aiSceneQuery.setPatientUserId(patientUserId);
        aiSceneQuery.setDoctorUserId(doctorUserId);
        List<AiSceneDO> inProgressScene = aiSceneMapper.querySceneList(aiSceneQuery);
        if (CollUtil.isNotEmpty(inProgressScene)) {
            log.warn("存在进行中场景，无法继续进行场景,sceneCode:{},patientUserId:{},doctorUserId:{}", sceneCode, patientUserId, doctorUserId);
            throw new RuntimeException("存在进行中场景");
        }
        // 查询该场景是否启用
        aiSceneQuery.setSceneState(SceneStateEnum.ENABLE.getState());
        aiSceneQuery.setSceneCode(sceneCode);
        List<AiSceneDO> enableScene = aiSceneMapper.querySceneList(aiSceneQuery);
        if (CollUtil.isEmpty(enableScene)) {
            log.warn("未查询到启用的场景，sceneCode:{},patientUserId:{},doctorUserId:{}", sceneCode, patientUserId, doctorUserId);
            throw new RuntimeException("未查询到启用的场景");
        }
        // 更新场景为进行中
        AiSceneDO aiSceneDO = enableScene.get(0);
        aiSceneDO.setSceneStartTime(new Date());
        aiSceneDO.setSceneState(SceneStateEnum.IN_PROGRESS.getState());
        this.updateById(aiSceneDO);
    }


    private void triggerProactiveDecision(Long patientUserId, Long doctorUserId) {
        // 检验是否已有进行中场景
        AiSceneQuery aiSceneQuery = new AiSceneQuery();
        aiSceneQuery.setSceneState(SceneStateEnum.ENABLE.getState());
        aiSceneQuery.setPatientUserId(patientUserId);
        aiSceneQuery.setDoctorUserId(doctorUserId);
        List<AiSceneDO> enableScene = aiSceneMapper.querySceneList(aiSceneQuery);
        if (CollUtil.isEmpty(enableScene)) {
            log.info("不存在启用的场景，query:{}", JSONObject.toJSONString(aiSceneQuery));
            return;
        }
        String result;
        if (enableScene.size() == 1) {
            // 只有一个场景，就返回当前场景
            result = enableScene.get(0).getSceneCode();
        } else {
            // 多个场景，则调用主动决策工作流
            Chat chat = new Chat().setDoctorUcUserId(doctorUserId).setPatientUcUserId(patientUserId).setBizType(BizTypeEnum.PROACTIVE_DECISION_MAKER.getBizType());
            try {
                result = chatService.call(chat);
            } catch (Exception e) {
                log.error("调用主动决策工作流异常，patientUserId:{},doctorUserId:{}", patientUserId, doctorUserId, e);
                // 出现异常，则取最先注册的场景返回，防止工作流调用失败，影响业务
                result = enableScene.stream().min(Comparator.comparing(AiSceneDO::getId)).map(AiSceneDO::getSceneCode).orElse("");
            }
        }
        if (StrUtil.isBlank(result)) {
            log.info("场景code不存在，patientUserId:{},doctorUserId:{},result:{}", patientUserId, doctorUserId, result);
            return;
        }
        log.info("触发主动决策结果，patientUserId:{},doctorUserId:{},result:{}", patientUserId, doctorUserId, result);
        ProactiveServiceRequest request = new ProactiveServiceRequest();
        request.setUcPatientId(patientUserId);
        request.setUcDoctorId(doctorUserId);
        request.setSceneCode(result);
        recommendGateway.aiPostAgentService(request);
    }

}
