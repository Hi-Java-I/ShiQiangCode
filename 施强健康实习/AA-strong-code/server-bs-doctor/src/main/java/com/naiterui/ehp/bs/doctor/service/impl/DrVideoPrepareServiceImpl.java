package com.naiterui.ehp.bs.doctor.service.impl;

import com.naiterui.ehp.bp.domain.video.DrVideoPrepareReserve;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrVideoPrepareDao;
import com.naiterui.ehp.bs.doctor.dao.mongo.DrReserveSettingDao;
import com.naiterui.ehp.bs.doctor.prodocl.DrReserveSetting;
import com.naiterui.ehp.bs.doctor.prodocl.resverse.TimeSetting;
import com.naiterui.ehp.bs.doctor.prodocl.resverse.VideoBookingSettingsService;
import com.naiterui.ehp.bs.doctor.prodocl.resverse.WeekTimeSettings;
import com.naiterui.ehp.bs.doctor.service.IDrSerItemsService;
import com.naiterui.ehp.bs.doctor.service.IDrVideoPrepareService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * 医生出诊信息预备数据，业务实现
 * @author Amber
 * @since 1.0.0
 */
@Service
public class DrVideoPrepareServiceImpl implements IDrVideoPrepareService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrVideoPrepareServiceImpl.class);

    @Autowired
    IDrVideoPrepareDao drVideoPrepareDao;
    @Autowired
    DrReserveSettingDao drReserveSettingDao;
    @Autowired
    IDrSerItemsService drSerItemsService;

    /**
     * 初始化第八天预备数据，针对开启视频咨询操作
     * @Author Amber
     * @Date 2016年8月9日
     * @since 1.0.0
     * @param doctorId
     * @param drReserveSetting
     * @see IDrVideoPrepareService#saveInitDrVideoPrepareInfo(java.lang.Long,
     *      DrReserveSetting)
     */
    @Override
    public void saveInitDrVideoPrepareInfo(Long doctorId, DrReserveSetting drReserveSetting) {
        try {
            // 医生id为空，或者医生与设置信息不符，不处理
            if (doctorId == null || (drReserveSetting != null && !drReserveSetting.getDoctorId().equals(doctorId))) {
                LOGGER.error("医生信息有误！doctorId {}, settingDoctor {}", doctorId, drReserveSetting == null ? null : drReserveSetting.getDoctorId());
                return;
            }
            // 医生视频时间设置信息为空时，数据库查询
            if (drReserveSetting == null) {
                drReserveSetting = drReserveSettingDao.queryReserveSetting(doctorId);
            }

            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_YEAR, Calendar.SATURDAY);
            savePrepareReserve(doctorId, drReserveSetting, c);
        } catch (Exception e) {
            
            LOGGER.error("医生预备信息更新失败！ doctorId {}", doctorId,e);
        }

    }


    /**
     * 初始化医生预备视频信息
     * DrVideoPrepareServiceImpl.savePrepareReserve()
     * @Author Amber
     * @Date 2016年8月6日
     * @since 1.0.0
     * @param doctorId
     * @param drReserveSetting
     * @param c
     */
    private void savePrepareReserve(Long doctorId, DrReserveSetting drReserveSetting, Calendar c) {
        try {
            // 默认整天不出诊
            int settingInfo = calcSettingInfoByDay(drReserveSetting, c, DrVideoPrepareReserve.DEFAULT_SETTING_INFO);

            // 以0点作为时间点记录
            c = DateUtil.getStartTime(c);

            // 初始化第8天数据
            int week = DateUtil.getWeekOfDate(c.getTime());
            DrVideoPrepareReserve prepareReserve = drVideoPrepareDao.getDrPrepareInfoByDay(doctorId, c.getTime());
            if (prepareReserve == null) {
                prepareReserve = new DrVideoPrepareReserve(doctorId, week, settingInfo, c.getTime());
            } else {
                prepareReserve.setSettingInfo(settingInfo);
            }
            drVideoPrepareDao.saveOrUpdate(prepareReserve);
        } catch (Exception e) {
            
            LOGGER.error("初始化医生备份信息失败！ doctorId {}", doctorId,e);
        }

    }


    /**
     * 根据医生出诊时间计算指定日期医生出诊设置详情
     * DrVideoPrepareServiceImpl.calcSettingInfoByDay()
     * @Author Amber
     * @Date 2016年8月9日
     * @since 1.0.0
     * @param drReserveSetting
     * @param c
     * @param orign
     * @return
     */
    private int calcSettingInfoByDay(DrReserveSetting drReserveSetting, Calendar c, int orign) {
        if (drReserveSetting == null) {
            return orign;
        }
        WeekTimeSettings weekTimeSettings = VideoBookingSettingsService.generateDaySettings(c);
        List<WeekTimeSettings> targetSettings = new ArrayList<>();
        targetSettings.add(weekTimeSettings);
        // 处理周循环设置
        VideoBookingSettingsService.markWeeklySettingsByDay(targetSettings, drReserveSetting.getWeeklyCycle());
        // 处理医生自定义设置
        VideoBookingSettingsService.markUserCustomSettings(targetSettings, drReserveSetting.getCustomSettings());

        // 当天出诊设置信息
        List<TimeSetting> timeSettings = weekTimeSettings.getTimeSettings();
        for (TimeSetting timeSetting : timeSettings) {
            if (timeSetting.getSelected() == TimeSetting.SELECTED_STATUE_CANCLE) {
                // 设置不出诊
                continue;
            }
            int index = VideoBookingSettingsService.calcTimepointIndexInWeekCycle(timeSetting.getTimepoint());
            orign = VideoBookingSettingsService.markBit(orign, index, false);
        }
        return orign;
    }


}
