package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrContinuousSign;

/**
 * Created by 王泽浩 on 2016/11/11.
 * 医生周签到信息汇总
 */
public interface IDrContinuousSignDao {
    /**
     * 根据医生Id获取周签到汇总信息
     * @param doctorId 医生id
     * @return
     */
    DrContinuousSign getByDoctorId(long doctorId);

    /**
     * 保存或者更新周签到信息汇总
     * @param drContinuousSign
     */
    void saveOrUpdate(DrContinuousSign drContinuousSign);

    /**
     * 清除所有的连续签到数据
     */
    void updateClearInfo();

    /**
     * 清空医生连续签到天数，如果这个医生在当天时间内，没有签到，那么就清空连续签到，这个方法必须在每天晚上执行
     */
    void updateClearSignDay();
}
