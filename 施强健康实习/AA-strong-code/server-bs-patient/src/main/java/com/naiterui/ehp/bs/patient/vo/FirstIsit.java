package com.naiterui.ehp.bs.patient.vo;

/**
 * Created by 王泽浩 on 16/8/1.
 */
public class FirstIsit implements java.io.Serializable {

    /**
     * 患者初诊
     */
    public static final int IS_FIRSTISIT = 0;

    /**
     * 患者复诊
     */
    public static final int NOT_FIRSTISIT = 1;

    private static final long serialVersionUID = -5042722331731205348L;

    /**
     * 初诊复诊 0 初诊 1 复诊
     */
    private int firstisit;

    public FirstIsit(int firstisit) {
        this.firstisit = firstisit;
    }

    public int getFirstisit() {
        return this.firstisit;
    }

    public void setFirstisit(int firstisit) {
        this.firstisit = firstisit;
    }

    @Override
    public String toString() {
        return "FirstIsit{" + "firstisit=" + this.firstisit + '}';
    }
}
