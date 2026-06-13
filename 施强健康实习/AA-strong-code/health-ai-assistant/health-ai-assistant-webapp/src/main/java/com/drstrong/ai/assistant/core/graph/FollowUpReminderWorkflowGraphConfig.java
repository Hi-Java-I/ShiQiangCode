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
import org.w3c.dom.Node;

import java.util.Map;

@Configuration
@Slf4j
public class FollowUpReminderWorkflowGraphConfig {
    @Bean(GraphConstant.FOLLOW_UP_REMINDER_WORKFLOW_GRAPH)
    public StateGraph followUpReminderWorkflowGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            // 统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            // todo 模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PRESCRIPTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.CURE_RESERVE_DETAIL,new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_BASE, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RULES_MEDICINE,new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_REWRITE_PARAM,new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.KNOWLEDGE_PARAM,new ReplaceStrategy());
            // todo 节点相关参数
            state.registerKeyAndStrategy(NodeConstant.REMINDER_CUSTOMER_SERVICE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_QUESTION_JUDGE_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_QUESTION_FORECAST_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_MEDICINE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_EFFICACY_JUDGE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_WISH_JUDGE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_COMPLETE_FOLLOW_UP_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_MODIFIED_DATE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_PATIENT_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_CONTINUED_PRESCRIPTION_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_SUMMARY_CONSULTATION_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_GUIDE_FOLLOW_UP_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_GUIDE_EFFICACY_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.RAG_JUDGE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.QUESTION_REWRITE_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.RAG_CHUNKS_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_SUMMARY_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_NO_LONGER_FOLLOW_UP_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.REMINDER_RECOGNIZE_NO_LONGER_FOLLOW_UP_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.TRACK_FOLLOW_UP_NODE,new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.RULES_TRACKING_NODE,new ReplaceStrategy());
            // todo edge相关参数
            state.registerKeyAndStrategy(EdgeConstant.QUESTION_JUDGE_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.RAG_JUDGE_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.REMINDER_EFFICACY_JUDGE_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.REMINDER_WISH_JUDGE_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.REMINDER_RULES_MEDICINE_JUDGE_EDGE, new ReplaceStrategy());
            state.registerKeyAndStrategy(EdgeConstant.REMINDER_NO_LONGER_EDGE,new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.FOLLOW_UP_REMINDER_WORKFLOW_GRAPH_NAME,stateFactory);
        graph.addNode(NodeConstant.REMINDER_QUESTION_FORECAST_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_QUESTION_FORECAST_NODE)))
                .addNode(NodeConstant.REMINDER_CUSTOMER_SERVICE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_CUSTOMER_SERVICE_NODE)))
                .addNode(NodeConstant.REMINDER_MEDICINE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_MEDICINE_NODE)))
                .addNode(NodeConstant.REMINDER_QUESTION_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_QUESTION_JUDGE_NODE)))
                .addNode(NodeConstant.REMINDER_EFFICACY_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_EFFICACY_JUDGE_NODE)))
                .addNode(NodeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_NODE)))
                .addNode(NodeConstant.REMINDER_WISH_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_WISH_JUDGE_NODE)))
                .addNode(NodeConstant.RULES_MEDICINE_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.RULES_MEDICINE_JUDGE_NODE)))
                .addNode(NodeConstant.REMINDER_COMPLETE_FOLLOW_UP_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_COMPLETE_FOLLOW_UP_NODE)))
                .addNode(NodeConstant.REMINDER_MODIFIED_DATE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_MODIFIED_DATE_NODE)))
                .addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))
                .addNode(NodeConstant.REMINDER_CONTINUED_PRESCRIPTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_CONTINUED_PRESCRIPTION_NODE)))
                .addNode(NodeConstant.REMINDER_SUMMARY_CONSULTATION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_SUMMARY_CONSULTATION_NODE)))
                .addNode(NodeConstant.REMINDER_GUIDE_FOLLOW_UP_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_GUIDE_FOLLOW_UP_NODE)))
                .addNode(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE)))
                .addNode(NodeConstant.REMINDER_RAG_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_RAG_JUDGE_NODE)))
                .addNode(NodeConstant.REMINDER_QUESTION_REWRITE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_QUESTION_REWRITE_NODE)))
                .addNode(NodeConstant.REMINDER_RAG_CHUNKS_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_RAG_CHUNKS_NODE)))
                .addNode(NodeConstant.REMINDER_SUMMARY_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_SUMMARY_NODE)))
                .addNode(NodeConstant.REMINDER_REQUIRE_PRESCRIPTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_REQUIRE_PRESCRIPTION_NODE)))
                .addNode(NodeConstant.REMINDER_RECOGNIZE_NO_LONGER_FOLLOW_UP_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_RECOGNIZE_NO_LONGER_FOLLOW_UP_NODE)))
                .addNode(NodeConstant.REMINDER_NO_LONGER_FOLLOW_UP_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_NO_LONGER_FOLLOW_UP_NODE)))
                .addNode(NodeConstant.TRACK_FOLLOW_UP_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.TRACK_FOLLOW_UP_NODE)))
                .addNode(NodeConstant.RULES_TRACKING_NODE,AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.RULES_TRACKING_NODE)))
                .addNode(NodeConstant.REMINDER_GUIDE_EFFICACY_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMINDER_GUIDE_EFFICACY_NODE)))
                .addEdge(StateGraph.START, NodeConstant.REMINDER_MEDICINE_NODE)
                //查询预约单信息，查询患者信息，查询最近一次处方
                .addEdge( NodeConstant.REMINDER_MEDICINE_NODE, NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE)
                .addEdge( NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE, NodeConstant.QUERY_PATIENT_NODE)
                .addEdge( NodeConstant.QUERY_PATIENT_NODE, NodeConstant.REMINDER_QUESTION_JUDGE_NODE)
                //是否无关，问题预测/转人工/RAG检索
                .addConditionalEdges(NodeConstant.REMINDER_QUESTION_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_QUESTION_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.QUESTION_JUDGE_UNDEFINED, NodeConstant.REMINDER_QUESTION_FORECAST_NODE,
                                GraphResultConstant.QUESTION_JUDGE_EXPLICIT, NodeConstant.REMINDER_RAG_JUDGE_NODE,
                                GraphResultConstant.INTENTION_CUSTOMER_SERVICE, NodeConstant.REMINDER_CUSTOMER_SERVICE_NODE))
                .addConditionalEdges(NodeConstant.REMINDER_RAG_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_RAG_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.REMINDER_QUESTION_REWRITE_NODE,
                                GraphResultConstant.NO, NodeConstant.REMINDER_EFFICACY_JUDGE_NODE))
                .addEdge(NodeConstant.REMINDER_QUESTION_REWRITE_NODE, NodeConstant.REMINDER_RAG_CHUNKS_NODE)
                .addEdge(NodeConstant.REMINDER_RAG_CHUNKS_NODE, NodeConstant.REMINDER_EFFICACY_JUDGE_NODE)
                //是否疗效相关，是疗效相关/不相干
                .addConditionalEdges(NodeConstant.REMINDER_EFFICACY_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_EFFICACY_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_NODE,
                                GraphResultConstant.NO, NodeConstant.REMINDER_REQUIRE_PRESCRIPTION_NODE))
                .addConditionalEdges(NodeConstant.REMINDER_REQUIRE_PRESCRIPTION_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_REQUIRE_PRESCRIPTION_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.RULES_TRACKING_NODE,
                                GraphResultConstant.NO, NodeConstant.REMINDER_RECOGNIZE_NO_LONGER_FOLLOW_UP_NODE))

                //疗效情况意图识别,疗效积极/疗效消极/不明确,引导疗效
                .addConditionalEdges(NodeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.REMINDER_POSITIVE, NodeConstant.RULES_MEDICINE_JUDGE_NODE,
                                GraphResultConstant.REMINDER_NEGATIVE, NodeConstant.REMINDER_SUMMARY_NODE,
                                GraphResultConstant.REMINDER_UNCLEAR, NodeConstant.REMINDER_GUIDE_EFFICACY_NODE,
                                GraphResultConstant.TRACK_POSITIVE,NodeConstant.RULES_TRACKING_NODE,
                                GraphResultConstant.TRACK_NEGATIVE,NodeConstant.TRACK_FOLLOW_UP_NODE))
                //判断是否是不再复诊
                .addConditionalEdges(NodeConstant.REMINDER_RECOGNIZE_NO_LONGER_FOLLOW_UP_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_NO_LONGER_EDGE)),
                        Map.of(GraphResultConstant.YES,NodeConstant.REMINDER_CUSTOMER_SERVICE_NODE,
                                GraphResultConstant.NO,NodeConstant.REMINDER_WISH_JUDGE_NODE))
                //愿望意图识别,愿意复诊/已复诊,，转补充诊疗记录/修改复诊日期
                .addConditionalEdges(NodeConstant.REMINDER_WISH_JUDGE_NODE, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_WISH_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.REMINDER_GUIDE_FOLLOW_UP_NODE,
                                GraphResultConstant.REMINDER_COMPLETE_FOLLOW_UP, NodeConstant.REMINDER_COMPLETE_FOLLOW_UP_NODE,
                                GraphResultConstant.MODIFIED_DATE, NodeConstant.REMINDER_MODIFIED_DATE_NODE))
                //药品是否在规则内，续方/三方小结和问诊链接
                .addConditionalEdges(NodeConstant.RULES_MEDICINE_JUDGE_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_RULES_MEDICINE_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.REMINDER_CONTINUED_PRESCRIPTION_NODE,
                                GraphResultConstant.NO, NodeConstant.REMINDER_SUMMARY_NODE))
                .addConditionalEdges(NodeConstant.RULES_TRACKING_NODE,AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.REMINDER_RULES_MEDICINE_JUDGE_EDGE)),
                        Map.of(GraphResultConstant.YES, NodeConstant.REMINDER_CONTINUED_PRESCRIPTION_NODE,
                                GraphResultConstant.NO, NodeConstant.TRACK_FOLLOW_UP_NODE))
                .addEdge(NodeConstant.REMINDER_SUMMARY_NODE,NodeConstant.REMINDER_SUMMARY_CONSULTATION_NODE)
                .addEdge(NodeConstant.REMINDER_COMPLETE_FOLLOW_UP_NODE,StateGraph.END)
                .addEdge(NodeConstant.REMINDER_MODIFIED_DATE_NODE,StateGraph.END)
                .addEdge(NodeConstant.REMINDER_CONTINUED_PRESCRIPTION_NODE,StateGraph.END)
                .addEdge(NodeConstant.REMINDER_SUMMARY_CONSULTATION_NODE,StateGraph.END)
                .addEdge(NodeConstant.REMINDER_GUIDE_FOLLOW_UP_NODE,StateGraph.END)
                .addEdge(NodeConstant.REMINDER_GUIDE_EFFICACY_NODE,StateGraph.END)
                .addEdge(NodeConstant.REMINDER_QUESTION_FORECAST_NODE,StateGraph.END)
                .addEdge(NodeConstant.REMINDER_NO_LONGER_FOLLOW_UP_NODE,StateGraph.END)
                .addEdge(NodeConstant.REMINDER_CUSTOMER_SERVICE_NODE, StateGraph.END)
                .addEdge(NodeConstant.TRACK_FOLLOW_UP_NODE,StateGraph.END);



        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.FOLLOW_UP_REMINDER_WORKFLOW_GRAPH);
        log.info("==== " + GraphConstant.FOLLOW_UP_REMINDER_WORKFLOW_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }

}
