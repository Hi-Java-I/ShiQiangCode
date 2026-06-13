package com.drstrong.health.third.party.tccc.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.tccc.request.TcccDeleteUserSeatRequest;
import com.drstrong.health.third.party.remote.api.tccc.TcccUserSeatRemoteApi;
import com.drstrong.health.third.party.tccc.service.TcccDeleteStaffService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author chengliangliang
 */
@RestController
@RequestMapping("/inner/userSeat")
@Slf4j
public class TcccUserSeatController implements TcccUserSeatRemoteApi{

    @Resource
    private TcccDeleteStaffService tcccDeleteStaffService;

    @PostMapping("/batchDeleteStaffSeat")
    @ApiOperation(
            value = "批量删除虚拟坐席接口",
            notes = "批量删除虚拟坐席接口",
            httpMethod = "post"
    )
    @Override
    public Result<Boolean> batchDeleteStaffSeat(@RequestBody @Valid TcccDeleteUserSeatRequest tcccDeleteUserSeatRequest){
        return tcccDeleteStaffService.batchDeleteStaffSeat(tcccDeleteUserSeatRequest);
    }
}
