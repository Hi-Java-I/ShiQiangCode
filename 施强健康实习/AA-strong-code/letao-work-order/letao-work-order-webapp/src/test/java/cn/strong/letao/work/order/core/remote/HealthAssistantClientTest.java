package cn.strong.letao.work.order.core.remote;

import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.model.request.stat.SaleRankListRequest;
import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;

/**
 * @author Mars
 * @date 2022/12/5 15:37
 */
class HealthAssistantClientTest extends SpringBootTests {

    @Resource
    private HealthAssistantClient healthAssistantClient;

    @Test
    void testGetLetaoRankList() {
        SaleRankListRequest saleRankListRequest = new SaleRankListRequest();
        saleRankListRequest.setErpId("210897756");
        saleRankListRequest.setDateType(6);
        saleRankListRequest.setSortType(2);
        JSONObject result = healthAssistantClient.getLetaoRankList(saleRankListRequest);
        System.out.println("result = " + result);
    }
}
