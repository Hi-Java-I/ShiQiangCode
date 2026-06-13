package com.naiterui.ehp.bs.recommend.config;

import java.util.List;

/**
 * <pre>
 *    ES集群配置
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/9/2 下午3:56
 * @since 1.0.0
 */
public class EsProperties {

    /**
     * 集群名称
     */
    private String clusterName;

    /**
     * 节点列表
     */
    private List<EsNode> nodes;

    public String getClusterName() {
        return clusterName;
    }

    public void setClusterName(String clusterName) {
        this.clusterName = clusterName;
    }

    public List<EsNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<EsNode> nodes) {
        this.nodes = nodes;
    }
}
