package com.naiterui.ehp.bs.doctor.dao.impl;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrSignDayDetails;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrSignDayDetailsDao;

/**
 * Created by 王泽浩 on 2016/11/11.
 * 医生每天签到的dao
 */
@Repository
public class DrSignDayDetailsDaoImpl extends CompatibleBaseDaoImpl<DrSignDayDetails, Long> implements IDrSignDayDetailsDao {

    /**
     * 根据医生和时间（yyyy-mm-dd)获取签到信息
     * @param doctorId 医生ID
     * @param date 获取时间 yyyy-mm-dd
     * @return 签到数据
     */
    @Override
    public DrSignDayDetails getByDoctorIdAndDate(long doctorId, String date) {
        String hql = "FROM DrSignDayDetails WHERE doctorId = ? and signDate = ?";
        List<DrSignDayDetails> drSignDayDetailses = super.find(hql, doctorId, DateUtil.parseStrToDate(date));
        if (drSignDayDetailses != null && !drSignDayDetailses.isEmpty()) {
            return drSignDayDetailses.get(0);
        } else {
            return null;
        }
    }

    @Override
    public Long save(DrSignDayDetails drSignDayDetails) {
        return super.save(drSignDayDetails);
    }

    /**
     * @Author guoyongxiang
     * @Date 2017年6月15日
     * @since 2.8.0
     * @param doctorId
     * @param gteDate
     * @return
     * @see IDrSignDayDetailsDao#getSignDateListCount(java.lang.Long,
     *      java.util.Date)
     */
    @Override
    public long getSignDateListCount(Long doctorId, Date gteDate) {
        BigInteger c = (BigInteger) super.getSQLQuery("select count(1) from dr_sign_day_details where doctor_id=? and sign_date>=?", doctorId,
                                                      gteDate).list().get(0);
        return Long.parseLong(c + "");
    }

    /**
     * @Author guoyongxiang
     * @Date 2017年6月15日
     * @since 2.8.0
     * @param doctorId
     * @param gteDate
     * @return
     * @see IDrSignDayDetailsDao#getSignDateList(java.lang.Long,
     *      java.util.Date)
     */
    @Override
    public List<Date> getSignDateList(Long doctorId, Date gteDate) {
        return super.findForAny("select signDate from DrSignDayDetails where doctorId=? and signDate>=?", doctorId, gteDate);
    }
}
