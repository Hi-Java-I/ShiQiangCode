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
 * 普通聊天graph
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:20 2025/7/5
 * @description ：普通聊天graph
 */
@Configuration
@Slf4j
public class ChatGraphConfig {

    @Bean(GraphConstant.CHAT_GRAPH)
    public StateGraph chatGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            //统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            //模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());
            //节点相关参数
            state.registerKeyAndStrategy(NodeConstant.CHAT_NODE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.CHAT_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.CHAT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.CHAT_NODE)))
                .addEdge(StateGraph.START, NodeConstant.CHAT_NODE)
                .addEdge(NodeConstant.CHAT_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.CHAT_GRAPH);
        log.info("==== " + GraphConstant.CHAT_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
