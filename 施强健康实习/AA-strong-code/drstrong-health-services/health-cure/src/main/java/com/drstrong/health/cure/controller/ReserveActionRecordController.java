package com.drstrong.health.cure.controller;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.request.ReserveActionRecordRequest;
import com.drstrong.health.cure.response.EffectiveScanSelectRecordResponse;
import com.drstrong.health.cure.service.IReserveActionRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reserve/action/record")
@Api(tags = "复诊记录")
public class ReserveActionRecordController {

    @Autowired
    private IReserveActionRecordService reserveActionRecordService;

    @PostMapping("/getEffectiveScanSelectRecord")
    @ApiOperation(value = "查询工单有效扫码判定下拉框", httpMethod = "POST")
    public CommonResponse<EffectiveScanSelectRecordResponse> getEffectiveScanSelectRecord(@RequestBody ReserveActionRecordRequest request) {
        return CommonResponse.success(reserveActionRecordService.getEffectiveScanSelectRecord(request));
    }

    @PostMapping("/getWriteOffReserveRecord")
    @ApiOperation(value = "核销复诊依据记录查询", httpMethod = "POST")
    public CommonResponse<EffectiveScanSelectRecordResponse> getWriteOffReserveRecord(@RequestBody ReserveActionRecordRequest request) {
        return CommonResponse.success(reserveActionRecordService.getWriteOffReserveRecord(request));
    }

}
