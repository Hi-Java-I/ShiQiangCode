package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bs.doctor.vo.DrPointHistoryTmpVO;

import java.util.Date;
import java.util.List;

/**
 * @author guoyongxiang
 * @date 2019-03-21 15:39
 * @since 1.0.0
 */
public interface ISignTmpDao {

    /**
     * 根据医生获取指定范围的积分记录
     * @param doctorId
     * @param type
     * @param start
     * @param end
     * @return
     */
    List<DrPointHistoryTmpVO> getPointHistorys(Long doctorId, Integer type, Date start, Date end);

    int saveRollbackPoint(Long doctorId, int point);

    int deletePoint(Integer id);

    int saveRollbackSignRecord(Long doctorId, String signDate);

    void deletePointBatch(List<Integer> ids);

    void deleteSignDetailsBatch(List<Long>  ids);

    void saveRollbackSignRecordBatch(List<Object[]> params);
}
