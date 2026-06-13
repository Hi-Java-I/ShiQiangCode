package cn.strong.letao.work.order.controller;


import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.dto.QueryWorkOrderCountDto;
import cn.strong.letao.work.order.model.request.query.*;
import cn.strong.letao.work.order.model.request.transfer.SaleChangeEventReq;
import cn.strong.letao.work.order.model.response.BusinessTypeResponse;
import cn.strong.letao.work.order.model.response.healthResponse.*;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@Api(tags = "工单查询接口")
@RequestMapping("/workOrder/query")
public class WorkOrderQueryController {

    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    WorkorderProcessService workorderProcessService;

    /**
     * 条件查询--工单列表
     * @return 工单列表
     */
    @PostMapping
    @ApiOperation("条件查询--工单列表-最多3万条")
    public Result<List<WorkOrderInfoRespDto>> query(@RequestBody WorkOrderInfoQueryReq workOrderInfoQueryReq){
        List<WorkOrderInfoRespDto> workOrderInfoRespDtoList=workorderInfoService.queryWorkOrderList(workOrderInfoQueryReq);
        return Result.ok(workOrderInfoRespDtoList);
    }

    /**
     * 条件查询--工单列表(分页)
     * @return 工单列表
     */
    @PostMapping("/page")
    @ApiOperation("条件查询--工单列表(分页)")
    public Result<Page<WorkOrderInfoRespDto>> queryPage(@RequestBody WorkOrderInfoQueryReq workOrderInfoQueryReq){
        Page<WorkOrderInfoRespDto> pageList=workorderInfoService.queryWorkOrderListByPage(workOrderInfoQueryReq);
        return Result.ok(pageList);
    }

    @PostMapping("/clickHousePage")
    @ApiOperation("ClickHouse条件查询--工单列表(分页)")
    public Result<Page<WorkOrderInfoRespDto>> queryClickHousePage(@RequestBody WorkOrderInfoQueryReq workOrderInfoQueryReq){
        Page<WorkOrderInfoRespDto> pageList = workorderInfoService.queryWorkOrderListByClickHousePage(workOrderInfoQueryReq);
        return Result.ok(pageList);
    }

    @PostMapping("/postGrePage")
    @ApiOperation("postGre条件查询--工单列表(分页)")
    public Result<Page<WorkOrderInfoRespDto>> queryPostGrePage(@RequestBody WorkOrderInfoQueryReq workOrderInfoQueryReq){
        Page<WorkOrderInfoRespDto> pageList = workorderInfoService.queryWorkOrderListByPostGrePage(workOrderInfoQueryReq);
        return Result.ok(pageList);
    }

    @PostMapping("/postGreList")
    @ApiOperation("postGre条件查询--工单列表(最多3万条)")
    public Result<List<WorkOrderInfoRespDto>> queryPostGreList(@RequestBody WorkOrderInfoQueryReq workOrderInfoQueryReq) {
        List<WorkOrderInfoRespDto> workOrderInfoRespDtoList = workorderInfoService.queryWorkOrderListByPostGre(workOrderInfoQueryReq);
        return Result.ok(workOrderInfoRespDtoList);
    }

    /**
     * 根据id查询工单
     */
    @GetMapping("/queryById")
    @ApiOperation("根据id查询工单")
    public Result<WorkOrderInfoRespDto> queryById(Long id){
        return Result.ok(workorderInfoService.queryById(id));
    }

    /**
     * 根据id列表查询工单列表
     */
    @PostMapping("/queryByIds")
    @ApiOperation("根据id列表查询工单列表")
    public Result<List<WorkOrderInfoRespDto>> queryByIds(@RequestBody List<Long> ids){
        return Result.ok(workorderInfoService.queryByIds(ids));
    }

    /**
     * 工单日志列表
     */
    @GetMapping("/queryWorkOrderProcess")
    @ApiOperation("工单日志列表")
    public Result<List<WorkOrderProcessingLogRespDto>> queryWorkOrderProcess(Long id, Boolean hasAllLog) {
        return Result.ok(workorderProcessService.queryWorkOrderProcess(id, hasAllLog));
    }

    /**
     * 根据erp号,待处理、处理中工单数量
     */
    @GetMapping("/queryCount")
    @ApiOperation("待处理、处理中工单数量")
    public Result<QueryCountRespDto> queryCount(String erpSn,Integer type){
        return Result.ok(workorderInfoService.queryCount(erpSn,type));
    }

    /**
     * 根据erp号，和工单状态查询工单数量
     */
    @PostMapping("/queryCountBySates")
    @ApiOperation("根据erp号，状态值查询工单数量")
    public Result<List<QueryWorkOrderCountDto>> queryCountBySates(@RequestBody QueryAllCountReqDto queryAllCountReqDto){
        return Result.ok(workorderInfoService.queryCountBySates(queryAllCountReqDto));
    }


    /**
     * 根据健管，医生，患者的信息查询关联待处理/处理中的工单
     * @return
     */
    @PostMapping("/queryByAssistant")
    @ApiOperation("根据健管，医生，患者的信息查询关联待处理/处理中的工单")
    public Result<List<WorkOrderInfoRespDto>> queryByAssistant(@RequestBody QueryWorkOrderReq workOrderReq) {
        List<WorkOrderInfoRespDto> workOrderInfoRespDtoList = workorderInfoService.queryByAssistant(workOrderReq);
        return Result.ok(workOrderInfoRespDtoList);
    }

    /**
     * 根据医生，患者的信息查询关联待处理/处理中/已完成的工单
     *
     * @return
     */
    @PostMapping("/queryByDoctorAndPatient")
    @ApiOperation("根据健管，医生，患者的信息查询关联待处理/处理中的工单")
    public Result<List<WorkOrderInfoRespDto>> queryByDoctorAndPatient(@RequestBody QueryWorkOrderReq workOrderReq) {
        List<WorkOrderInfoRespDto> workOrderInfoRespDtoList = workorderInfoService.queryByDoctorAndPatient(workOrderReq);
        return Result.ok(workOrderInfoRespDtoList);
    }

    /**
     * 根据健管的信息，工单状态，查询工单列表（分页）
     */
    @PostMapping("/queryByAssistantPage")
    @ApiOperation("根据健管的信息，工单状态，查询工单列表（分页）")
    public Result<Page<WorkOrderInfoRespDto>> queryByAssistantPage(@RequestBody QueryWorkInfoPage queryWorkInfoPage) {
        return Result.ok(workorderInfoService.getWorkInfoPage(queryWorkInfoPage));
    }
    /**
     * 根据工单id 查询关联的工单id列表(包括自己)
     */
    @GetMapping("/queryRelationList")
    @ApiOperation("根据工单id查询是否存在关联的工单")
    public Result<List<RelationWorkOrderInfo>> queryRelationList(Long workOrderId){
        return Result.ok(workorderInfoService.queryRelationList(workOrderId));
    }

    /**
     * 根据医生患者用户中心id 查询最新的一条且包含处方的工单
     */
    @GetMapping("/queryLastPrescription")
    @ApiOperation("查询最新的一条且包含处方的处理中工单")
    public Result<WorkOrderInfoRespDto> queryLastPrescription(Long ucPatientId,Long ucDoctorId,String erpSn){
        return Result.ok(workorderInfoService.queryLastPrescription(ucPatientId,ucDoctorId,erpSn));
    }

    /**
     * 查询乐桃工作台工单类型
     */
    @GetMapping("/businessTypes")
    @ApiOperation("查询工单类型列表")
    public Result<List<BusinessTypeResponse>> getBusinessTypes(){
        return Result.ok(WorkOrderBusinessType.getWorkbenchTypeList());
    }

    /**
     * 查询健康工单日志
     */
    @GetMapping("/queryProcessList")
    @ApiOperation("查询健康工单日志")
    public Result<List<WorkOrderLogRespDto>> queryProcessList(QueryProcessReq queryProcessReq){
        return Result.ok(workorderProcessService.queryProcessByTime(queryProcessReq));
    }

    /**
     * 查询工单修改记录
     */
    @GetMapping("/queryUpdateById")
    @ApiOperation("查询工单修改记录")
    public Result<UpdateRemarkRecordReq> queryUpdateById(Long workOrderId){
        return Result.ok(workorderProcessService.queryUpdateById(workOrderId));
    }


    /**
     * 根据时间段 查询健管完成工单数量
     */
    @GetMapping("/queryCompleteCount")
    @ApiOperation("根据时间段 查询健管完成工单数量")
    public Result<List<PersonWorkOrderNumRespDto>> queryCompleteCount(Date startTime,Date endTime){
        return Result.ok(workorderInfoService.queryCompleteCount(startTime,endTime));
    }

    @GetMapping("/queryErpSnsByAllocateTag")
    @ApiOperation("根据分配标签获取ERP档案号列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "tenantId", value = "租户id：1-施强健康", dataTypeClass = Integer.class, required = true),
            @ApiImplicitParam(name = "allocateTag", value = "分配标签", dataTypeClass = Integer.class, required = true),

    })
    public Result<List<String>> queryErpSnsByAllocateTag(@RequestParam("tenantId") Integer tenantId, @RequestParam("allocateTag") Integer allocateTag) {
        return Result.ok(workorderInfoService.queryErpSnsByAllocateTag(tenantId, allocateTag));
    }


    /**
     * 根据parientId查询工单
     */
    @GetMapping("/queryByParentId")
    @ApiOperation("根据parientId查询工单")
    public Result<List<WorkOrderInfoRespDto>> queryByParentId(Long id){
        return Result.ok(workorderInfoService.queryByParentId(id));
    }

    /**
     * 获取BD关联的工单信息-销售换绑
     */
    @PostMapping("/queryWorkOrderByBD")
    @ApiOperation("获取BD关联的工单信息-销售换绑")
    public Result<List<WorkOrderInfoRespDto>> queryWorkOrderByBD(@RequestBody SaleChangeEventReq saleChangeEventReq) {
        return Result.ok(workorderInfoService.queryWorkOrderByBD(saleChangeEventReq));
    }

    /**
     * 条件查询--工单列表-所有工单id
     * @return 工单id集合
     */
    @PostMapping("/queryWorkOrderId")
    @ApiOperation("条件查询--工单列表-所有工单id")
    public Result<List<WorkOrderInfoRespDto>> queryWorkOrderId(@RequestBody WorkOrderInfoQueryReq workOrderInfoQueryReq){
        return Result.ok(workorderInfoService.queryWorkOrderId(workOrderInfoQueryReq));
    }
}

