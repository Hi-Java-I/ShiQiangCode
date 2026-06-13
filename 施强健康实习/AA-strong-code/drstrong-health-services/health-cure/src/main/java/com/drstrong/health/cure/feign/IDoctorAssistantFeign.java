package com.drstrong.health.cure.feign;

import cn.strong.letao.work.order.model.request.query.QueryWorkOrderReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/3/8 14:26
 */
@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT)
public interface IDoctorAssistantFeign {

    @PostMapping("/inner/for-work-order-center/workOrder/query/queryByIds")
    List<WorkOrderInfoRespDto> queryWorkOrderByIds(@RequestBody List<Long> ids);


    @PostMapping("/inner/for-work-order-center/workOrder/query/queryByDoctorAndPatient")
    cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> queryWorkOrderByDoctorAndPatient(@RequestBody QueryWorkOrderReq request);

    @PostMapping("/inner/doctor-assistant/doctor/bcaklog/page")
    @ApiOperation("医生待办列表(分页)")
    Result<PageResult<BacklogVO>> pageQueryDoctorBacklogInfo(@RequestBody QueryDoctorBacklogReq queryDoctorBacklogReq);

    @PostMapping("/inner/doctor-assistant/doctor/backlog/page/v2")
    @ApiOperation("医生待办列表V2(分页)——老接口不能试用大部分场景，该接口可以")
    Result<PageResult<BacklogVO>> pageQueryDoctorBacklogInfoV2(@RequestBody QueryDoctorBacklogReq queryDoctorBacklogReq);

    @PostMapping("/inner/doctor-assistant/doctor/bcaklog/list")
    @ApiOperation("医生待办列表")
    Result<List<BacklogVO>> doctorBacklogList(@RequestBody QueryDoctorBacklogReq queryDoctorBacklogReq);
}
