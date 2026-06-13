package cn.strong.letao.work.order.core.remote;

import cn.strong.letao.work.order.core.remote.fallback.HealthAssistantClientFallbackFactory;
import cn.strong.letao.work.order.model.dto.InvalidInfoDto;
import cn.strong.letao.work.order.model.request.health.BindCallbackRequest;
import cn.strong.letao.work.order.model.request.stat.SaleRankListRequest;
import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 调用茴茴销售端接口
 */
@FeignClient(name = "${healthAssistantClient.service-name}", url = "${healthAssistantClient.url}", fallbackFactory = HealthAssistantClientFallbackFactory.class)
@Validated
public interface HealthAssistantClient {

    /**
     * 调用茴茴销售端接口  销售工单创建,分配
     *
     * @param erpIds erp号列表
     */
    @PostMapping(value = "/inner/assistant/batchPushWorkOrderNotice", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${healthAssistantClient.access-token}"})
    JSONObject sendCreateWorkOrder(@RequestBody List<String> erpIds);

    /**
     * 销售排名列表
     *
     * @param saleRankListRequest
     */
    @PostMapping(value = "/inner/letao/dependency/getLetaoRankList", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${healthAssistantClient.access-token}"})
    JSONObject getLetaoRankList(@RequestBody SaleRankListRequest saleRankListRequest);

    /**
     * 解绑/换绑回调
     */
    @PostMapping(value = "/inner/assistant/approveCallback", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${healthAssistantClient.access-token}"})
    JSONObject bindCallback(@RequestBody BindCallbackRequest param);
    /**
     * 失效工单--是否沟通
     * @return 是否沟通列表
     * @param infoDtoList 是否沟通参数
     */
    @PostMapping(value = "inner/assistant/setIsCommunicateBatch", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${healthAssistantClient.access-token}"})
    List<InvalidInfoDto> setIsCommunicateBatch(@RequestBody List<InvalidInfoDto> infoDtoList);
}
