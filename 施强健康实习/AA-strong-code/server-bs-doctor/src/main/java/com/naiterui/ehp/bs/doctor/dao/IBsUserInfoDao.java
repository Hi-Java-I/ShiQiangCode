package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;

public interface IBsUserInfoDao extends IEntityDao<BsUserInfo, Long> {

    BsUserInfo getBsUserInfoByUcId(Long ucUserId);

    /**
     * 根据员工档案号获取用户信息
     * @param staffSn 员工档案号
     * @return BsUserInfo
     */
    BsUserInfo getBsUserInfoByStaffSn(String staffSn);
}