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

@Configuration
@Slf4j
public class SupplementMedicalRecordWorkflowGraphConfig {
    @Bean(GraphConstant.SUPPLEMENT_MEDICAL_RECORD_WORKFLOW_GRAPH)
    public StateGraph followUpReminderWorkflowGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            // 统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());

            // 模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.IM_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_REWRITE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_BASE, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.BIND_TAG, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PRESCRIPTION_PARAM, new ReplaceStrategy());
            // 节点相关参数
            // 问题预测节点
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_QUESTION_FORECAST_NODE, new ReplaceStrategy());
            // 转人工节点
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_CUSTOMER_SERVICE_NODE, new ReplaceStrategy());
            // 无关话题节点
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_QUESTION_JUDGE_NODE, new ReplaceStrategy());
            // rag知识库调用
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_RAG_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_QUESTION_REWRITE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_RAG_CHUNKS_NODE, new ReplaceStrategy());
            // 患者信息节点
            state.registerKeyAndStrategy(NodeConstant.QUERY_PATIENT_NODE, new ReplaceStrategy());
            // 处方信息
            state.registerKeyAndStrategy(NodeConstant.REMINDER_MEDICINE_NODE,new ReplaceStrategy());
            // 处方信息节点
            state.registerKeyAndStrategy(NodeConstant.QUERY_PRESCRIPTION_NODE, new ReplaceStrategy());
            // 患者问诊、补充诊疗、续方意图识别节点
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_PATIENT_INTENT_NODE, new ReplaceStrategy());
            // 问诊节点
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_CONSULT_NODE, new ReplaceStrategy());
            // 补充诊疗节点
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_ACTION_NODE, new ReplaceStrategy());
            // 续方节点
            state.registerKeyAndStrategy(NodeConstant.RULES_MEDICINE_JUDGE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_CONSULTATION_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.SUPPLEMENT_CONTINUED_PRESCRIPTION_NODE,new ReplaceStrategy());

            // edge相关参数
            state.registerKeyAndStrategy(EdgeConstant.SUPPLEMENT_QUESTION_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.SUPPLEMENT_RAG_EDGE, new ReplaceStrategy());
            // 患者问诊、补充诊疗、续方意图识别节点
            state.registerKeyAndStrategy(EdgeConstant.SUPPLEMENT_PATIENT_INTENTION_EDGE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.SUPPLEMENT_MEDICAL_RECORD_WORKFLOW_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.SUPPLEMENT_QUESTION_FORECAST_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_QUESTION_FORECAST_NODE)))//问题预测
                .addNode(NodeConstant.SUPPLEMENT_CUSTOMER_SERVICE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_CUSTOMER_SERVICE_NODE)))//转人工
                .addNode(NodeConstant.SUPPLEMENT_QUESTION_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_QUESTION_JUDGE_NODE)))//无关话题
                .addNode(NodeConstant.SUPPLEMENT_RAG_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_RAG_JUDGE_NODE)))//RAG判断
                .addNode(NodeConstant.SUPPLEMENT_QUESTION_REWRITE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_QUESTION_REWRITE_NODE)))//RAG回写
                .addNode(NodeConstant.SUPPLEMENT_RAG_CHUNKS_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_RAG_CHUNKS_NODE)))//RAG文档召回
                .addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))//患者信息查询
                .addNode(NodeConstant.REMINDER_MEDICINE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_MEDICINE_NODE))) //查最近一次药品
                .addNode(NodeConstant.QUERY_PRESCRIPTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PRESCRIPTION_NODE)))//处方信息查询
                .addNode(NodeConstant.SUPPLEMENT_PATIENT_INTENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_PATIENT_INTENT_NODE)))//患者问诊、补充诊疗、续方意图识别
                .addNode(NodeConstant.SUPPLEMENT_CONSULT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_CONSULT_NODE)))//患者问诊
                .addNode(NodeConstant.SUPPLEMENT_ACTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_ACTION_NODE)))//补充诊疗
                .addNode(NodeConstant.RULES_MEDICINE_JUDGE_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.RULES_MEDICINE_JUDGE_NODE)))
                .addNode(NodeConstant.SUPPLEMENT_CONSULTATION_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_CONSULTATION_NODE)))
                .addNode(NodeConstant.SUPPLEMENT_CONTINUED_PRESCRIPTION_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.SUPPLEMENT_CONTINUED_PRESCRIPTION_NODE)))
                //开始
                .addEdge(StateGraph.START, NodeConstant.QUERY_PATIENT_NODE)
                //查询处方、患者信息
                .addEdge(NodeConstant.QUERY_PATIENT_NODE,NodeConstant.REMINDER_MEDICINE_NODE)
                //是否无关，问题预测/转人工/RAG检索
                .addEdge(NodeConstant.REMINDER_MEDICINE_NODE, NodeConstant.SUPPLEMENT_QUESTION_JUDGE_NODE)
                .addConditionalEdges(NodeConstant.SUPPLEMENT_QUESTION_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.SUPPLEMENT_QUESTION_EDGE)),
                        Map.of(GraphResultConstant.QUESTION_JUDGE_UNDEFINED, NodeConstant.SUPPLEMENT_QUESTION_FORECAST_NODE,
                                GraphResultConstant.QUESTION_JUDGE_EXPLICIT, NodeConstant.SUPPLEMENT_RAG_JUDGE_NODE,
                                GraphResultConstant.INTENTION_CUSTOMER_SERVICE, NodeConstant.SUPPLEMENT_CUSTOMER_SERVICE_NODE))
                //RAG检索
                .addConditionalEdges(NodeConstant.SUPPLEMENT_RAG_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.SUPPLEMENT_RAG_EDGE)),
                        Map.of(GraphResultConstant.NO, NodeConstant.SUPPLEMENT_QUESTION_REWRITE_NODE,
                                GraphResultConstant.YES, NodeConstant.SUPPLEMENT_PATIENT_INTENT_NODE))
                .addEdge(NodeConstant.SUPPLEMENT_QUESTION_REWRITE_NODE, NodeConstant.SUPPLEMENT_RAG_CHUNKS_NODE)
                .addEdge(NodeConstant.SUPPLEMENT_RAG_CHUNKS_NODE, NodeConstant.SUPPLEMENT_PATIENT_INTENT_NODE)
                //患者问诊、补充诊疗、续方意图识别节点
                .addConditionalEdges(NodeConstant.SUPPLEMENT_PATIENT_INTENT_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.SUPPLEMENT_PATIENT_INTENTION_EDGE)),
                        Map.of(GraphResultConstant.SUPPLEMENT_CONSULT, NodeConstant.SUPPLEMENT_CONSULT_NODE,
                                GraphResultConstant.SUPPLEMENT_ACTION, NodeConstant.SUPPLEMENT_ACTION_NODE,
                                GraphResultConstant.SUPPLEMENT_PRESCRIPTION, NodeConstant.RULES_MEDICINE_JUDGE_NODE))
                //续方情况，判断是否满足药品状态，满足引导续方，不满足引导问诊
                .addConditionalEdges(NodeConstant.RULES_MEDICINE_JUDGE_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_RULES_MEDICINE_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.SUPPLEMENT_CONTINUED_PRESCRIPTION_NODE,
                                GraphResultConstant.NO, NodeConstant.SUPPLEMENT_CONSULTATION_NODE))

                .addEdge(NodeConstant.SUPPLEMENT_CONTINUED_PRESCRIPTION_NODE,StateGraph.END)
                .addEdge(NodeConstant.SUPPLEMENT_CONSULTATION_NODE,StateGraph.END)
                .addEdge(NodeConstant.SUPPLEMENT_QUESTION_FORECAST_NODE,StateGraph.END)
                .addEdge(NodeConstant.SUPPLEMENT_CUSTOMER_SERVICE_NODE,StateGraph.END)
                .addEdge(NodeConstant.SUPPLEMENT_CONSULT_NODE,StateGraph.END)
                .addEdge(NodeConstant.SUPPLEMENT_ACTION_NODE,StateGraph.END)
        ;

        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.SUPPLEMENT_MEDICAL_RECORD_WORKFLOW_GRAPH);
        log.info("==== " + GraphConstant.SUPPLEMENT_MEDICAL_RECORD_WORKFLOW_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
