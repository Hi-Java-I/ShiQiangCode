package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.CancelReason;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface ICancelReasonDao extends IEntityDao<CancelReason,Long> {

    /**
     * 获取取消信息
     * ICancelReasonDao.findCancelReasonList()
     * @Author YongYang
     * @Date 2016年8月1日
     * @since 1.0.0
     * @param userType
     * @return
     */
    List<CancelReason> findCancelReasonList(Integer userType);

}
