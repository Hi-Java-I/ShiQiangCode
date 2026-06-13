package com.naiterui.ehp.bs.doctor.vo.video;

import java.io.Serializable;
import java.util.List;

import com.naiterui.ehp.bs.doctor.prodocl.CustomSetting;
import com.naiterui.ehp.bs.doctor.prodocl.resverse.WeekTimeSettings;

public class DrReservesDetailVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -5295684720998039709L;
    /**
     * 医生id：<code>doctorId</code>
     */
    private Long doctorId;
    /**
     * 周循环设置：<code>weeklyCycle</code>
     */
    private List<String> weeklyCycle;
    /**
     * 自定义设置：<code>customSettings</code>
     */
    private List<CustomSetting> customSettings;

    /**
     * 系统时间 年-月-日 时:分:秒：<code>currentDate</code>
     */
    private String currentDate;
    /**
     * 按周处理出诊设置，结合循环以及自定义设置处理后数据：<code>weekTimeSettings</code>
     */

    private List<WeekTimeSettings> weekTimeSettings;

    public DrReservesDetailVO() {

    }

    /**
     * 创建某医生视频设置详情
     * 构造函数
     * @param doctorId
     */
    public DrReservesDetailVO(Long doctorId) {
        this.doctorId = doctorId;
    }

    /**
     * @return Long 取得域 doctorId 的方法。
     */
    public Long getDoctorId() {
        return doctorId;
    }

    /**
     * @param doctorId 对域 doctorId 的设置方法.
     */
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    /**
     * @return List<String> 取得域 weeklyCycle 的方法。
     */
    public List<String> getWeeklyCycle() {
        return weeklyCycle;
    }

    /**
     * @param weeklyCycle 对域 weeklyCycle 的设置方法.
     */
    public void setWeeklyCycle(List<String> weeklyCycle) {
        this.weeklyCycle = weeklyCycle;
    }

    /**
     * @return List<CustomSetting> 取得域 customSettings 的方法。
     */
    public List<CustomSetting> getCustomSettings() {
        return customSettings;
    }

    /**
     * @param customSettings 对域 customSettings 的设置方法.
     */
    public void setCustomSettings(List<CustomSetting> customSettings) {
        this.customSettings = customSettings;
    }

    /**
     * @return String 取得域 currentDate 的方法。
     */
    public String getCurrentDate() {
        return currentDate;
    }

    /**
     * @param currentDate 对域 currentDate 的设置方法.
     */
    public void setCurrentDate(String currentDate) {
        this.currentDate = currentDate;
    }

    /**
     * @return List<WeekTimeSettings> 取得域 weekTimeSettings 的方法。
     */
    public List<WeekTimeSettings> getWeekTimeSettings() {
        return weekTimeSettings;
    }

    /**
     * @param weekTimeSettings 对域 weekTimeSettings 的设置方法.
     */
    public void setWeekTimeSettings(List<WeekTimeSettings> weekTimeSettings) {
        this.weekTimeSettings = weekTimeSettings;
    }

}
