package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.RecordWorkContract;

/**
 * @author guoyongxiang
 * @date 2020/2/16 15:00
 * @since 1.0.0
 */
public interface IRecordWorkContractDao extends IEntityDao<RecordWorkContract, Long> {

    /**
     * 根据用户编码查找合同文件列表
     * @param userCode
     * @return
     */
    List<RecordWorkContract> findAllByUserCode(String userCode);

    /**
     * 根据用户编码删除合同
     * @param userCode
     */
    void removeByUserCode(String userCode);
}
