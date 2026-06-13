package com.naiterui.ehp.bs.recommend.vo.require;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @ClassName: ImPaidRetVo
 * @Description: 求药调用im响应
 * @author: chengqiang
 * @date: 2018年8月10日 下午5:23:12
 */
@ApiModel(value = "ImPaidRetVo", description = "提交购药申请响应vo")
public class ImPaidRetVo implements Serializable {

    /**
     * @fieldName: serialVersionUID
     * @fieldType: long
     */
    private static final long serialVersionUID = 1L;

    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /**
     * 医生咨询费
     */
    @ApiModelProperty(value = "咨询费")
    private Integer consultCost;

    /**
     * 是否收费
     */
    @ApiModelProperty(value = "是否收费")
    @JsonIgnore
    private boolean paidFlag;

    /**
     * 求药ID
     */
    @ApiModelProperty(value = "求药ID")
    private Long requireId;

    /**
     * 响应码-记录im返回响应码
     */
    @JsonIgnore
    private int code;

    /**
     * 响应信息-记录im返回响应信息
     */
    @JsonIgnore
    private String msg;

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Integer getConsultCost() {
        return consultCost;
    }

    public void setConsultCost(Integer consultCost) {
        this.consultCost = consultCost;
    }

    public boolean isPaidFlag() {
        return paidFlag;
    }

    public void setPaidFlag(boolean paidFlag) {
        this.paidFlag = paidFlag;
    }

    public Long getRequireId() {
        return requireId;
    }

    public void setRequireId(Long requireId) {
        this.requireId = requireId;
    }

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


    @Override
    public String toString() {
        return "ImPaidRetVo [doctorName=" + doctorName + ", consultCost=" + consultCost + ", paidFlag=" + paidFlag
                + ", requireId=" + requireId + ", code=" + code + ", msg=" + msg + "]";
    }

}
