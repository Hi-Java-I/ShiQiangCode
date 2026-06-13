package com.naiterui.ehp.bs.doctor.dao.impl;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrContinuousSign;
import org.slf4j.LoggerFactory;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.utils.DoctorSignDateUtil;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrContinuousSignDao;

/**
 * Created by 王泽浩 on 2016/11/11.
 * 医生周签到信息汇总
 */
@Repository
public class DrContinuousSignDaoImpl extends DefaultBaseDaoImpl<DrContinuousSign, Long> implements IDrContinuousSignDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(DrContinuousSignDaoImpl.class);

    @Override
    public DrContinuousSign getByDoctorId(long doctorId) {
        String hql = " FROM DrContinuousSign WHERE doctorId = ?";
        List<DrContinuousSign> drContinuousSigns = super.find(hql, doctorId);
        DrContinuousSign drContinuousSign = null;
        if (drContinuousSigns != null && !drContinuousSigns.isEmpty()) {
            drContinuousSign = drContinuousSigns.get(0);
        }
        if (drContinuousSign == null) {
            drContinuousSign = new DrContinuousSign();
            drContinuousSign.setDoctorId(doctorId);// 医生ID
            drContinuousSign.setLastSignDate(null);// 上次签到时间
            drContinuousSign.setCreatedAt(new Timestamp(new Date().getTime()));// 创建时间
            drContinuousSign.setSignDay(0);// 默认0天
            drContinuousSign.setTotalPoint(0);// 默认0分
            LOGGER.info("[签到or补签] 医生第一次签到，初始化周汇总信息。医生ID:{} 签到时间:{}", doctorId, drContinuousSign.getCreatedAt());
        }

        return drContinuousSign;
    }

    @Override
    public void saveOrUpdate(DrContinuousSign drContinuousSign) {
        if (drContinuousSign != null) {
            super.saveOrUpdate(drContinuousSign);
        }
    }

    @Override
    public void updateClearInfo() {
        List<DrContinuousSign> drContinuousSigns = this.loadAll();
        for (DrContinuousSign drContinuousSign : drContinuousSigns) {
            LOGGER.info("清空连续签到数据，医生ID：{}", drContinuousSign.getDoctorId());
            Date lastSignDate = drContinuousSign.getLastSignDate();
            String toDay = DateUtil.formatDate(lastSignDate, DateUtil.DATE_FORMAT);
            boolean today = DoctorSignDateUtil.isToday(toDay);
            if (!today) {
                drContinuousSign.setSignDay(0);
                drContinuousSign.setTotalPoint(0);
                drContinuousSign.setLastSignDate(null);
                this.saveOrUpdate(drContinuousSign);
            }
        }
    }

    @Override
    public void updateClearSignDay() {
        String toDay = DateUtil.formatDate(new Date(), DateUtil.DATE_FORMAT);
        String yesterday = DoctorSignDateUtil.getYesterday();
        LOGGER.info("清空{}没有签到医生的连续签到天数", toDay);
        String sql = "update dr_continuous_sign dcs SET dcs.sign_day = 0 WHERE dcs.doctor_id NOT IN( SELECT dsdd.doctor_id FROM dr_sign_day_details dsdd WHERE dsdd.sign_date = ? ) AND dcs.last_sign_date != ?";
        this.executeSQL(sql, toDay, yesterday);
    }
}
