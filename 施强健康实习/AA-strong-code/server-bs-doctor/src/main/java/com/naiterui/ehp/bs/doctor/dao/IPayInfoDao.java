package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.PayInfo;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
public interface IPayInfoDao {

    /**
     * 根据OID获取payinfo
     * @param oid dr_reward id
     * @return
     */
    PayInfo getBayOid(long oid);
}
