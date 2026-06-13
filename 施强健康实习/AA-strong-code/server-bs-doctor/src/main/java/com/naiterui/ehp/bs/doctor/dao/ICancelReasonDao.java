package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.CancelReason;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * Created by 王泽浩 on 16/7/28.
 */
public interface ICancelReasonDao extends IEntityDao<CancelReason, Long> {

    /**
     * 通过用户类型获取用户类型拒绝原因
     * @param userType 用户类型 0：医生 1：患者
     * @return
     */
    List<CancelReason> getListByUserType(int userType);

}
