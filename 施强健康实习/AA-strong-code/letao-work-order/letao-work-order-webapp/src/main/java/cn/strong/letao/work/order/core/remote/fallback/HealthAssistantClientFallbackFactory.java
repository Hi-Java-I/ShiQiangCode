package cn.strong.letao.work.order.core.remote.fallback;

import cn.strong.letao.work.order.core.remote.HealthAssistantClient;
import cn.strong.letao.work.order.model.dto.InvalidInfoDto;
import cn.strong.letao.work.order.model.request.health.BindCallbackRequest;
import cn.strong.letao.work.order.model.request.stat.SaleRankListRequest;
import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * HealthAssistantClient Fallback
 */
@Component
public class HealthAssistantClientFallbackFactory implements FallbackFactory<HealthAssistantClient> {

    @Override
    public HealthAssistantClient create(Throwable throwable) {
        return new HealthAssistantClient() {

            @Override
            public JSONObject sendCreateWorkOrder(List<String> erpIds) {
                return null;
            }

            @Override
            public JSONObject getLetaoRankList(SaleRankListRequest saleRankListRequest) {
                return null;
            }

            @Override
            public JSONObject bindCallback(BindCallbackRequest param) {
                return null;
            }

            @Override
            public List<InvalidInfoDto> setIsCommunicateBatch(List<InvalidInfoDto> infoDtoList) {
                return null;
            }
        };
    }
}
