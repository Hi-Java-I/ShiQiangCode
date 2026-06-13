package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.RecordUserInfo;
import feign.Param;

import java.util.List;
import java.util.Set;

/**
 * @author guoyongxiang
 * @date 2020/2/16 15:10
 * @since 1.0.0
 */
public interface IRecordUserInfoDao extends IEntityDao<RecordUserInfo, Long> {

    /**
     * 根据用户ID和用户类型查找用户信息
     * @param userId
     * @param userType
     * @return
     */
    RecordUserInfo findByUserIdAndUserType(Long userId, Integer userType);
    
    /**
     * 根据用户ID和用户类型查找用户信息
     * @param userIdList
     * @return
     */
    List<RecordUserInfo> findListByUserIdAndUserType(@Param("userIdList") Set<Long> userIdList);

    /**
     * 根据用户编码查询用户信息
     * @param userCode
     * @return
     */
    RecordUserInfo findByUserCode(String userCode);
}
