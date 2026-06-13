package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.CancelReason;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.ICancelReasonDao;

@Repository
public class CancelReasonDaoImpl extends DefaultBaseDaoImpl<CancelReason,Long> implements ICancelReasonDao {
    /**
     * 获取取消信息
     * ICancelReasonDao.findCancelReasonList()
     * @Author YongYang
     * @Date 2016年8月1日
     * @since 1.0.0
     * @param userType
     * @return
     */
    @Override
    public List<CancelReason> findCancelReasonList(Integer userType) {
        String hql = "FROM CancelReason WHERE userType = ?";
        List<CancelReason> result = super.find(hql, userType);
        return result;
    }
}
