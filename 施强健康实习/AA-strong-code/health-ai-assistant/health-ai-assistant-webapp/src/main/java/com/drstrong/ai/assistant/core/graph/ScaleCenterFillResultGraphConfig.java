package com.drstrong.ai.assistant.core.graph;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.graph.GraphRepresentation;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.drstrong.ai.assistant.model.constants.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/11/22 14:42
 * @ClassName: ScaleCenterFillResultGraphConfig
 * @Description : 量表测评填写结果graph
 */
@Configuration
@Slf4j
public class ScaleCenterFillResultGraphConfig {

    @Bean(GraphConstant.SCALE_CENTER_FILL_RESULT_GRAPH)
    public StateGraph remarkIntentionGraph() throws Exception {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.SCALE_FILL_RESULT, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.MEDICINE_INFO, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.NEED_DRUG_RECOMMEND, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.MEDICINE_KNOWLEDGE_PARAM, new ReplaceStrategy());
            // 节点相关参数
            state.registerKeyAndStrategy(NodeConstant.QUERY_SCALE_RESULT_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.RAG_CHUNKS_MEDICINE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.SCALE_FILL_RESULT_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.DRUG_RECOMMEND_JUDGE_NODE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.SCALE_CENTER_FILL_RESULT_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.QUERY_SCALE_RESULT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_SCALE_RESULT_NODE)))
                .addNode(NodeConstant.DRUG_RECOMMEND_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.DRUG_RECOMMEND_JUDGE_NODE)))
                .addNode(NodeConstant.RAG_CHUNKS_MEDICINE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.RAG_CHUNKS_MEDICINE_NODE)))
                .addNode(NodeConstant.SCALE_FILL_RESULT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SCALE_FILL_RESULT_NODE)))
                .addEdge(StateGraph.START, NodeConstant.QUERY_SCALE_RESULT_NODE)
                .addEdge(NodeConstant.QUERY_SCALE_RESULT_NODE, NodeConstant.DRUG_RECOMMEND_JUDGE_NODE)
                // 判断是否要走RAG知识库
                .addConditionalEdges(NodeConstant.DRUG_RECOMMEND_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.DRUG_RECOMMEND_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.NEED_MEDICINE_QUERY, NodeConstant.RAG_CHUNKS_MEDICINE_NODE,  // 需要查询药品知识库
                                GraphResultConstant.SKIP_MEDICINE_QUERY, NodeConstant.SCALE_FILL_RESULT_NODE))   // 跳过药品知识库查询
                .addEdge(NodeConstant.RAG_CHUNKS_MEDICINE_NODE, NodeConstant.SCALE_FILL_RESULT_NODE)
                .addEdge(NodeConstant.SCALE_FILL_RESULT_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.SCALE_CENTER_FILL_RESULT_GRAPH);
        log.info("==== " + GraphConstant.SCALE_CENTER_FILL_RESULT_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
