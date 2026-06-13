package com.drstrong.ai.assistant.core.graph;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.graph.GraphRepresentation;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.drstrong.ai.assistant.model.constants.GraphConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 备注意图graph
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:27 2025/8/19
 * @description ：备注意图graph
 */
@Configuration
@Slf4j
public class RemarkIntentionGraphConfig {

    @Bean(GraphConstant.REMARK_INTENTION_SERVICE_GRAPH)
    public StateGraph remarkIntentionGraph() throws Exception {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.REMARK_INFO, new ReplaceStrategy());
            //节点相关参数
            state.registerKeyAndStrategy(NodeConstant.REMARK_INTENTION_NODE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.REMARK_INTENTION_SERVICE_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.REMARK_INTENTION_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.REMARK_INTENTION_NODE)))
                .addNode(NodeConstant.QUERY_REMARK_INFO_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_REMARK_INFO_NODE)))
                .addEdge(StateGraph.START, NodeConstant.QUERY_REMARK_INFO_NODE)
                .addEdge(NodeConstant.QUERY_REMARK_INFO_NODE, NodeConstant.REMARK_INTENTION_NODE)
                .addEdge(NodeConstant.REMARK_INTENTION_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.REMARK_INTENTION_SERVICE_GRAPH);
        log.info("==== " + GraphConstant.REMARK_INTENTION_SERVICE_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
