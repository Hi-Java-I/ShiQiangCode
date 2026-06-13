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
 * 聊天结束判断graph
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:11 2025/9/9
 * @description ：聊天结束判断graph
 */
@Configuration
@Slf4j
public class ChatOverJudgeGraphConfig {

    @Bean(GraphConstant.CHAT_OVER_GRAPH)
    public StateGraph chatOverGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            //统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            //模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.IM_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.OVER_WORD, new ReplaceStrategy());
            //节点相关参数
            state.registerKeyAndStrategy(NodeConstant.QUERY_IM_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.CHAT_OVER_JUDGE_NODE, new ReplaceStrategy());
            return state;
        };
        StateGraph graph = new StateGraph(GraphConstant.CHAT_OVER_GRAPH_NAME, stateFactory);
        graph.addNode(NodeConstant.QUERY_IM_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_IM_NODE)))
                .addNode(NodeConstant.CHAT_OVER_JUDGE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.CHAT_OVER_JUDGE_NODE)))
                .addEdge(StateGraph.START, NodeConstant.QUERY_IM_NODE)
                .addEdge(NodeConstant.QUERY_IM_NODE, NodeConstant.CHAT_OVER_JUDGE_NODE)
                .addEdge(NodeConstant.CHAT_OVER_JUDGE_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.CHAT_OVER_GRAPH);
        log.info("==== " + GraphConstant.CHAT_OVER_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
