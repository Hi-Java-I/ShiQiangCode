package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

/**
 * Created by 王泽浩 on 2016/10/17.
 * 调取结算医院接口，返回的数据
 */
public class RequestEHospitalVo implements java.io.Serializable {
    /**
     * 状态码
     * 0：表示正常
     * 其余数值表示出现错误，该值对应ExceptionCode中定义的异常码
     */
    private int code;

    /**
     * 信息内容
     */
    private String msg;

    /**
     * 结算医院
     */
    private List<EHospitalVo> data;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public List<EHospitalVo> getData() {
        return data;
    }

    public void setData(List<EHospitalVo> data) {
        this.data = data;
    }
}
