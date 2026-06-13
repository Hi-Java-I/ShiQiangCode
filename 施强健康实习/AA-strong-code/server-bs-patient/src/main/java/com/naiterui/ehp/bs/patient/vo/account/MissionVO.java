package com.naiterui.ehp.bs.patient.vo.account;

import java.io.Serializable;

/**
 * 诊金任务VO
 * @author Amber
 * @since 1.0.0
 */
public class MissionVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -2110252748471546817L;
    /**
     * 完善个人信息：<code>completePersonal</code>
     */
    private String completePersonal;
    /**
     * 首次上传病例档案：<code>completeCaseFile</code>
     */
    private String completeCaseFile;
    /**
     * 下单：<code>placeOrder</code>
     */
    private String placeOrder;

    /**
     * @return String 取得域 completePersonal 的方法。
     */
    public String getCompletePersonal() {
        return completePersonal;
    }

    /**
     * @param completePersonal 对域 completePersonal 的设置方法.
     */
    public void setCompletePersonal(String completePersonal) {
        this.completePersonal = completePersonal;
    }

    /**
     * @return String 取得域 completeCaseFile 的方法。
     */
    public String getCompleteCaseFile() {
        return completeCaseFile;
    }

    /**
     * @param completeCaseFile 对域 completeCaseFile 的设置方法.
     */
    public void setCompleteCaseFile(String completeCaseFile) {
        this.completeCaseFile = completeCaseFile;
    }

    /**
     * @return String 取得域 placeOrder 的方法。
     */
    public String getPlaceOrder() {
        return placeOrder;
    }

    /**
     * @param placeOrder 对域 placeOrder 的设置方法.
     */
    public void setPlaceOrder(String placeOrder) {
        this.placeOrder = placeOrder;
    }

}
