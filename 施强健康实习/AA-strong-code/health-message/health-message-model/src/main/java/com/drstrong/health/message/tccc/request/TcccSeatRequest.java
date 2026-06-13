package com.drstrong.health.message.tccc.request;

import lombok.Data;
import java.io.Serializable;

/**
 * @author chengliangliang
 */
@Data
public class TcccSeatRequest implements Serializable {

    /**
     * 坐席类型 3:BD  4:医助
     */
    private String seatType;

    /**
     * 坐席ucUserId
     */
    private Long  seatUcUserId;
}
