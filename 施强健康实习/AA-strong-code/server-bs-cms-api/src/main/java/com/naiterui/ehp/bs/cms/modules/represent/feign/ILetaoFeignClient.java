package com.naiterui.ehp.bs.cms.modules.represent.feign;


import cn.hutool.json.JSONObject;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.request.query.OaWorkflowStatusQueryEventReq;
import cn.strong.letao.work.order.model.request.transfer.SaleChangeEventReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.naiterui.ehp.bs.cms.modules.represent.utils.FeignConfig;
import com.naiterui.ehp.bs.cms.modules.represent.vo.DeptInfoVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "letao", url = "${letao.workorder.baseUrl}", configuration = FeignConfig.class)
public interface ILetaoFeignClient {



    /**
     * 获取部门列表
     * @return
     */
    @PostMapping("/api/workOrder/event/async")
    JSONObject workOrderEvent(@RequestBody SaleChangeEventReq saleChangeEventReq);


    /**
     *
     * @param oaWorkflowStatusQueryEventReq
     * @return
     */
    @PostMapping("/api/workOrder/event")
    Result<Map<Long,Integer>> postWorkOrderEvent(@RequestBody OaWorkflowStatusQueryEventReq oaWorkflowStatusQueryEventReq);


    @PostMapping("/workOrder/query/queryWorkOrderByBD")
    @ApiOperation("获取BD关联的工单信息-销售换绑")
    cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> queryWorkOrderByBD(@RequestBody SaleChangeEventReq saleChangeEventReq);

}



