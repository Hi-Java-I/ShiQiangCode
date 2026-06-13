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
import org.checkerframework.checker.units.qual.A;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.w3c.dom.Node;

import java.util.Map;

/**
 * @author chuangyin
 * @date 2025/10/22 16:30
 * @description 私聊工作流
 */
@Configuration
@Slf4j
public class PatientPrivateChatWorkflowGraphConfig {
    @Bean(GraphConstant.PATIENT_PRIVATE_CHAT_WORKFLOW_GRAPH)
    public StateGraph patientPrivateChatWorkflowGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            // 统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());

            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PRESCRIPTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.CURE_RESERVE_DETAIL,new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_BASE, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RULES_MEDICINE,new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_REWRITE_PARAM,new ReplaceStrategy());
            // todo 节点相关参数
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_DOCTOR_QUESTION_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_QUESTION_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_RAG_REWRITE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_RAG_CHUNKS_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_INTENT_RECOGNITION_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_QUESTION_FORECAST_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_RAG_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_CUSTOMER_SERVICE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_CONTINUED_PRESCRIPTION_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_CONSULTATION_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_MODIFY_DATE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_MEDICINE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_PATIENT_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.RULES_MEDICINE_JUDGE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.PATIENT_PRIVATE_SUPPLEMENT_MEDICAL_NODE,new ReplaceStrategy());

            state.registerKeyAndStrategy(EdgeConstant.PATIENT_PRIVATE_QUESTION_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.PATIENT_PRIVATE_RAG_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.PATIENT_INTENTION_EDGE,new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.PATIENT_PRIVATE_SUPPLEMENT_MEDICAL_EDGE,new ReplaceStrategy());
            return state;
        };
        StateGraph graph = new StateGraph(GraphConstant.PATIENT_PRIVATE_CHAT_WORKFLOW_GRAPH_NAME,stateFactory);
        graph.addNode(NodeConstant.PATIENT_PRIVATE_DOCTOR_QUESTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_DOCTOR_QUESTION_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_QUESTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_QUESTION_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_RAG_CHUNKS_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_RAG_CHUNKS_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_RAG_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_RAG_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_RAG_REWRITE_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_RAG_REWRITE_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_CUSTOMER_SERVICE_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_CUSTOMER_SERVICE_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_QUESTION_FORECAST_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_QUESTION_FORECAST_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_CONTINUED_PRESCRIPTION_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_CONTINUED_PRESCRIPTION_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_INTENT_RECOGNITION_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_INTENT_RECOGNITION_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_MODIFY_DATE_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_MODIFY_DATE_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_CONSULTATION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_CONSULTATION_NODE)))
                .addNode(NodeConstant.REMINDER_MEDICINE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_MEDICINE_NODE)))
                .addNode(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE)))
                .addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))
                .addNode(NodeConstant.RULES_MEDICINE_JUDGE_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.RULES_MEDICINE_JUDGE_NODE)))
                .addNode(NodeConstant.PATIENT_PRIVATE_SUPPLEMENT_MEDICAL_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.PATIENT_PRIVATE_SUPPLEMENT_MEDICAL_NODE)))
                .addEdge(StateGraph.START, NodeConstant.REMINDER_MEDICINE_NODE)
                .addEdge( NodeConstant.REMINDER_MEDICINE_NODE, NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE)
                .addEdge( NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE, NodeConstant.QUERY_PATIENT_NODE)
                //私聊一定走RAG
                .addEdge( NodeConstant.QUERY_PATIENT_NODE, NodeConstant.PATIENT_PRIVATE_RAG_REWRITE_NODE)
/*                .addConditionalEdges(NodeConstant.PATIENT_PRIVATE_RAG_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.PATIENT_PRIVATE_RAG_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.PATIENT_PRIVATE_RAG_REWRITE_NODE,
                                GraphResultConstant.NO, NodeConstant.PATIENT_PRIVATE_QUESTION_NODE))*/
                .addEdge(NodeConstant.PATIENT_PRIVATE_RAG_REWRITE_NODE,NodeConstant.PATIENT_PRIVATE_RAG_CHUNKS_NODE)
                .addEdge(NodeConstant.PATIENT_PRIVATE_RAG_CHUNKS_NODE,NodeConstant.PATIENT_PRIVATE_QUESTION_NODE)
                .addConditionalEdges(NodeConstant.PATIENT_PRIVATE_QUESTION_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.PATIENT_PRIVATE_QUESTION_EDGE)),
                        Map.of(GraphResultConstant.QUESTION_JUDGE_UNDEFINED, NodeConstant.PATIENT_PRIVATE_QUESTION_FORECAST_NODE,
                                GraphResultConstant.QUESTION_JUDGE_EXPLICIT, NodeConstant.PATIENT_PRIVATE_SUPPLEMENT_MEDICAL_NODE,
                                GraphResultConstant.INTENTION_CUSTOMER_SERVICE, NodeConstant.PATIENT_PRIVATE_CUSTOMER_SERVICE_NODE))
                .addConditionalEdges(NodeConstant.PATIENT_PRIVATE_SUPPLEMENT_MEDICAL_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.PATIENT_PRIVATE_SUPPLEMENT_MEDICAL_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_NODE,
                                GraphResultConstant.NO, NodeConstant.PATIENT_PRIVATE_DOCTOR_QUESTION_NODE))
                .addConditionalEdges(NodeConstant.PATIENT_PRIVATE_DOCTOR_QUESTION_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.PATIENT_PRIVATE_DOCTOR_QUESTION_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.PATIENT_PRIVATE_CUSTOMER_SERVICE_NODE,
                                GraphResultConstant.NO, NodeConstant.PATIENT_PRIVATE_INTENT_RECOGNITION_NODE))
                .addConditionalEdges(NodeConstant.PATIENT_PRIVATE_INTENT_RECOGNITION_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.PATIENT_INTENTION_EDGE)),
                        Map.of(GraphResultConstant.CONSULTATION_DOCTOR, NodeConstant.PATIENT_PRIVATE_CONSULTATION_NODE,
                                GraphResultConstant.MODIFIED_DATE, NodeConstant.PATIENT_PRIVATE_MODIFY_DATE_NODE,
                                GraphResultConstant.CONTINUED_PRESCRIPTION, NodeConstant.RULES_MEDICINE_JUDGE_NODE))
                //药品是否在规则内，续方/三方小结和问诊链接
                .addConditionalEdges(NodeConstant.RULES_MEDICINE_JUDGE_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_RULES_MEDICINE_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.PATIENT_PRIVATE_CONTINUED_PRESCRIPTION_NODE,
                                GraphResultConstant.NO, NodeConstant.PATIENT_PRIVATE_CONSULTATION_NODE))
                .addEdge(NodeConstant.PATIENT_PRIVATE_CUSTOMER_SERVICE_NODE,StateGraph.END)
                .addEdge(NodeConstant.PATIENT_PRIVATE_QUESTION_FORECAST_NODE,StateGraph.END)
                .addEdge(NodeConstant.PATIENT_PRIVATE_CONSULTATION_NODE,StateGraph.END)
                .addEdge(NodeConstant.PATIENT_PRIVATE_MODIFY_DATE_NODE,StateGraph.END)
                .addEdge(NodeConstant.PATIENT_PRIVATE_CONTINUED_PRESCRIPTION_NODE,StateGraph.END)
                .addEdge(NodeConstant.PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_NODE,StateGraph.END);


        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.PATIENT_PRIVATE_CHAT_WORKFLOW_GRAPH);
        log.info("==== " + GraphConstant.PATIENT_PRIVATE_CHAT_WORKFLOW_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
