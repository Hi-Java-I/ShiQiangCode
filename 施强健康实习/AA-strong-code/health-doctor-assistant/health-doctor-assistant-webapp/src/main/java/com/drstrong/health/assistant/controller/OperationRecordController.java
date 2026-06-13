package com.drstrong.health.assistant.controller;


import com.drstrong.health.assistant.model.request.OperationRecordRequest;
import com.drstrong.health.assistant.service.impl.IOperationRecordService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <p>
 * 操作记录标识表 前端控制器
 * </p>
 *
 * @author xushaohua
 * @since 2023-05-23
 */
@RestController
@RequestMapping("/operationRecord")
@Api(tags = "操作记录标识表")
public class OperationRecordController {

    @Autowired
    private IOperationRecordService operationRecordService;


    /**
     * 保存
     *
     * @param operationRecordRequest
     * @return
     */
    @PostMapping("/save")
    @ApiOperation(value = "保存接口")
    public Result<Void> doctorBacklogList(@RequestBody @Valid OperationRecordRequest operationRecordRequest) {
        operationRecordService.saveOperationRecord(operationRecordRequest);
        return Result.success();
    }

}
