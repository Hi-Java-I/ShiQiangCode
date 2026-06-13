package com.naiterui.ehp.bs.recommend.config;

import org.apache.http.HttpHost;
import org.elasticsearch.client.Node;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//import org.elasticsearch.common.transport.InetSocketTransportAddress;

/**
 * <pre>
 *
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/9/1 下午2:30
 * @since 1.0.0
 */
@Configuration
public class EsConfiguration {

    @Bean
    @ConfigurationProperties(prefix = "spring.es")
    public EsProperties esProperties() {
        return new EsProperties();
    }

    /*@Bean
    public Client client(EsProperties esProperties) throws UnknownHostException {
        Settings settings = Settings.settingsBuilder().put("cluster.name", esProperties.getClusterName()).build();
        TransportClient client = new TransportClient.Builder().settings(settings).build();
        for (EsNode node : esProperties.getNodes()) {
            client.addTransportAddress(new InetSocketTransportAddress(InetAddress.getByName(node.getIp()), node.getPort()));
        }
        return client;
    }*/

    @Bean
    public RestHighLevelClient restHighLevelClient(EsProperties esProperties) {
        int size = esProperties.getNodes().size();
        Node[] nodes = new Node[size];
        for (int i = 0; i < esProperties.getNodes().size(); i++) {
            EsNode esNode = esProperties.getNodes().get(i);
            Node node = new Node(new HttpHost(esNode.getIp(), esNode.getPort(), "http"));
            nodes[i] = node;
        }
        RestHighLevelClient client = new RestHighLevelClient(
                RestClient.builder(nodes));
        return client;
    }

}
