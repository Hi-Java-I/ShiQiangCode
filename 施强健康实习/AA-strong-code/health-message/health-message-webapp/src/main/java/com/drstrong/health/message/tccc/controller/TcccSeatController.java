package com.drstrong.health.message.tccc.controller;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.message.tccc.request.InitRegisterSeatRequest;
import com.drstrong.health.message.tccc.request.ModifySeatRequest;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.message.tccc.request.TcccUserSeatDeleteRequest;
import com.drstrong.health.message.tccc.response.TcccSeatVO;
import com.drstrong.health.message.tccc.service.ITcccSeatService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 腾讯云呼叫中心客服坐席信息 前端控制器
 * </p>
 *
 * @author lx
 * @since 2023-02-07
 */
@Slf4j
@RestController
@RequestMapping("/tccc/seat")
public class TcccSeatController {

    @Autowired
    private ITcccSeatService tcccSeatService;

    /**
     * 注册并保存坐席
     *
     * @param registerSeatRequest
     * @return {@link Result}<{@link Void}>
     */
    @PostMapping("/register-and-save")
    public Result<Void> registerAndSaveSeat(@Valid @RequestBody RegisterSeatRequest registerSeatRequest){
        log.info("registerAndSaveSeat, param={}", registerSeatRequest);
        return tcccSeatService.registerAndSaveSeat(registerSeatRequest);
    }

    @ApiOperation("批量删除指定的用户的坐席数据")
    @PostMapping("batch-delete-user-seat")
    public Result<Boolean> batchDeleteUserSeat(@RequestBody @Valid TcccUserSeatDeleteRequest tcccUserSeatDeleteRequest){
        log.info("batch-delete-user-seat, param={}", JsonUtils.toJSONString(tcccUserSeatDeleteRequest));
        return tcccSeatService.batchDeleteUseSeat(tcccUserSeatDeleteRequest);
    }

    /**
     * 修改坐席信息，主要用来设置坐席开启【手机接听】功能
     * 注意:开启手机接听功能前提，需要保证该坐席的手机号已经申请了运行商的白名单，否者设置不成功
     *
     * @param modifySeatRequest
     * @return {@link Result}<{@link Void}>
     */
    @PostMapping("/modify")
    public Result<Void> modifySeat(@Valid @RequestBody ModifySeatRequest modifySeatRequest){
        log.info("modifySeat, param={}", modifySeatRequest);
        return tcccSeatService.modifySeat(modifySeatRequest);
    }

    /**
     * 用户是否注册到tccc
     *
     * @param ucUserId
     * @return {@link Result}<{@link Boolean}>
     */
    @GetMapping("/register-or-not")
    public Result<Boolean> registerOrNot(@RequestParam("ucUserId") Long ucUserId){
        log.info("registerOrNot, param={}", ucUserId);
        return tcccSeatService.registerOrNot(ucUserId);
    }

    @GetMapping("/check-register-tcc")
    Result<Boolean> checkRegisterTcc(@RequestParam("ucUserId")Long ucUserId,@RequestParam("userSeatType")Integer userSeatType){
        log.info("checkRegisterTcc, param={}", ucUserId);
        return tcccSeatService.checkRegisterTcc(ucUserId, userSeatType);
    }

    @GetMapping("/get-user-seat-info")
    Result<TcccSeatVO> getUserTcccSeatVO(@RequestParam("ucUserId")Long ucUserId, @RequestParam("userSeatType")Integer userSeatType){
        log.info("getTcccSeatVO, param={}", ucUserId);
        return tcccSeatService.getTcccSeatVO(ucUserId, userSeatType);
    }

    /**
     * 注册并保存坐席(账号初始化)
     *
     * @param initRegisterSeatRequest
     * @return {@link Result}<{@link Void}>
     */
    @PostMapping("/init-register-and-save")
    public Result<Void> initRegisterAndSaveSeat(@Valid @RequestBody InitRegisterSeatRequest initRegisterSeatRequest){
        log.info("initRegisterAndSaveSeat, param={}", initRegisterSeatRequest);
        return tcccSeatService.initRegisterAndSaveSeat(initRegisterSeatRequest);
    }

}
