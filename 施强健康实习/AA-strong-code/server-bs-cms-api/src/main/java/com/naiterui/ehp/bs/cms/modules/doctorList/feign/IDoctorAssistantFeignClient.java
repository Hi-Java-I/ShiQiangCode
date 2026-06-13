package com.naiterui.ehp.bs.cms.modules.doctorList.feign;

import cn.strong.letao.work.order.model.request.transfer.SaleChangeEventReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.doctorList.dto.BatchDealSubTaskRequest;
import com.naiterui.ehp.bs.cms.modules.doctorList.dto.DoctorListDTO;
import com.naiterui.ehp.bs.cms.modules.doctorList.vo.DoctorListCountVO;
import com.naiterui.ehp.bs.cms.modules.doctorList.vo.DoctorListLogVO;
import com.naiterui.ehp.bs.cms.modules.doctorList.vo.DoctorPageVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

//@FeignClient(name = "ad", url = "${ehp.domain.ad}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT)
public interface IDoctorAssistantFeignClient {


    @PostMapping("/doctorList/add")
    @ApiOperation(value = "新增名单")
    CommonResponse<Void> addList(@RequestBody @Valid DoctorListDTO request) throws BusinessException;

    @PostMapping("/doctorList/delete")
    @ApiOperation(value = "删除名单")
    CommonResponse<Void> delete(@RequestBody @Valid DoctorListDTO request) throws BusinessException;



    @PostMapping("/doctorList/doctorPageList")
    @ApiOperation(value = "医生信息列表")
    CommonResponse<Page<DoctorPageVO>> doctorPageList(@RequestBody DoctorListDTO request) throws BusinessException;

    @PostMapping("/doctorList/logPageList")
    @ApiOperation(value = "日志信息列表")
    CommonResponse<Page<DoctorListLogVO>> logPageList(@RequestBody DoctorListDTO request) throws BusinessException;

    @GetMapping("/doctorList/doctorCountList")
    @ApiOperation(value = "获取医生黑白名单统计")
    CommonResponse<List<DoctorListCountVO>> doctorCountList() throws BusinessException;

    @PostMapping("/subTask/dealSubTask")
    @ApiOperation(value = "处理子工单状态留痕及日志")
    Result<Void> dealSubTaskStatusByOrderId(@RequestBody BatchDealSubTaskRequest request);

}
