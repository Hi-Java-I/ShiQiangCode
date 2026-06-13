package com.drstrong.ai.assistant.core.graph;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.graph.GraphRepresentation;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.drstrong.ai.assistant.core.node.action.OldMedicineTabooAction;
import com.drstrong.ai.assistant.model.constants.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.w3c.dom.Node;

import javax.swing.plaf.nimbus.State;
import java.util.Map;

/**
 * 合理用药graph
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:22 2025/8/27
 * @description ：合理用药graph
 */
@Configuration
@Slf4j
public class ReasonablePharmacyGraphConfig {

    @Bean(GraphConstant.REASONABLE_PHARMACY_GRAPH)
    public StateGraph reasonablePharmacyGraph() throws Exception {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PRESCRIPTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.PATIENT_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.DRUG_TABOO, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.SEX_TABOO, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.AGE_TABOO, new ReplaceStrategy());
            //节点相关参数
            state.registerKeyAndStrategy(NodeConstant.MEDICINE_INCOMPATIBILITY_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.GENDER_MEDICINE_TABOO_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.OLD_MEDICINE_TABOO_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.CHILDREN_MEDICINE_TABOO_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.MEDICINE_INCOMPATIBILITY_NODE, new ReplaceStrategy());
            // edge 相关参数
            state.registerKeyAndStrategy(EdgeConstant.AGE_JUDGE_EDGE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.PRESCRIPTION_PARALLEL_GRAPH_NAME,stateFactory);
        graph.addNode(NodeConstant.MEDICINE_INCOMPATIBILITY_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.MEDICINE_INCOMPATIBILITY_NODE)))
                .addNode(NodeConstant.GENDER_MEDICINE_TABOO_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.GENDER_MEDICINE_TABOO_NODE)))
                .addNode(NodeConstant.CHILDREN_MEDICINE_TABOO_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.CHILDREN_MEDICINE_TABOO_NODE)))
                .addNode(NodeConstant.OLD_MEDICINE_TABOO_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.OLD_MEDICINE_TABOO_NODE)))
                .addNode(NodeConstant.REASONABLE_PHARMACY_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.MEDICINE_INCOMPATIBILITY_NODE)))
                .addNode(NodeConstant.QUERY_PATIENT_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.QUERY_PATIENT_NODE)))
                .addEdge(StateGraph.START, NodeConstant.QUERY_PATIENT_NODE)
                .addEdge(NodeConstant.QUERY_PATIENT_NODE, NodeConstant.MEDICINE_INCOMPATIBILITY_NODE)
                .addEdge(NodeConstant.QUERY_PATIENT_NODE, NodeConstant.GENDER_MEDICINE_TABOO_NODE)
                .addEdge(NodeConstant.QUERY_PATIENT_NODE, NodeConstant.CHILDREN_MEDICINE_TABOO_NODE)
                .addEdge(NodeConstant.QUERY_PATIENT_NODE, NodeConstant.OLD_MEDICINE_TABOO_NODE)
                .addEdge(NodeConstant.MEDICINE_INCOMPATIBILITY_NODE, NodeConstant.REASONABLE_PHARMACY_NODE)
                .addEdge(NodeConstant.GENDER_MEDICINE_TABOO_NODE, NodeConstant.REASONABLE_PHARMACY_NODE)
                .addEdge(NodeConstant.CHILDREN_MEDICINE_TABOO_NODE, NodeConstant.REASONABLE_PHARMACY_NODE)
                .addEdge(NodeConstant.OLD_MEDICINE_TABOO_NODE, NodeConstant.REASONABLE_PHARMACY_NODE)
                .addEdge(NodeConstant.REASONABLE_PHARMACY_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.REASONABLE_PHARMACY_GRAPH);
        log.info("==== " + GraphConstant.REASONABLE_PHARMACY_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }

}
