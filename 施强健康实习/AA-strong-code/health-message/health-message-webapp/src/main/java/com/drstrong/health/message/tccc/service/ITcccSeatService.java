package com.drstrong.health.message.tccc.service;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.tccc.entity.TcccSeat;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.message.tccc.request.InitRegisterSeatRequest;
import com.drstrong.health.message.tccc.request.ModifySeatRequest;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.message.tccc.request.TcccUserSeatDeleteRequest;
import com.drstrong.health.message.tccc.response.TcccSeatVO;

/**
 * <p>
 * 腾讯云呼叫中心客服坐席信息 服务类
 * </p>
 *
 * @author lx
 * @since 2023-02-07
 */
public interface ITcccSeatService extends IService<TcccSeat> {

    Result<Void> registerAndSaveSeat(RegisterSeatRequest registerSeatRequest);

    Result<Void> modifySeat(ModifySeatRequest modifySeatRequest);

    Result<Boolean> batchDeleteUseSeat(TcccUserSeatDeleteRequest tcccUserSeatDeleteRequest);

    Result<Boolean> registerOrNot(Long ucUserId);

    Result<Boolean> checkRegisterTcc(Long ucUserId, Integer userSeatType);

    TcccSeat getInfoBySeatUcUserIdAndSeatType(Long seatUcUserId, Integer seatType);

    TcccSeat getInfoByPhone(String phone, Integer seatType);

    Result<TcccSeatVO> getTcccSeatVO(Long ucUserId, Integer seatType);

    Result<Void> initRegisterAndSaveSeat(InitRegisterSeatRequest initRegisterSeatRequest);

    TcccSeat getInfoByEmail(String seatEmail);
}
