package com.drstrong.health.third.party.model.tccc.request;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * @author chengliangliang
 */
@Data
public class TcccDeleteUserSeatRequest implements Serializable {

    /**
     * 员工档案号列表
     */
    private List<String> staffSnList;

    /**
     * 坐席类型：3:销售bd 4:医生助手
     */
    private Integer seatType;
}
