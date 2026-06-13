package com.drstrong.ai.assistant.core.graph;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.graph.GraphRepresentation;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.drstrong.ai.assistant.model.constants.GraphConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 填写诊断及复诊日期主动服务
 *
 * @author ：xck
 * @version ：1.0.0
 * @date ：Created in 14:47 2025/10/27
 * @description ：填写诊断及复诊日期主动服务工作流
 */
@Configuration
@Slf4j
public class SupplementMedicalRecordActiveGraphConfig {

    @Bean(GraphConstant.SUPPLEMENT_MEDICAL_RECORD_ACTIVE_GRAPH)
    public StateGraph supplementMedicalRecordActiveGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            // 统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            // 模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.IM_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RECENT_IM_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.BIND_TAG, new ReplaceStrategy());
            // 节点相关参数
            state.registerKeyAndStrategy(NodeConstant.TRIGGER_SUPPLEMENT_GRAPH_SERVICE_NODE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.SUPPLEMENT_MEDICAL_RECORD_ACTIVE_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))
                .addNode(NodeConstant.QUERY_IM_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_IM_NODE)))
                .addNode(NodeConstant.BIND_DOCTOR_TODAY_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.BIND_DOCTOR_TODAY_NODE)))
                .addNode(NodeConstant.TRIGGER_SUPPLEMENT_GRAPH_SERVICE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.TRIGGER_SUPPLEMENT_GRAPH_SERVICE_NODE)))
                .addEdge(StateGraph.START, NodeConstant.QUERY_PATIENT_NODE)
                .addEdge(NodeConstant.QUERY_PATIENT_NODE, NodeConstant.BIND_DOCTOR_TODAY_NODE)
                .addEdge(NodeConstant.BIND_DOCTOR_TODAY_NODE, NodeConstant.QUERY_IM_NODE)
                .addEdge(NodeConstant.QUERY_IM_NODE, NodeConstant.TRIGGER_SUPPLEMENT_GRAPH_SERVICE_NODE)
                .addEdge(NodeConstant.TRIGGER_SUPPLEMENT_GRAPH_SERVICE_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.SUPPLEMENT_MEDICAL_RECORD_ACTIVE_GRAPH);
        log.info("==== " + GraphConstant.SUPPLEMENT_MEDICAL_RECORD_ACTIVE_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
