package com.drstrong.ai.assistant.core.graph;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.graph.GraphRepresentation;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.drstrong.ai.assistant.model.constants.GraphConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * @Author: zsy
 * @Date: 2025/11/21 14:04
 * @description ：知识库chunk召回
 */
@Configuration
@Slf4j
public class FollowUpChunksAdbGraphConfig {

    @Bean(GraphConstant.FOLLOW_UP_CHUNKS_ADB_MODEL_GRAPH)
    public StateGraph ragChunkAdbGraph() throws Exception {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());
            //节点相关参数
            state.registerKeyAndStrategy(NodeConstant.FOLLOW_UP_RAG_CHUNKS_NODE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.FOLLOW_UP_CHUNKS_ADB_MODEL_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.FOLLOW_UP_RAG_CHUNKS_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.FOLLOW_UP_RAG_CHUNKS_NODE)))
                .addEdge(StateGraph.START, NodeConstant.FOLLOW_UP_RAG_CHUNKS_NODE)
                .addEdge(NodeConstant.FOLLOW_UP_RAG_CHUNKS_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID, GraphConstant.FOLLOW_UP_CHUNKS_ADB_MODEL_GRAPH);
        log.info("==== " + GraphConstant.FOLLOW_UP_CHUNKS_ADB_MODEL_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
