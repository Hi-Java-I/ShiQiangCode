package com.drstrong.ai.assistant.core.graph;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.graph.GraphRepresentation;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 知识库chunk召回，底层基于adb，graph配置
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:42 2025/7/10
 * @description ：知识库chunk召回，底层基于adb，graph配置
 */
@Configuration
@Slf4j
public class RagChunksAbdGraphConfig {

    @Bean(GraphConstant.RGA_CHUNK_ADB_GRAPH)
    public StateGraph ragChunkAdbGraph() throws Exception {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());
            //节点相关参数
            state.registerKeyAndStrategy(NodeConstant.RAG_CHUNKS_NODE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.RGA_CHUNK_ADB_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.RAG_CHUNKS_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.RAG_CHUNKS_NODE)))
                .addEdge(StateGraph.START, NodeConstant.RAG_CHUNKS_NODE)
                .addEdge(NodeConstant.RAG_CHUNKS_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.RGA_CHUNK_ADB_GRAPH);
        log.info("==== " + GraphConstant.RGA_CHUNK_ADB_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
