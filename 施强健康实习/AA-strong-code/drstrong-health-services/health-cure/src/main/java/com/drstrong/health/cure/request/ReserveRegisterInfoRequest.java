package com.drstrong.health.cure.request;

import lombok.Data;
import java.io.Serializable;

/**
 * @author aliangstory
 */
@Data
public class ReserveRegisterInfoRequest implements Serializable {

    /**
     * 医生名称
     */
    private String doctorName;

    /**
     * 患者名称
     */
    private String patientName;

    /**
     * 预约日期
     */
    private String reverseDate;

    /**
     * 预约时间类型: 上午/下午
     */
    private String reserveDateType;

    /**
     * 预约序号
     */
    private Integer reserveNum;
}
