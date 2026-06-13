package com.naiterui.ehp.bs.cms.modules.recommend.feign.pro;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.ware.model.response.SkuCanStockResponse;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.StockManageRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/6/7 10:58
 */
@Component
@Slf4j
public class StockManageRemoteApiPlus {

    @Resource
    private StockManageRemoteApi stockManageRemoteApi;

    public List<SkuCanStockResponse> getBySkuCodes(List<String> skuCodes) {
        log.info("调用stockManageRemoteApi查询可用库存,param:{}", JSONUtil.toJsonStr(skuCodes));
        try {
            ResultVO<List<SkuCanStockResponse>> result = stockManageRemoteApi.getBySkuCodes(skuCodes);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            } else {
                log.error("调用stockManageRemoteApi查询可用库存异常,result:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("调用stockManageRemoteApi查询可用库存异常", e);
        }
        return Collections.emptyList();
    }
}
