package com.drstrong.health.common.vo.cure;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName CureHolidayNameVO
 * @Description
 * @Author xuchenkang
 * @Date
 */
@Data
public class CureHolidayNameVO implements Serializable {
    private static final long serialVersionUID = 202501202029523523L;

    /**
     * 节假日名称
     */
    private String holidayName;
}
