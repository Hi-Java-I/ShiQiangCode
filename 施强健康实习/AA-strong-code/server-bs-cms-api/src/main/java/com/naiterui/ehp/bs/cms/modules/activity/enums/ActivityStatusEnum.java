package com.naiterui.ehp.bs.cms.modules.activity.enums;

/**
 * 活动状态
 */
public enum ActivityStatusEnum {

    NOT_START(0, "未开始"),
    IN_PROGRESS(1, "进行中"),
    FINISHED(2, "已结束"),
    OFF(3, "已下架");
    private Integer status;
    private String desc;

    ActivityStatusEnum(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }


}
