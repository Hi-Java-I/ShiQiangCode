package com.drstrong.health.common.vo.cure;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName CureReserveDateVO
 * @Description
 * @Author xuchenkang
 * @Date 2024/12/4 17:37
 */
@Data
public class CureReserveDateVO implements Serializable {
    private static final long serialVersionUID = 202412041737523523L;

    private Date limitCureDate;

    private Date defaultCureDate;

    /**
     * 返回当前时间戳字段
     */
    private Long currentTimestamp = System.currentTimeMillis();
}
