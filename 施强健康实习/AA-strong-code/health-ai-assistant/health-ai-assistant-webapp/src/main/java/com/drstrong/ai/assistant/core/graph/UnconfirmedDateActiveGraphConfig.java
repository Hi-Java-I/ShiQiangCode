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
 * @author chuangyin
 * @date 2025/10/22 14:58
 * @description 复诊日期未确认主动触发
 */
@Configuration
@Slf4j
public class UnconfirmedDateActiveGraphConfig {
    @Bean(GraphConstant.UNCONFIRMED_DATE_ACTIVE_GRAPH)
    public StateGraph unconfirmedDateActiveGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            // 统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            // 模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.IM_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RECENT_IM_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.CURE_RESERVE_DETAIL, new ReplaceStrategy());
            // 节点相关参数
            state.registerKeyAndStrategy(NodeConstant.TRIGGER_UNCONFIRMED_DATE_ACTIVE_GRAPH_SERVICE_NODE, new ReplaceStrategy());
            return state;
        };
        StateGraph graph = new StateGraph(GraphConstant.UNCONFIRMED_DATE_ACTIVE_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))
                .addNode(NodeConstant.QUERY_IM_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_IM_NODE)))
                .addNode(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE)))
                .addNode(NodeConstant.TRIGGER_UNCONFIRMED_DATE_ACTIVE_GRAPH_SERVICE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.TRIGGER_UNCONFIRMED_DATE_ACTIVE_GRAPH_SERVICE_NODE)))
                .addEdge(StateGraph.START, NodeConstant.QUERY_PATIENT_NODE)
                .addEdge(NodeConstant.QUERY_PATIENT_NODE, NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE)
                .addEdge(NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE, NodeConstant.QUERY_IM_NODE)
                .addEdge(NodeConstant.QUERY_IM_NODE, NodeConstant.TRIGGER_UNCONFIRMED_DATE_ACTIVE_GRAPH_SERVICE_NODE)
                .addEdge(NodeConstant.TRIGGER_UNCONFIRMED_DATE_ACTIVE_GRAPH_SERVICE_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.UNCONFIRMED_DATE_ACTIVE_GRAPH);
        log.info("==== " + GraphConstant.UNCONFIRMED_DATE_ACTIVE_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
