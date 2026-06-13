package com.drstrong.health.third.party.tccc.service;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.tccc.request.TcccDeleteUserSeatRequest;

/**
 * @author chengliangliang
 */
public interface TcccDeleteStaffService {

    /**
     * 批量删除员工对应的坐席列表
     * @param tcccDeleteUserSeatRequest
     * @return List<TccDeleteStaffResponse>
     */
    Result<Boolean> batchDeleteStaffSeat(TcccDeleteUserSeatRequest tcccDeleteUserSeatRequest);
}
