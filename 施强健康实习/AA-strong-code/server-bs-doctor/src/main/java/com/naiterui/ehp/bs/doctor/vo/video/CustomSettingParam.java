package com.naiterui.ehp.bs.doctor.vo.video;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 自定义设置时间参数
 * @author Amber
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomSettingParam {
    /**
     * 新增：<code>CHANGE_TYPE_ADD</code>
     */
    public static final int CHANGE_TYPE_ADD = 1;
    /**
     * 删除：<code>CHANGE_TYPE_CANCLE</code>
     */
    public static final int CHANGE_TYPE_CANCLE = 2;
    /**
     * 时间点毫秒值：<code>time</code>
     */
    private Long time;
    /**
     * 状态，0：未选中；1：已选中：<code>ststus</code>
     */
    private Integer selected;

    /**
     * 变动类型，1：新增自定义；2:取消自定义：<code>changeType</code>
     */
    private Integer changeType;

    /**
     * @return Long 取得域 time 的方法。
     */
    public Long getTime() {
        return time;
    }

    /**
     * @param time 对域 time 的设置方法.
     */
    public void setTime(Long time) {
        this.time = time;
    }

    /**
     * @return Integer 取得域 selected 的方法。
     */
    public Integer getSelected() {
        return selected;
    }

    /**
     * @param selected 对域 selected 的设置方法.
     */
    public void setSelected(Integer selected) {
        this.selected = selected;
    }

    /**
     * @return Integer 取得域 changeType 的方法。
     */
    public Integer getChangeType() {
        return changeType;
    }

    /**
     * @param changeType 对域 changeType 的设置方法.
     */
    public void setChangeType(Integer changeType) {
        this.changeType = changeType;
    }

    /**
     * 返回此时间点设置是否可预约
     * CustomSetting.canBook()
     * @Author Amber
     * @Date 2016年8月4日
     * @since 1.0.0
     * @return
     */
    public boolean canBook() {
        return this.selected == CHANGE_TYPE_ADD;
    }

    /**
     * 参数校验
     * CustomSettingParam.validate()
     * @Author Amber
     * @Date 2016年8月16日
     * @since 1.0.0
     * @return
     */
    public boolean validate() {
        return time != null && selected != null && (selected == 1 || selected == 0) && changeType != null && (changeType == 1 || changeType == 2);
    }
}
