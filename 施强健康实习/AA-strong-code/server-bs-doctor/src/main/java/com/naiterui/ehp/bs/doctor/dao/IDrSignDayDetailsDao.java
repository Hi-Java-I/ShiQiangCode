package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrSignDayDetails;
import com.naiterui.common.repository.hibernate.IEntityDao;

import java.util.Date;
import java.util.List;

/**
 * Created by 王泽浩 on 2016/11/11.
 * 医生每天签到的dao
 */
public interface IDrSignDayDetailsDao extends IEntityDao<DrSignDayDetails, Long> {
    /**
     * 根据医生和时间（yyyy-mm-dd)获取签到信息
     * @param doctorId 医生ID
     * @param date 获取时间 yyyy-mm-dd
     * @return 签到数据
     */
    DrSignDayDetails getByDoctorIdAndDate(long doctorId, String date);

    /**
     * 保存一天的签到信息
     * @param drSignDayDetails
     */
    @Override Long save(DrSignDayDetails drSignDayDetails);

    /**
     * 查询指定日期后的签到条数
     * IDrSignDayDetailsDao.getSignDateListCount()
     * @Author guoyongxiang
     * @Date 2017年6月15日
     * @since 2.8.0
     * @param doctorId
     * @param gteDate
     * @return
     */
    long getSignDateListCount(Long doctorId, Date gteDate);

    /**
     * 获取大于等于指定日期的签到日期列表
     * IDrSignDayDetailsDao.getSignDateList()
     * @Author guoyongxiang
     * @Date 2017年6月15日
     * @since 2.8.0
     * @param doctorId
     * @param gteDate
     * @return
     */
    List<Date> getSignDateList(Long doctorId, Date gteDate);

}
