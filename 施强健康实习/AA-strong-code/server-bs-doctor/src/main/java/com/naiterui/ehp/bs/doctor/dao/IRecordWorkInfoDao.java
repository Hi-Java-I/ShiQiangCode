package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.RecordWorkInfo;

/**
 * @author guoyongxiang
 * @date 2020/2/16 15:05
 * @since 1.0.0
 */
public interface IRecordWorkInfoDao extends IEntityDao<RecordWorkInfo, Long> {

    /**
     * 根据用户编码查询工作经历
     * @param userId
     * @return
     */
    List<RecordWorkInfo> findByUserCodeOrderByEndDateDesc(String userCode);

    /**
     * 根据用户编码删除
     * @param userCode
     */
    void removeByUserCode(String userCode);
}
