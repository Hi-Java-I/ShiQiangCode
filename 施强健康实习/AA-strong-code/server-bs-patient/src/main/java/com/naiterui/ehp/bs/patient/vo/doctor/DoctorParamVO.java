package com.naiterui.ehp.bs.patient.vo.doctor;

import java.io.Serializable;

/**
 * B2C根据患者unioneId查询关注私人医生列表接口参数

 * @version 2016年4月21日 下午3:18:04 by linhf
 */
public class DoctorParamVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -607222444838584695L;
    /**
     * 患者unionId
     */
    private String unionId;
    /**
     * 页码
     */
    private int page;
    /**
     * 每页数量
     */
    private int num;
    private String sign;

    public String getUnionId() {
        return this.unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    public int getPage() {
        return this.page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getNum() {
        return this.num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public String getSign() {
        return this.sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    @Override
    public String toString() {
        return "DoctorParamVO{" + "unionId='" + this.unionId + '\'' + ", page=" + this.page + ", num=" + this.num + ", sign='" + this.sign + '\''
                + '}';
    }
}
