package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.DrVisitRecord;

public interface IPatientVisitRecordDao {

    /**
     * 根据随访id，查询随访详情
     * @param visitId
     * @return
     * @History 2016年11月9日 上午11:41:12 by wangchuan
     */
    DrVisitRecord getVisitDetailsById(Long visitId);

    /**
     * 根据随访id，加锁查询随访详情
     * @param visitId
     * @return
     * @History 2016年11月9日 上午11:41:12 by wangchuan
     */
    DrVisitRecord getVisitDetailsByIdLock(Long visitId);

    /**
     * 更新随访记录
     * @param visitRecord
     * @History 2016年11月15日 下午10:07:14 by wangchuan
     */
    void updateVisitRecord(DrVisitRecord visitRecord);

}
