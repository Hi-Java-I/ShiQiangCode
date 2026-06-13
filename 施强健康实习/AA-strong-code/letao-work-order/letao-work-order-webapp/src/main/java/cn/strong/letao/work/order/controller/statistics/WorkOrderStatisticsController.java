package cn.strong.letao.work.order.controller.statistics;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.core.remote.HealthAssistantClient;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.facade.statistics.WorkOrderStatisticsFacade;
import cn.strong.letao.work.order.model.request.stat.SaleRankListRequest;
import cn.strong.letao.work.order.model.response.statistics.DailyWorkOrderResponse;
import cn.strong.letao.work.order.model.response.statistics.DeptWorkOrderStatResponse;
import cn.strong.letao.work.order.model.response.statistics.SaleRankListResponse;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 工单统计 控制器
 *
 * @author Mars
 * @date 2022/9/22 22:56
 */
@RestController
@RequestMapping("/auth/work-order/statistics")
@Api(tags = "工单统计 API")
public class WorkOrderStatisticsController {

    @Resource
    private WorkOrderStatisticsFacade workOrderStatisticsFacade;

    @Resource
    private UserSelectFacade userSelectFacade;

    @Resource
    private HealthAssistantClient healthAssistantClient;

    @GetMapping("/deptWorkOrder")
    @ApiImplicitParam(name = "statType", value = "时间段类型：1-今日；2-本周；3-本月", required = true, dataType = "Integer")
    @ApiOperation("部门工单统计")
    public Result<DeptWorkOrderStatResponse> getDeptWorkOrderStat(@ApiIgnore @CurrentUser BaseUserInfo userInfo, Integer statType) throws Exception {
        // 为BD管理人员开放，统计其组织架构下，所管理的BD数据；
        return Result.ok(workOrderStatisticsFacade.getDeptWorkOrderStatistics(userInfo, statType));
    }

    @GetMapping("/dailyWorkOrder")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "statDateFrom", value = "开始日期，格式：yyyy-MM-dd", dataType = "Date", required = true),
            @ApiImplicitParam(name = "statDateTo", value = "结束日期，格式：yyyy-MM-dd", dataType = "Date")
    })
    @ApiOperation("每日工单处理情况")
    public Result<DailyWorkOrderResponse> getDailyWorkOrder(@ApiIgnore @CurrentUser BaseUserInfo userInfo,
                                                            @RequestParam("statDateFrom") Date statDateFrom,
                                                            Date statDateTo) {
        // 本期（工单三期）支持个人维度和部门维度查询
        return Result.ok(workOrderStatisticsFacade.getDailyWorkOrder(userInfo, statDateFrom, statDateTo));
    }

    @GetMapping("/saleRank")
    @ApiOperation("销售排名")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "dateType", value = "时间类型 3-本周，5-本月，6-上月", dataType = "Integer", required = true),
            @ApiImplicitParam(name = "sortType", value = "排序类型 0-无，1-销售额升序，2-销售额降序，3-服务数升序，4-服务数降序", dataType = "Integer", defaultValue = "0")
    })
    public Result<List<SaleRankListResponse>> saleRank(@ApiIgnore @CurrentUser BaseUserInfo userInfo,
                                                                @RequestParam("dateType") Integer dateType,
                                                                @RequestParam(value = "sortType", defaultValue = "0") Integer sortType) {
        String erpSn = userSelectFacade.getErpSn(userInfo.getLoginName());
        if (StringUtils.isBlank(erpSn)) {
            return Result.ok();
        }

        List<SaleRankListResponse> resultList = getSaleRankList(dateType, sortType, erpSn);

        return Result.ok(resultList);
    }

    private List<SaleRankListResponse> getSaleRankList(Integer dateType, Integer sortType, String erpSn) {
        SaleRankListRequest saleRankListRequest = new SaleRankListRequest();
        saleRankListRequest.setErpId(erpSn);
        saleRankListRequest.setDateType(dateType);
        saleRankListRequest.setSortType(sortType);

        JSONObject responseJ = healthAssistantClient.getLetaoRankList(saleRankListRequest);
        if (Objects.isNull(responseJ)) {
            return Collections.emptyList();
        }

        if (Boolean.TRUE.equals(responseJ.getBoolean("success"))) {
            Object dataObj = responseJ.get("data");
            return JSON.parseArray(JSON.toJSONString(dataObj), SaleRankListResponse.class);
        } else {
            return Collections.emptyList();
        }
    }

}
