package com.drstrong.health.assistant.feign;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.request.invalid.BizInvalidReq;
import cn.strong.letao.work.order.model.request.order.BatchBizSuspendReq;
import cn.strong.letao.work.order.model.request.order.BizSuspendReq;
import cn.strong.letao.work.order.model.request.order.BizUpdateReq;
import cn.strong.letao.work.order.model.request.query.*;
import cn.strong.letao.work.order.model.response.healthResponse.*;
import cn.strong.letao.work.order.model.response.workorder.*;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

//@FeignClient(name = "${letao.work.order.feign.client.service-name}", url = "http://192.168.150.122:11009")
@FeignClient(name = "${letao.work.order.feign.client.service-name}", url = "${letao.work.order.feign.client.url}")
public interface IWorkOrderCenterFeignClient {

    /**
     * 工单事件(异步)
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/api/workOrder/event/async")
    JSONObject sendEventHandleAsync(@RequestBody JSONObject request);

    /**
     * 工单事件(同步)
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/api/workOrder/event")
    JSONObject sendEventHandle(@RequestBody JSONObject request);


    /**
     * 分页查询待处理工单
     *
     * @return
     */
    @PostMapping(value = "/workOrder/query/queryByAssistantPage")
    Result<Page<WorkOrderInfoRespDto>> queryWorkOrderByPage(@RequestBody QueryWorkInfoPage request);

    /**
     * 根据健管的信息，工单状态，查询工单列表（分页）- PG查询方式
     *
     * @return
     */
    @PostMapping(value = "/workOrder/query/queryByAssistantPageWithPostGre")
    Result<Page<WorkOrderInfoRespDto>> queryByAssistantPageWithPostGre(@RequestBody QueryWorkInfoPage request);

    /**
     * 分页查询
     *
     * @return
     */
    @PostMapping(value = "/workOrder/query/page")
    Result<Page<WorkOrderInfoRespDto>> workOrderQueryPage(@RequestBody WorkOrderInfoQueryReq request);

    /**
     * 分页查询BD工单
     *
     * @return
     */
    @PostMapping(value = "/api/work-order/query/queryBd/page")
    Result<Page<WorkOrderInfoRespDto>> queryBdWorkOrderPage(@RequestBody QueryBdWorkOrderPageReq request);

    /**
     * PG条件查询-分页查询
     *
     * @return
     */
    @PostMapping(value = "/workOrder/query/postGrePage")
    Result<Page<WorkOrderInfoRespDto>> queryPostGrePage(@RequestBody WorkOrderInfoQueryReq request);

    /**
     * 查询工单列表
     *
     * @return
     */
    @PostMapping(value = "/workOrder/query/queryByAssistant")
    Result<List<WorkOrderInfoRespDto>> queryWorkOrderByAssistant(@RequestBody QueryWorkOrderReq request);


    /**
     * 根据医患查询工单列表（待分配、待处理、处理中、已完成）
     *
     * @return
     */
    @PostMapping(value = "/workOrder/query/queryByDoctorAndPatient")
    Result<List<WorkOrderInfoRespDto>> queryWorkOrderByDoctorAndPatient(@RequestBody QueryWorkOrderReq request);

    /**
     * 待处理、处理中工单数量
     *
     * @param erpSn
     * @return
     */
    @GetMapping(value = "/workOrder/query/queryCount")
    Result<QueryCountRespDto> queryCount(@RequestParam("erpSn") String erpSn, @RequestParam("type") Integer type);



    /**
     * 工单详情
     *
     * @param id
     * @return
     */
    @GetMapping(value = "/workOrder/query/queryById")
    Result<WorkOrderInfoRespDto> queryWorkOrderById(@RequestParam("id") Long id);


    /**
     * 工单详情
     *
     * @param id
     * @return
     */
    @GetMapping(value = "/workOrder/query/queryByParentId")
    Result<List<WorkOrderInfoRespDto>> queryByParentId(@RequestParam("id") Long id);

    /**
     * 工单详情批量版
     * @param id
     * @return
     */
    @PostMapping(value = "/workOrder/query/queryByIds")
    Result<List<WorkOrderInfoRespDto>> queryWorkOrderByIds(@RequestBody List<Long> id);

    /**
     * 工单日志
     *
     * @param id
     * @return
     */
    @GetMapping(value = "/workOrder/query/queryWorkOrderProcess")
    Result<List<WorkOrderProcessingLogRespDto>> queryWorkOrderProcessById(@RequestParam("id") Long id, @RequestParam("hasAllLog") Boolean hasAllLog);

    @ApiOperation("根据工单id查询处理过程")
    @PostMapping("/api/work-order/query/queryWorkOrderProcess")
    Result<List<WorkOrderProcessResp>> queryWorkOrderProcess(@RequestBody QueryWorkOrderProcessReq queryReq);

    public final static String TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 根据时间段 查询健管完成工单数量
     */
    @GetMapping(value = "/workOrder/query/queryCompleteCount", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<List<PersonWorkOrderNumRespDto>> queryCompleteCount(@RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime);

    /**
     * 条件查询--工单列表
     * @param req
     * @return
     */
    @PostMapping(value = "/workOrder/query")
    Result<List<WorkOrderInfoRespDto>> queryWorkOrder(@RequestBody WorkOrderInfoQueryReq req);

    /**
     * PG条件查询--工单列表(最多3万条)
     * @param req
     * @return
     */
    @PostMapping(value = "/workOrder/query/postGreList")
    Result<List<WorkOrderInfoRespDto>> queryPostGreList(@RequestBody WorkOrderInfoQueryReq req);

    /**
     * 根据工单id查询是否存在关联的工单
     * @param workOrderId
     * @return
     */
    @GetMapping(value = "/workOrder/query/queryRelationList")
    Result<List<RelationWorkOrderInfo>> queryRelationList(@RequestParam Long workOrderId);

    /**
     * 查询最新的一条且包含处方的处理中工单
     * @param ucPatientId
     * @param ucDoctorId
     * @param erpSn
     * @return
     */
    @GetMapping(value = "/workOrder/query/queryLastPrescription")
    Result<WorkOrderInfoRespDto> queryLastPrescription(@RequestParam("ucPatientId") Long ucPatientId,
                                                       @RequestParam("ucDoctorId") Long ucDoctorId,
                                                       @RequestParam("erpSn") String erpSn);

    /**
     * 查询健康工单日志
     *
     * @param startTime
     * @param endTime
     * @return
     */
    @GetMapping(value = "/workOrder/query/queryProcessList")
    Result<List<WorkOrderLogRespDto>> queryProcessList(@RequestParam("startTime") String startTime,
                                                       @RequestParam("endTime") String endTime);

    /**
     * 分组查询待处理工单数
     * @return
     */
    @PostMapping(value = "/api/work-order/query/groupPendingNum")
    Result<List<GroupPendingNumRespDto>> getGroupPendingNum(@RequestBody GroupPendingNumQueryReq queryReq);

    /**
     * 分组查询各业务类型对应的待分配工单数
     * @return
     */
    @PostMapping(value = "/api/work-order/query/groupToBeAllocateNum")
    Result<List<GroupToBeAllocateNumRespDto>> getGroupToBeAllocateNum(@RequestBody GroupToBeAllocateNumQueryReq queryReq);

    /**
     * 查询工单列表
     * @return
     */
    @PostMapping(value = "/api/work-order/query/list")
    Result<List<WorkOrderInfoResp>> queryList(@RequestBody QueryWorkOrderListReq queryReq);

    /**
     *  查询工单列表（pg方式）
     */
    @PostMapping("/api/work-order/query/pgList")
    Result<List<WorkOrderInfoResp>> queryPostGreList(@RequestBody QueryWorkOrderListReq queryReq);

    /**
     * 查询工单分页
     * @return
     */
    @PostMapping(value = "/api/work-order/query/page")
    Result<Page<WorkOrderInfoResp>> queryPage(@RequestBody QueryWorkOrderPageReq queryReq);

    /**
     * 查询工单分页（pg方式）
     */
    @PostMapping("/api/work-order/query/pgPage")
    Result<Page<WorkOrderInfoResp>> queryPostGrePage(@RequestBody QueryWorkOrderPageReq queryReq);

    /**
     * 根据工单群组查询工单
     * @return
     */
    @GetMapping(value = "/workOrder/query/queryErpSnsByAllocateTag")
    Result<List<String>> queryErpSnsByAllocateTag(@RequestParam("tenantId") Integer tenantId,
                                                  @RequestParam("allocateTag") Integer allocateTag);

    /**
     * 判断某个人是否有工单
     */
    @PostMapping("/api/work-order/query/hasWorkOrder")
    Result<Boolean> hasWorkOrder(@RequestBody HasWorkOrderQueryReq queryReq);

    /**
     * 业务修改工单事件
     */
    @PostMapping("/api/workOrder/event")
    Result<Void> workOrderBizUpdateEvent(@RequestBody BizUpdateReq updateReq);

    /**
     * 工单挂起
     */
    @PostMapping("/api/workOrder/event")
    Result<Void> workOrderBizSuspendEvent(@RequestBody BizSuspendReq bizSuspendReq);

    /**
     * 工单批量挂起
     */
    @PostMapping("/api/workOrder/event")
    Result<Void> batchWorkOrderBizSuspendEvent(@RequestBody BatchBizSuspendReq batchBizSuspendReq);

    /**
     * 查询工单数量
     * @return
     */
    @PostMapping("/api/work-order/query/count")
    Result<Long> queryWorkOrderCount(@RequestBody QueryWorkOrderListReq queryReq);

    /**
     * 查询工单ID列表
     * @return
     */
    @PostMapping("/api/work-order/query/idList")
    Result<List<Long>> queryIdList(@RequestBody QueryWorkOrderListReq queryReq);

    /**
     * 查询工单ID列表（pg方式）
     * @return
     */
    @PostMapping("/api/work-order/query/pgIdList")
    Result<List<Long>> queryPostGreIdList(@RequestBody QueryWorkOrderListReq queryReq);

    /**
     * 工单失效接口
     * 事件名：WorkOrderEventType.BIZ_INVALID_EVENT_V2
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/api/workOrder/event")
    Result<List<BizInvalidResp>> invalidWorkOrderEvent(@RequestBody BizInvalidReq request);


    /**
     * 查询工单备注信息
     */
    @GetMapping("/workOrder/query/queryUpdateById")
    Result<UpdateRemarkRecordReq> queryUpdateById(@RequestParam("workOrderId") Long workOrderId);

    /**
     * 查询工单备注信息
     */
    @PostMapping("/workOrder/query/queryWorkOrderId")
    Result<List<WorkOrderInfoRespDto>> queryWorkOrderId(@RequestBody WorkOrderInfoQueryReq workOrderInfoQueryReq);

    @PostMapping("/api/work-order/query/get")
    Result<WorkOrderInfoResp> getById(@RequestParam("id") Long id);

    /**
     * 查询关联工单
     */
    @PostMapping("/api/work-order/query/getRelationWorkOrder")
    Result<List<WorkOrderInfoResp>> getRelationWorkOrder(@RequestParam("id") Long id);
}
