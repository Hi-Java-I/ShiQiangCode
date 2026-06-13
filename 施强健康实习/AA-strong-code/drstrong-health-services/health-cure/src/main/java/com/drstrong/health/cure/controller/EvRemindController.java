package com.drstrong.health.cure.controller;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.remind.RemindDTO;
import com.drstrong.health.cure.service.IEvRemindService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <p>
 * 提醒记录 前端控制器
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
@RestController
@RequestMapping("/cure/ev-remind")
public class EvRemindController {

    @Autowired
    private IEvRemindService iEvRemindService;

    @PostMapping("/add")
    @ApiOperation(value = "添加提醒", httpMethod = "POST")
    public CommonResponse<Void> addConsultRemind(@RequestBody @Valid RemindDTO remindDTO) {
        return iEvRemindService.addConsultRemind(remindDTO);
    }

}
