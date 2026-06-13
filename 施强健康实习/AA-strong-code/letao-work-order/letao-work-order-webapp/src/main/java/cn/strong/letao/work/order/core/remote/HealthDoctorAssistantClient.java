package cn.strong.letao.work.order.core.remote;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.core.remote.fallback.HealthDoctorAssistantClientFallbackFactory;
import cn.strong.letao.work.order.model.dto.BatchDealSubTaskRequest;
import cn.strong.letao.work.order.model.dto.ToBePayDealDto;
import cn.strong.letao.work.order.model.request.health.AllocateOneWorkOrderRequest;
import cn.strong.letao.work.order.model.request.health.EvaluationPushRequest;
import cn.strong.letao.work.order.model.request.health.HaveWorkRecordRequest;
import cn.strong.letao.work.order.model.request.health.WorkOrderFromBdToDaRequest;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用茴茴医助端接口
 */
@FeignClient(name = "${huihui.da.feign.client.service-name}", url = "${huihui.da.feign.client.url}", fallbackFactory = HealthDoctorAssistantClientFallbackFactory.class)
@Validated
public interface HealthDoctorAssistantClient {
    /**
     * 调用茴茴健康的接口-工单分配完成通知
     *
     * @param erpIdList
     */
    @PostMapping(value = "/allocate/allocateNotice", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    JSONObject sendAllocateWorkOrder(@RequestBody List<String> erpIdList);

    /**
     * 调用健康接口-查询工单分配数据
     */
    @PostMapping(value = "/allocate/queryAllocateInfo", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    JSONObject queryAllocateInfo();

    /**
     * 调用健康接口--查询医生白名单
     */
    @GetMapping(value = "/inner/doctor-assistant/getBlackList", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    JSONObject doctorBlackList();

    /**
     * 待支付是够沟通
     * @param toBePayDealDtos 待支付工单信息
     * @return 工单是否沟通信息
     */
    @PostMapping(value = "/inner/for-work-order-center/getToBePayDealDtos", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    List<ToBePayDealDto> getToBePayDealDtos(@RequestBody List<ToBePayDealDto> toBePayDealDtos);

    /**
     * 查询是否有工作痕迹
     * @param request 查询请求对象
     * @return
     */
    @PostMapping(value = "/inner/doctor-assistant/autoComplete/haveWorkRecord", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    JSONObject haveWorkRecord(@RequestBody HaveWorkRecordRequest request);

    /**
     * 系统推送满意度卡片
     * @param request 系统推送请求对象
     * @return
     */
    @PostMapping(value = "/inner/doctor-assistant/autoComplete/evaluationPush", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    JSONObject evaluationPush(@RequestBody EvaluationPushRequest request);

    /**
     * 系统重新分配一条工单
     * @param request 系统重新分配工单请求对象
     * @return
     */
    @PostMapping(value = "/inner/doctor-assistant/autoComplete/allocateOneWorkOrder", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    JSONObject allocateOneWorkOrder(@RequestBody AllocateOneWorkOrderRequest request);

    @PostMapping(value = "/inner/doctor-assistant/autoComplete/bdToDaWorkOrder", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    JSONObject bdToDaWorkOrder(@RequestBody List<WorkOrderFromBdToDaRequest> requestList);

    @ApiOperation(value = "复诊提醒工单查询是否完成或部分完成")
    @PostMapping(value = "/inner/doctor-assistant/autoComplete/getIfFinishBdSubTask", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    String getIfFinishBdSubTask(@RequestBody List<Long> workOrderIds);
    /**
     * 创建乐淘代办
     */
    @GetMapping("/inner/doctor-assistant/todowork/create")
    void create(@RequestParam("businessType") WorkOrderBusinessType businessType, @RequestParam("workOrderId") String workOrderId);


    @ApiOperation(value = "复诊预约查询需要过滤生成工单的医生列表")
    @GetMapping(value = "/inner/doctor-assistant/autoComplete/judgeIfGenerateDaWorkOrder", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    String judgeIfGenerateDaWorkOrder(@RequestBody List<Long> ucDoctorIds);

    @PostMapping(value = "/inner/doctor-assistant/dealSubTask", headers = {"Content-Type=application/json;charset=UTF-8", "Authorization=${huihui.da.feign.client.access-token}"})
    @ApiOperation(value = "处理子工单状态留痕及日志")
    Result<Void> dealSubTaskStatusByOrderId(@RequestBody BatchDealSubTaskRequest request);
}
