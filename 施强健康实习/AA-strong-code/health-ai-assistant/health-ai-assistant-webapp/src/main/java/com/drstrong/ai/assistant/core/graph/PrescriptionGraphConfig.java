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
import com.drstrong.ai.assistant.model.constants.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * 处方工作流
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:50 2025/7/3
 * @description ：处方工作流
 */
@Configuration
@Slf4j
public class PrescriptionGraphConfig {

    @Bean(GraphConstant.PRESCRIPTION_GRAPH)
    public StateGraph prescriptionGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            //统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            //模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PRESCRIPTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_REWRITE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PROHIBITED_WORDS, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_BASE, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.LABEL_RESULT, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.SHOW_BUY_TAG, new ReplaceStrategy());
            //节点相关参数
            state.registerKeyAndStrategy(NodeConstant.QUESTION_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PRESCRIPTION_PAY_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PRESCRIPTION_PAY_INTENTION_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PRESCRIPTION_UN_PAY_INTENTION_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUESTION_FORECAST_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.AFTER_SALE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.MEDICINE_CONSULT_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUESTION_REWRITE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.SHOPPING_GUIDE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.CUSTOMER_SERVICE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.ANSWER_PROTECT_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_REWRITE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.ANSWER_PROTECT_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.ANSWER_PROTECT_NODE, new ReplaceStrategy());
            //edge相关参数
            state.registerKeyAndStrategy(EdgeConstant.PRESCRIPTION_PAY_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.RAG_JUDGE_EDGE, new ReplaceStrategy());

            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.PRESCRIPTION_GRAPH_NAME,stateFactory);
        graph.addNode(NodeConstant.QUESTION_FORECAST_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUESTION_FORECAST_NODE)))
                .addNode(NodeConstant.AFTER_SALE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.AFTER_SALE_NODE)))
                .addNode(NodeConstant.MEDICINE_CONSULT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.MEDICINE_CONSULT_NODE)))
                .addNode(NodeConstant.CUSTOMER_SERVICE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.CUSTOMER_SERVICE_NODE)))
                .addNode(NodeConstant.SHOPPING_GUIDE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SHOPPING_GUIDE_NODE)))
                .addNode(NodeConstant.ANSWER_PROTECT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.ANSWER_PROTECT_NODE)))
                .addNode(NodeConstant.ANSWER_PROTECT_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.ANSWER_PROTECT_JUDGE_NODE)))
                .addNode(NodeConstant.PRESCRIPTION_PAY_INTENTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PRESCRIPTION_PAY_INTENTION_NODE)))
                .addNode(NodeConstant.PRESCRIPTION_UN_PAY_INTENTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PRESCRIPTION_UN_PAY_INTENTION_NODE)))
                .addNode(NodeConstant.QUESTION_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUESTION_JUDGE_NODE)))
                .addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))
                .addNode(NodeConstant.QUERY_PRESCRIPTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PRESCRIPTION_NODE)))
                .addNode(NodeConstant.RAG_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.RAG_JUDGE_NODE)))
                .addNode(NodeConstant.PRESCRIPTION_PAY_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PRESCRIPTION_PAY_NODE)))
                .addNode(NodeConstant.RAG_CHUNKS_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.RAG_CHUNKS_NODE)))
                .addNode(NodeConstant.QUESTION_REWRITE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUESTION_REWRITE_NODE)))
                .addEdge(StateGraph.START, NodeConstant.ANSWER_PROTECT_JUDGE_NODE)
                .addConditionalEdges(NodeConstant.ANSWER_PROTECT_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.ANSWER_PROTECT_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.ANSWER_PROTECT_NODE,
                                GraphResultConstant.NO, NodeConstant.QUERY_PRESCRIPTION_NODE))
                .addEdge(NodeConstant.QUERY_PRESCRIPTION_NODE, NodeConstant.QUESTION_JUDGE_NODE)
                .addConditionalEdges(NodeConstant.QUESTION_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.QUESTION_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.QUESTION_JUDGE_UNDEFINED, NodeConstant.QUESTION_FORECAST_NODE,
                                GraphResultConstant.QUESTION_JUDGE_EXPLICIT, NodeConstant.QUERY_PATIENT_NODE))
                .addEdge( NodeConstant.QUERY_PATIENT_NODE, NodeConstant.RAG_JUDGE_NODE)
                .addConditionalEdges(NodeConstant.RAG_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.RAG_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.QUESTION_REWRITE_NODE,
                                GraphResultConstant.NO, NodeConstant.PRESCRIPTION_PAY_NODE))
                .addEdge(NodeConstant.QUESTION_REWRITE_NODE, NodeConstant.RAG_CHUNKS_NODE)
                .addEdge(NodeConstant.RAG_CHUNKS_NODE, NodeConstant.PRESCRIPTION_PAY_NODE)
                .addConditionalEdges(NodeConstant.PRESCRIPTION_PAY_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.PRESCRIPTION_PAY_EDGE)),
                        Map.of(GraphResultConstant.PRESCRIPTION_PAY, NodeConstant.PRESCRIPTION_PAY_INTENTION_NODE,
                                GraphResultConstant.PRESCRIPTION_UN_PAY, NodeConstant.PRESCRIPTION_UN_PAY_INTENTION_NODE))
                .addConditionalEdges(NodeConstant.PRESCRIPTION_PAY_INTENTION_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.PRESCRIPTION_PAY_INTENTION_EDGE)),
                        Map.of(GraphResultConstant.INTENTION_AFTER_SALE, NodeConstant.AFTER_SALE_NODE,
                                GraphResultConstant.INTENTION_MEDICINE_CONSULT, NodeConstant.MEDICINE_CONSULT_NODE,
                                GraphResultConstant.INTENTION_CUSTOMER_SERVICE, NodeConstant.CUSTOMER_SERVICE_NODE))
                .addConditionalEdges(NodeConstant.PRESCRIPTION_UN_PAY_INTENTION_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.PRESCRIPTION_UN_PAY_INTENTION_EDGE)),
                        Map.of(GraphResultConstant.INTENTION_SHOPPING_GUIDE, NodeConstant.SHOPPING_GUIDE_NODE,
                                GraphResultConstant.INTENTION_CUSTOMER_SERVICE, NodeConstant.CUSTOMER_SERVICE_NODE,
                                GraphResultConstant.INTENTION_MEDICINE_CONSULT, NodeConstant.MEDICINE_CONSULT_NODE))
                .addEdge(NodeConstant.QUESTION_FORECAST_NODE, StateGraph.END)
                .addEdge(NodeConstant.AFTER_SALE_NODE, StateGraph.END)
                .addEdge(NodeConstant.SHOPPING_GUIDE_NODE, StateGraph.END)
                .addEdge(NodeConstant.MEDICINE_CONSULT_NODE, StateGraph.END)
                .addEdge(NodeConstant.CUSTOMER_SERVICE_NODE, StateGraph.END)
                .addEdge(NodeConstant.ANSWER_PROTECT_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.PRESCRIPTION_GRAPH);
        log.info("==== " + GraphConstant.PRESCRIPTION_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
