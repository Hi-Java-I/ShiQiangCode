package com.naiterui.ehp.bs.doctor.prodocl;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 医生视频出诊设置实体
 * @author Amber
 * @since 1.0.0
 */
public class DrReserveSetting implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 7527366193682301206L;
    /**
     * 可设置的预约时间起点
     */
    public static final int BEGIN_HOUR = 8;

    /**
     * 可设置的预约时间止点
     */
    public static final int END_HOUR = 22;

    /**
     * 预约时间点的时间间隔 单位：分钟
     */
    public static final int TIME_LONG = 30;

    /**
     * <主键>
     */
    @Id
    @JsonInclude(Include.NON_NULL)
    private String id;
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
     * 设置时间：<code>createdAt</code>
     */
    private Date createdAt;
    /**
     * 修改时间：<code>changedAt</code>
     */
    private Date changedAt;

    /**
     * @return String 取得域 id 的方法。
     */
    public String getId() {
        return id;
    }

    /**
     * @param id 对域 id 的设置方法.
     */
    public void setId(String id) {
        this.id = id;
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
     * @return Date 取得域 createdAt 的方法。
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * @param createdAt 对域 createdAt 的设置方法.
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * @return Date 取得域 changedAt 的方法。
     */
    public Date getChangedAt() {
        return changedAt;
    }

    /**
     * @param changedAt 对域 changedAt 的设置方法.
     */
    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

}
