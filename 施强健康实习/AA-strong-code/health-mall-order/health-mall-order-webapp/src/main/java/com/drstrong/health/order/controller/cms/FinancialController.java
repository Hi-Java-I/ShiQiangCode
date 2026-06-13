package com.drstrong.health.order.controller.cms;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.dao.mybatis.OrderItemMapper;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.response.financial.FinancialBuyFreightResponse;
import com.drstrong.health.order.model.response.financial.FinancialBuyItemResponse;
import com.drstrong.health.order.remote.api.order.Order2CmsFinancialRemoteApi;
import com.drstrong.health.order.remote.api.order.Order2CmsRemoteApi;
import com.drstrong.health.order.service.IFinancialService;
import com.drstrong.health.postsale.model.response.PostsaleInfoResponse;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@Slf4j
@Api(tags = {"v1.0", "cms"}, value = "运营后台-财务报表相关接口")
@RequestMapping("/inner/order/operation/order/financial")
public class FinancialController implements Order2CmsFinancialRemoteApi {

    @Resource
    private IFinancialService financialService;

    @Override
    public Result<PageResult<FinancialBuyItemResponse>> buyItemPage(@Valid FinancialRequest request) {
        log.info("【财务报表】-【购买明细】-【分页搜索】FinancialRequest:{}", JSONObject.toJSONString(request));
        return Result.success(financialService.buyItemPage(request));
    }

    @Override
    public Result<List<FinancialBuyItemResponse>> buyItemList(@Valid FinancialRequest request) {
        log.info("【财务报表】-【购买明细】-【导出数据】FinancialRequest:{}", JSONObject.toJSONString(request));
        return Result.success(financialService.buyItemList(request));
    }

    @Override
    public Result<PageResult<FinancialBuyFreightResponse>> buyFreightPage(@Valid FinancialRequest request) {
        log.info("【财务报表】-【购买运费】-【分页搜索】FinancialRequest:{}", JSONObject.toJSONString(request));
        return Result.success(financialService.buyFreightPage(request));
    }

    @Override
    public Result<List<FinancialBuyFreightResponse>> buyFreightList(@Valid FinancialRequest request) {
        log.info("【财务报表】-【购买运费】-【导出数据】FinancialRequest:{}", JSONObject.toJSONString(request));
        return Result.success(financialService.buyFreightList(request));
    }
}
