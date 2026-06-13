package com.drstrong.health.third.party.tccc.response;

import lombok.Data;
import java.io.Serializable;

/**
 * @author chengliangliang
 */
@Data
public class TccDeleteStaffResponse implements Serializable {

    /**
     * 员工编号
     */
    private String staffSn;

    /**
     * 返回的响应消息
     */
    private String message;
}
