package com.naiterui.ehp.bs.doctor.vo.reservation.crm;

import java.util.Date;

import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;

/**
 * Created by 王泽浩 on 16/7/28.
 * 视频订单
 */
public class VideoOrder implements java.io.Serializable {

    private static final long serialVersionUID = -2285702287511503006L;
    /**
     * 签名【MD5(订单号+标识)】
     */
    private String sign;
    /**
     * 订单号
     */
    private String orderid;
    /**
     * 订单状态
     */
    private Integer orderStatus;
    /**
     * 时间戳用于判断状态顺序
     */
    private String timestamp;
    private Order order;

    public VideoOrder() {
    }

    public VideoOrder(String orderid, Integer orderStatus, Order order) {
        this.sign = MD5.md5(orderid + ConfigUtil.getString("reservation.refund.service.order.md5"));
        this.orderid = orderid;
        this.orderStatus = orderStatus;
        this.order = order;
        this.timestamp = DateUtil.formatDate(new Date(), DateUtil.DATE_TIME_FORMAT);
    }

    public String getSign() {
        return this.sign;
    }

    public VideoOrder setSign(String sign) {
        this.sign = sign;
        return this;
    }

    public String getOrderid() {
        return this.orderid;
    }

    public VideoOrder setOrderid(String orderid) {
        this.orderid = orderid;
        return this;
    }

    public Integer getOrderStatus() {
        return this.orderStatus;
    }

    public VideoOrder setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
        return this;
    }

    public String getTimestamp() {
        return this.timestamp;
    }

    public VideoOrder setTimestamp(String timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public VideoOrder setOrder(Order order) {
        this.order = order;
        return this;
    }
}
