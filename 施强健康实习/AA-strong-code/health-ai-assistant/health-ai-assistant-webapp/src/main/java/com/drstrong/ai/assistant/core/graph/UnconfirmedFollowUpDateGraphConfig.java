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
 * @description ：复诊日期未确认工作流
 */
@Configuration
@Slf4j
public class UnconfirmedFollowUpDateGraphConfig {

    @Bean(GraphConstant.UNCONFIRMED_FOLLOW_UP_DATE_GRAPH)
    public StateGraph followUpReminderGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            // 统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());
            // 模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.IM_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.CURE_RESERVE_DETAIL, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PRESCRIPTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_REWRITE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_BASE, new ReplaceStrategy());

            // 节点相关参数
            state.registerKeyAndStrategy(NodeConstant.UNCONFIRMED_QUESTION_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.RAG_CHUNKS_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.UNCONFIRMED_QUESTION_FORECAST_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.UNCONFIRMED_RAG_CHUNKS_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.UNCONFIRMED_CUSTOMER_SERVICE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_PATIENT_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_PRESCRIPTION_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUESTION_REWRITE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.UNCONFIRMED_RAG_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.UNCONFIRMED_INTENTION_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.UNCONFIRMED_NO_FOLLOW_UP_NEEDED_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.UNCONFIRMED_QUESTION_REWRITE_NODE, new ReplaceStrategy());

            // edge相关参数
            state.registerKeyAndStrategy(EdgeConstant.UNCONFIRMED_QUESTION_JUDGE_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.UNCONFIRMED_RAG_JUDGE_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.UNCONFIRMED_INTENTION_JUDGE_EDGE, new ReplaceStrategy());
            return state;
        };
        StateGraph graph = new StateGraph(GraphConstant.UNCONFIRMED_FOLLOW_UP_DATE_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE)))
                .addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))
                .addNode(NodeConstant.UNCONFIRMED_QUESTION_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.UNCONFIRMED_QUESTION_JUDGE_NODE)))
                .addNode(NodeConstant.QUESTION_REWRITE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUESTION_REWRITE_NODE)))
                .addNode(NodeConstant.RAG_CHUNKS_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.RAG_CHUNKS_NODE)))
                .addNode(NodeConstant.UNCONFIRMED_RAG_CHUNKS_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.UNCONFIRMED_RAG_CHUNKS_NODE)))
                .addNode(NodeConstant.UNCONFIRMED_RAG_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.UNCONFIRMED_RAG_JUDGE_NODE)))
                .addNode(NodeConstant.UNCONFIRMED_QUESTION_REWRITE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.UNCONFIRMED_QUESTION_REWRITE_NODE)))
                .addNode(NodeConstant.UNCONFIRMED_INTENTION_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.UNCONFIRMED_INTENTION_JUDGE_NODE)))
                .addNode(NodeConstant.UNCONFIRMED_NO_FOLLOW_UP_NEEDED_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.UNCONFIRMED_NO_FOLLOW_UP_NEEDED_JUDGE_NODE)))
                .addNode(NodeConstant.UNCONFIRMED_QUESTION_FORECAST_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.UNCONFIRMED_QUESTION_FORECAST_NODE)))
                .addNode(NodeConstant.GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE)))
                .addNode(NodeConstant.UNCONFIRMED_CUSTOMER_SERVICE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.UNCONFIRMED_CUSTOMER_SERVICE_NODE)))
                .addNode(NodeConstant.QUERY_PRESCRIPTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PRESCRIPTION_NODE)))
                .addEdge(StateGraph.START, NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE)
                .addEdge(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE, NodeConstant.QUERY_PATIENT_NODE)
                .addEdge(NodeConstant.QUERY_PATIENT_NODE, NodeConstant.QUERY_PRESCRIPTION_NODE)
                .addEdge(NodeConstant.QUERY_PRESCRIPTION_NODE, NodeConstant.UNCONFIRMED_QUESTION_JUDGE_NODE)
                .addConditionalEdges(NodeConstant.UNCONFIRMED_QUESTION_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.UNCONFIRMED_QUESTION_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.QUESTION_JUDGE_EXPLICIT, NodeConstant.UNCONFIRMED_RAG_JUDGE_NODE,
                                GraphResultConstant.QUESTION_JUDGE_UNDEFINED, NodeConstant.UNCONFIRMED_QUESTION_FORECAST_NODE,
                                GraphResultConstant.INTENTION_CUSTOMER_SERVICE, NodeConstant.UNCONFIRMED_CUSTOMER_SERVICE_NODE))
                .addConditionalEdges(NodeConstant.UNCONFIRMED_RAG_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.UNCONFIRMED_RAG_JUDGE_EDGE))
                        , Map.of(GraphResultConstant.YES, NodeConstant.UNCONFIRMED_INTENTION_JUDGE_NODE,
                                GraphResultConstant.NO, NodeConstant.UNCONFIRMED_QUESTION_REWRITE_NODE))
                .addEdge(NodeConstant.UNCONFIRMED_QUESTION_REWRITE_NODE, NodeConstant.UNCONFIRMED_RAG_CHUNKS_NODE)
                .addEdge(NodeConstant.UNCONFIRMED_RAG_CHUNKS_NODE, NodeConstant.UNCONFIRMED_INTENTION_JUDGE_NODE)
                .addConditionalEdges(NodeConstant.UNCONFIRMED_INTENTION_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.UNCONFIRMED_INTENTION_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.FOLLOW_UP_NOT_REQUIRED, NodeConstant.UNCONFIRMED_NO_FOLLOW_UP_NEEDED_JUDGE_NODE,
                                GraphResultConstant.CONFIRM_FOLLOW_UP_DATE, NodeConstant.GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE))
                .addEdge(NodeConstant.UNCONFIRMED_QUESTION_FORECAST_NODE, StateGraph.END)
                .addEdge(NodeConstant.UNCONFIRMED_CUSTOMER_SERVICE_NODE, StateGraph.END)
                .addEdge(NodeConstant.UNCONFIRMED_NO_FOLLOW_UP_NEEDED_JUDGE_NODE, StateGraph.END)
                .addEdge(NodeConstant.GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.UNCONFIRMED_FOLLOW_UP_DATE_GRAPH);
        log.info("==== " + GraphConstant.UNCONFIRMED_FOLLOW_UP_DATE_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }

}
