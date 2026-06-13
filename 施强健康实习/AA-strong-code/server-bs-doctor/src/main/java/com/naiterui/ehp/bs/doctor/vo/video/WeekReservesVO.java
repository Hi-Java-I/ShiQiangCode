package com.naiterui.ehp.bs.doctor.vo.video;

import java.io.Serializable;
import java.util.List;

public class WeekReservesVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 6642848661573459686L;
    /**
     * 周一：<code>monday</code>
     */
    private WeekDaySetting monday;
    /**
     * 周二：<code>tuesday</code>
     */
    private WeekDaySetting tuesday;
    /**
     * 周三：<code>wednesday</code>
     */
    private WeekDaySetting wednesday;
    /**
     * 周四：<code>thursday</code>
     */
    private WeekDaySetting thursday;
    /**
     * 周五：<code>friday</code>
     */
    private WeekDaySetting friday;
    /**
     * 周六：<code>saturday</code>
     */
    private WeekDaySetting saturday;
    /**
     * 周日：<code>sunday</code>
     */
    private WeekDaySetting sunday;

    /**
     * @return WeekDaySetting 取得域 monday 的方法。
     */
    public WeekDaySetting getMonday() {
        return monday;
    }

    /**
     * @param monday 对域 monday 的设置方法.
     */
    public void setMonday(WeekDaySetting monday) {
        this.monday = monday;
    }

    /**
     * @return WeekDaySetting 取得域 tuesday 的方法。
     */
    public WeekDaySetting getTuesday() {
        return tuesday;
    }

    /**
     * @param tuesday 对域 tuesday 的设置方法.
     */
    public void setTuesday(WeekDaySetting tuesday) {
        this.tuesday = tuesday;
    }

    /**
     * @return WeekDaySetting 取得域 wednesday 的方法。
     */
    public WeekDaySetting getWednesday() {
        return wednesday;
    }

    /**
     * @param wednesday 对域 wednesday 的设置方法.
     */
    public void setWednesday(WeekDaySetting wednesday) {
        this.wednesday = wednesday;
    }

    /**
     * @return WeekDaySetting 取得域 thursday 的方法。
     */
    public WeekDaySetting getThursday() {
        return thursday;
    }

    /**
     * @param thursday 对域 thursday 的设置方法.
     */
    public void setThursday(WeekDaySetting thursday) {
        this.thursday = thursday;
    }

    /**
     * @return WeekDaySetting 取得域 friday 的方法。
     */
    public WeekDaySetting getFriday() {
        return friday;
    }

    /**
     * @param friday 对域 friday 的设置方法.
     */
    public void setFriday(WeekDaySetting friday) {
        this.friday = friday;
    }

    /**
     * @return WeekDaySetting 取得域 saturday 的方法。
     */
    public WeekDaySetting getSaturday() {
        return saturday;
    }

    /**
     * @param saturday 对域 saturday 的设置方法.
     */
    public void setSaturday(WeekDaySetting saturday) {
        this.saturday = saturday;
    }

    /**
     * @return WeekDaySetting 取得域 sunday 的方法。
     */
    public WeekDaySetting getSunday() {
        return sunday;
    }

    /**
     * @param sunday 对域 sunday 的设置方法.
     */
    public void setSunday(WeekDaySetting sunday) {
        this.sunday = sunday;
    }

    public static WeekDaySetting instance() {
        return new WeekDaySetting();
    }

    /**
     * 一周当中每天的设置信息
     * @author Amber
     * @since 1.0.0
     */
    public static class WeekDaySetting implements Serializable{

        /**
         * 字段或域定义：<code>serialVersionUID</code>
         */
        private static final long serialVersionUID = -7270941613204761405L;
        /**
         * 日期：<code>date</code>
         */
        private String date;
        /**
         * 周几：<code>desc</code>
         */
        private String desc;
        /**
         * 出诊时间点列表：<code>selected</code>
         */
        private List<String> selected;
        /**
         * 视频预约节点：<code>reserveNodes</code>
         */
        private List<ReserveNode> reserveNodes;

        /**
         * @return List<ReserveNode> 取得域 reserveNodes 的方法。
         */
        public List<ReserveNode> getReserveNodes() {
            return reserveNodes;
        }

        /**
         * @param reserveNodes 对域 reserveNodes 的设置方法.
         */
        public void setReserveNodes(List<ReserveNode> reserveNodes) {
            this.reserveNodes = reserveNodes;
        }

        /**
         * @return String 取得域 date 的方法。
         */
        public String getDate() {
            return date;
        }

        /**
         * @param date 对域 date 的设置方法.
         */
        public void setDate(String date) {
            this.date = date;
        }

        /**
         * @return List<String> 取得域 selected 的方法。
         */
        public List<String> getSelected() {
            return selected;
        }

        /**
         * @param selected 对域 selected 的设置方法.
         */
        public void setSelected(List<String> selected) {
            this.selected = selected;
        }

        /**
         * @return String 取得域 desc 的方法。
         */
        public String getDesc() {
            return desc;
        }

        /**
         * @param desc 对域 desc 的设置方法.
         */
        public void setDesc(String desc) {
            this.desc = desc;
        }

    }

    /**
     * 医生可预约时间点
     * @author Amber
     * @since 1.0.0
     */
    public static class ReserveNode implements Serializable{
        /**
         * 字段或域定义：<code>serialVersionUID</code>
         */
        private static final long serialVersionUID = 1279540479706187884L;
        /**
         * 开始时间，格式：XX:XX ：<code>startAt</code>
         */
        private String startAt;
        /**
         * 结束时间, 格式: XX:XX ：<code>endAt</code>
         */
        private String endAt;
        /**
         * 类型 1：周循环；2：个性化：<code>type</code>
         */
        private Integer type;
        /**
         * 状态 1：可预约；2：已预约 ：<code>status</code>
         */
        private Integer status;

        /**
         * @return String 取得域 startAt 的方法。
         */
        public String getStartAt() {
            return startAt;
        }

        /**
         * @param startAt 对域 startAt 的设置方法.
         */
        public void setStartAt(String startAt) {
            this.startAt = startAt;
        }

        /**
         * @return String 取得域 endAt 的方法。
         */
        public String getEndAt() {
            return endAt;
        }

        /**
         * @param endAt 对域 endAt 的设置方法.
         */
        public void setEndAt(String endAt) {
            this.endAt = endAt;
        }

        /**
         * @return Integer 取得域 type 的方法。
         */
        public Integer getType() {
            return type;
        }

        /**
         * @param type 对域 type 的设置方法.
         */
        public void setType(Integer type) {
            this.type = type;
        }

        /**
         * @return Integer 取得域 status 的方法。
         */
        public Integer getStatus() {
            return status;
        }

        /**
         * @param status 对域 status 的设置方法.
         */
        public void setStatus(Integer status) {
            this.status = status;
        }

    }
}
