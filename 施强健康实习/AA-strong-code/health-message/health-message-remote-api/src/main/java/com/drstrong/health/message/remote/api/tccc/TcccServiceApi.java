package com.drstrong.health.message.remote.api.tccc;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.tccc.request.ModifySeatRequest;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.message.tccc.request.TcccUserSeatDeleteRequest;
import com.drstrong.health.message.tccc.response.TcccSeatVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import javax.validation.Valid;

/**
 * @author lx
 * @date 2023/2/6 14:39
 */
@FeignClient(name = "health-message", path = "/tccc")
public interface TcccServiceApi {

    /**
     * 注册用户为tccc客服
     *
     * @param registerSeatRequest
     * @return {@link Result}<{@link Void}>
     */
    @PostMapping("/seat/register-and-save")
    Result<Void> registerAndSaveSeat(@RequestBody RegisterSeatRequest registerSeatRequest);

    /**
     * 批量删除指定的用户的坐席数据
     * @param tcccUserSeatDeleteRequest
     * @return Result<Boolean>
     */
    @ApiOperation("批量删除指定的用户的坐席数据")
    @PostMapping("/seat/batch-delete-user-seat")
    Result<Boolean> batchDeleteUserSeat(@RequestBody @Valid TcccUserSeatDeleteRequest tcccUserSeatDeleteRequest);

    @ApiOperation("更新用户的坐席数据")
    @PostMapping("/seat/modify")
    Result<Void> modifySeat(@RequestBody @Valid ModifySeatRequest modifySeatRequest);

    /**
     * 用户是否注册到tccc
     *
     * @param ucUserId
     * @return {@link Result}<{@link Boolean}>
     */
    @GetMapping("/seat/register-or-not")
    Result<Boolean> registerOrNot(@RequestParam("ucUserId") Long ucUserId);

    @GetMapping("/seat/check-register-tcc")
    Result<Boolean> checkRegisterOrNot(@RequestParam("ucUserId")Long ucUserId,@RequestParam("userSeatType")Integer userSeatType);

    @GetMapping("/seat/get-user-seat-info")
    Result<TcccSeatVO> getTcccSeatVO(@RequestParam("ucUserId")Long ucUserId,@RequestParam("userSeatType")Integer userSeatType);

    /**
     * 创建 SDK 登录 Token
     */
    @PostMapping("/create/sdk/login/token")
    Result<String> createSDKLoginToken();

    @GetMapping("/hang/up/call")
    Result<Void> hangUpCall(@RequestParam("SessionId") String SessionId);

}
