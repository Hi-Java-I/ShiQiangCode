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
 * 触发主动服务工作流
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:47 2025/7/5
 * @description ：触发主动服务工作流
 */
@Configuration
@Slf4j
public class TriggerServiceGraphConfig {

    @Bean(GraphConstant.TRIGGER_SERVICE_GRAPH)
    public StateGraph triggerServiceGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            //模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PRESCRIPTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RECENT_PRESCRIPTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.IM_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RECENT_IM_PARAM, new ReplaceStrategy());
            //节点相关参数
            state.registerKeyAndStrategy(NodeConstant.TRIGGER_PRESCRIPTION_SERVICE_NODE, new ReplaceStrategy());
            //edge相关参数
            state.registerKeyAndStrategy(EdgeConstant.TRIGGER_SERVICE_EDGE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.TRIGGER_SERVICE_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.TRIGGER_PRESCRIPTION_SERVICE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.TRIGGER_PRESCRIPTION_SERVICE_NODE)))
                .addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))
                .addNode(NodeConstant.QUERY_PRESCRIPTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PRESCRIPTION_NODE)))
                .addNode(NodeConstant.QUERY_IM_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_IM_NODE)))
                .addConditionalEdges(StateGraph.START, AsyncEdgeAction.edge_async(SpringUtil.getBean(EdgeConstant.TRIGGER_SERVICE_EDGE)),
                        Map.of(GraphResultConstant.TRIGGER_SERVICE_PRESCRIPTION, NodeConstant.QUERY_PATIENT_NODE))
                .addEdge(NodeConstant.QUERY_PATIENT_NODE, NodeConstant.QUERY_PRESCRIPTION_NODE)
                .addEdge(NodeConstant.QUERY_PRESCRIPTION_NODE, NodeConstant.QUERY_IM_NODE)
                .addEdge(NodeConstant.QUERY_IM_NODE, NodeConstant.TRIGGER_PRESCRIPTION_SERVICE_NODE)
                .addEdge(NodeConstant.TRIGGER_PRESCRIPTION_SERVICE_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.TRIGGER_SERVICE_GRAPH);
        log.info("==== " + GraphConstant.TRIGGER_SERVICE_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
