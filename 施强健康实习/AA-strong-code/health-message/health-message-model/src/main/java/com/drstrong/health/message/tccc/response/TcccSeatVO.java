package com.drstrong.health.message.tccc.response;

import lombok.Data;
import java.io.Serializable;

/**
 * @author chengliangliang
 */
@Data
public class TcccSeatVO implements Serializable {

    /**
     * 坐席对应的手机号码
     */
    private String seatMobile;

    /**
     * 坐席对应的erpId档案号
     */
    private String seatErpId;

    /**
     * 坐席类型
     */
    private Integer seatType;

    /**
     * 坐席对应的名称
     */
    private String seatName;

    /**
     * 坐席对应的中台ucUserId
     */
    private String seatUcUserId;

    /**
     * 坐席注册对应的邮箱
     */
    private String seatEmail;

    /**
     * tccc的appId
     */
    private Long appId;

}
