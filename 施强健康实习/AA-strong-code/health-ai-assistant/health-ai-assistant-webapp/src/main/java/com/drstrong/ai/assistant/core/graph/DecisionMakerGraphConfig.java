package com.drstrong.ai.assistant.core.graph;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.graph.GraphRepresentation;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * @Author: zsy
 * @Date: 2025/10/15 11:04
 * @description ：决策工作流
 */
@Configuration
@Slf4j
public class DecisionMakerGraphConfig {

    @Bean(GraphConstant.DECISION_MAKER_GRAPH)
    public StateGraph decisionMakerGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            // 统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            // 模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PROHIBITED_WORDS, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.ENABLE_AI_SCENE, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.IN_PROGRESS_AI_SCENE, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.AI_SCENE_DESCRIPTION, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.IM_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.DECISION_EXECUTION_WORKFLOW, new ReplaceStrategy());

            // 节点相关参数
            state.registerKeyAndStrategy(NodeConstant.ANSWER_PROTECT_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.ANSWER_PROTECT_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_ENABLE_OR_IN_PROGRESS_AI_SCENE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_AI_SCENE_DESCRIPTION_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_IM_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_PATIENT_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.BUSINESS_WORKFLOW_PROCESSING_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.ENABLE_SCENE_DECISION_JUDGE_NODE, new ReplaceStrategy());

            // edge相关参数
            state.registerKeyAndStrategy(EdgeConstant.ANSWER_PROTECT_JUDGE_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.IN_PROGRESS_JUDGE_EDGE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.DECISION_MAKER_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.ANSWER_PROTECT_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.ANSWER_PROTECT_JUDGE_NODE)))
                .addNode(NodeConstant.ANSWER_PROTECT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.ANSWER_PROTECT_NODE)))
                .addNode(NodeConstant.QUERY_ENABLE_OR_IN_PROGRESS_AI_SCENE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_ENABLE_OR_IN_PROGRESS_AI_SCENE_NODE)))
                .addNode(NodeConstant.QUERY_AI_SCENE_DESCRIPTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_AI_SCENE_DESCRIPTION_NODE)))
                .addNode(NodeConstant.QUERY_IM_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_IM_NODE)))
                .addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))
                .addNode(NodeConstant.BUSINESS_WORKFLOW_PROCESSING_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.BUSINESS_WORKFLOW_PROCESSING_NODE)))
                .addNode(NodeConstant.ENABLE_SCENE_DECISION_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.ENABLE_SCENE_DECISION_JUDGE_NODE)))
                .addEdge(StateGraph.START, NodeConstant.ANSWER_PROTECT_JUDGE_NODE)
                .addConditionalEdges(NodeConstant.ANSWER_PROTECT_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.ANSWER_PROTECT_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.ANSWER_PROTECT_NODE,
                                GraphResultConstant.NO, NodeConstant.QUERY_ENABLE_OR_IN_PROGRESS_AI_SCENE_NODE))
                .addConditionalEdges(NodeConstant.QUERY_ENABLE_OR_IN_PROGRESS_AI_SCENE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.IN_PROGRESS_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.BUSINESS_WORKFLOW_PROCESSING_NODE,
                                GraphResultConstant.NO, NodeConstant.QUERY_AI_SCENE_DESCRIPTION_NODE))
                .addEdge(NodeConstant.QUERY_AI_SCENE_DESCRIPTION_NODE, NodeConstant.QUERY_IM_NODE)
                .addEdge(NodeConstant.QUERY_IM_NODE, NodeConstant.QUERY_PATIENT_NODE)
                .addEdge(NodeConstant.QUERY_PATIENT_NODE, NodeConstant.ENABLE_SCENE_DECISION_JUDGE_NODE)
                .addEdge(NodeConstant.ENABLE_SCENE_DECISION_JUDGE_NODE, NodeConstant.BUSINESS_WORKFLOW_PROCESSING_NODE)
                .addEdge(NodeConstant.BUSINESS_WORKFLOW_PROCESSING_NODE, StateGraph.END)
                .addEdge(NodeConstant.ANSWER_PROTECT_NODE, StateGraph.END);

        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.DECISION_MAKER_GRAPH);
        log.info("==== " + GraphConstant.DECISION_MAKER_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }

}
