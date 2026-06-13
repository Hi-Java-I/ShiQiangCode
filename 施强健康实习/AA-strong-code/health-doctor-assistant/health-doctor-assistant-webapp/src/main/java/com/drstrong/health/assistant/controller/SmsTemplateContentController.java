package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.request.SmsTemplateContentRequest;
import com.drstrong.health.assistant.model.response.SmsTemplateContentVo;
import com.drstrong.health.assistant.service.SmsTemplateContentService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/10/9 11:04
 */
@RestController
@RequestMapping("/smsTemplateContent")
@Api(tags = "短信模板内容")
public class SmsTemplateContentController {

    @Resource
    private SmsTemplateContentService smsTemplateContentService;

    /**
     * 更具类型获取短信模板
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "获取短信模板")
    @PostMapping("/list")
    public Result<List<SmsTemplateContentVo>> list(@RequestBody SmsTemplateContentRequest request) {
        return Result.success(smsTemplateContentService.list(request));
    }

    /**
     * 更具类型获取短信模板
     *
     * @param reserveId
     * @return
     */
    @ApiOperation(value = "根据预约单id获取短信模板")
    @GetMapping("/getSmsTemplateByReserveId")
    public Result<String> getSmsTemplateByReserveId(@RequestParam("reserveId") Long reserveId) {
        return new Result<>("0", null, smsTemplateContentService.getSmsTemplateByReserveId(reserveId), true);
    }

}
