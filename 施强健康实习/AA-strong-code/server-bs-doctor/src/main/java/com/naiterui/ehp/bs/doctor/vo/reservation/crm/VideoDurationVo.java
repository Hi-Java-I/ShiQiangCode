package com.naiterui.ehp.bs.doctor.vo.reservation.crm;

import org.apache.commons.lang3.StringUtils;

import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;

/**
 * Created by 王泽浩 on 16/7/29.
 */
public class VideoDurationVo implements java.io.Serializable {

    private static final long serialVersionUID = 1807017552507970811L;

    /**
     * 签名
     */
    private String sign;

    /**
     * 订单号
     */
    private String orderid;

    /**
     * 视频开始时间
     */
    private String startTime;

    /**
     * 视频结束时间
     */
    private String endTime;

    /**
     * 时长
     */
    private String timeLength;

    /**
     * 防止重复数据
     */
    private Integer sessionId;

    public String getSign() {
        return this.sign;
    }

    public void setSign(String sign) {
        this.validator(sign);
        this.sign = sign;
    }

    public String getOrderid() {
        return this.orderid;
    }

    public void setOrderid(String orderid) {
        this.sign = MD5.md5(orderid + ConfigUtil.getString("reservation.refund.service.order.md5"));
        this.validator(this.sign);
        this.validator(orderid);
        this.orderid = orderid;
    }

    public String getStartTime() {
        return this.startTime;
    }

    public void setStartTime(String startTime) {
        this.validator(startTime);
        this.startTime = startTime;
    }

    public String getEndTime() {
        return this.endTime;
    }

    public void setEndTime(String endTime) {
        this.validator(endTime);
        this.endTime = endTime;
    }

    public String getTimeLength() {
        return this.timeLength;
    }

    public void setTimeLength(String timeLength) {
        this.validator(timeLength);
        this.timeLength = timeLength;
    }

    public Integer getSessionId() {
        return this.sessionId;
    }

    public void setSessionId(Integer sessionId) {
        if (sessionId == null) {
            throw new RuntimeException("参数不能为NULL");
        }
        this.sessionId = sessionId;
    }

    private void validator(String str) {
        if (StringUtils.isEmpty(str)) {
            throw new RuntimeException("参数不能为NULL");
        }

    }

    @Override
    public String toString() {
        return "VideoDurationVo{" + "sign='" + this.sign + '\'' + ", orderid='" + this.orderid + '\'' + ", startTime='" + this.startTime + '\'' + ", endTime='"
                + this.endTime + '\'' + ", timeLength='" + this.timeLength + '\'' + ", sessionId=" + this.sessionId + '}';
    }
}
