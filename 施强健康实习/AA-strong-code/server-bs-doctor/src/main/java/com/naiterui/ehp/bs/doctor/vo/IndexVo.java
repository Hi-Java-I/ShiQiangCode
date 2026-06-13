package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

/*
 * 首页
 */
public class IndexVo {

    // 医生id
    private long doctorId;
    // 医生名称
    private String doctorName;
    // 医生图像
    private String headerImageUrl;
    // 配物经济域名
    private String econmicUrl;
    // 私人消息
    private long paInfoCount;
    // 咨询量(前端记录)
    // 总积分
    private long totalPoint;
    // 新增积分
    private long addPoint;
    // 粉丝数
    private long fansCount;
    // 新增粉丝
    private long addFans;
    // 好评
    private long goodEval;
    // 新增好评
    private long addGoodEval;
    // 医生私人助理
    private PA pa;
    // 医生周统计信息
    private List<WeekCountVo> weekCount;
    // 用户是否审核通过0未审核通过，1审核通过
    private int status;

    // 新增患者数(前端提供)

    public long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getHeaderImageUrl() {
        return headerImageUrl;
    }

    public void setHeaderImageUrl(String headerImageUrl) {
        this.headerImageUrl = headerImageUrl;
    }

    public long getPaInfoCount() {
        return paInfoCount;
    }

    public void setPaInfoCount(long paInfoCount) {
        this.paInfoCount = paInfoCount;
    }

    public long getTotalPoint() {
        return totalPoint;
    }

    public void setTotalPoint(long totalPoint) {
        this.totalPoint = totalPoint;
    }

    public long getAddPoint() {
        return addPoint;
    }

    public void setAddPoint(long addPoint) {
        this.addPoint = addPoint;
    }

    public long getFansCount() {
        return fansCount;
    }

    public void setFansCount(long fansCount) {
        this.fansCount = fansCount;
    }

    public long getAddFans() {
        return addFans;
    }

    public void setAddFans(long addFans) {
        this.addFans = addFans;
    }

    public long getGoodEval() {
        return goodEval;
    }

    public void setGoodEval(long goodEval) {
        this.goodEval = goodEval;
    }

    public long getAddGoodEval() {
        return addGoodEval;
    }

    public void setAddGoodEval(long addGoodEval) {
        this.addGoodEval = addGoodEval;
    }

    public PA getPa() {
        return pa;
    }

    public void setPa(PA pa) {
        this.pa = pa;
    }

    public List<WeekCountVo> getWeekCount() {
        return weekCount;
    }

    public void setWeekCount(List<WeekCountVo> weekCount) {
        this.weekCount = weekCount;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getEconmicUrl() {
        return econmicUrl;
    }

    public void setEconmicUrl(String econmicUrl) {
        this.econmicUrl = econmicUrl;
    }

}
