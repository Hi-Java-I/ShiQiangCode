package com.drstrong.health.common.vo.cure;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName CureSkipReserveDateVO
 * @Description
 * @Author xuchenkang
 * @Date
 */
@Data
public class CureSkipReserveDateVO implements Serializable {
    private static final long serialVersionUID = 202501201121523523L;

    /**
     * 允许日期
     */
    private Date skipReserveDate;
}
