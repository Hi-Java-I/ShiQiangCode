package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

/**
 * 饮酒状况
 *

 * @since 2.16
 */
@Data
public class MDrink implements Serializable {

    /**
     * 未戒酒
     */
    public static final int DRINK_STATUS_YES = 0;
    /**
     * 已戒酒
     */
    public static final int DRINK_STATUS_NO = 1;
    /**
     * 饮酒频率0：从不； 1：偶尔；2；经常；3：每天
     */
    public static final int DRINK_FREQUENCY_NO = 0;
    /**
     * 饮酒频率0：从不； 1：偶尔；2；经常；3：每天
     */
    public static final int DRINK_STATUS_SOMETIME = 1;
    /**
     * 饮酒频率0：从不； 1：偶尔；2；经常；3：每天
     */
    public static final int DRINK_STATUS_OFTEN = 2;
    /**
     * 饮酒频率0：从不； 1：偶尔；2；经常；3：每天
     */
    public static final int DRINK_STATUS_EVERYDAY = 3;
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -7268773156303987903L;
    /**
     * 饮酒频率0：从不； 1：偶尔；2；经常；3：每天
     */
    private Integer frequency;
    /**
     * <日饮酒量>
     */
    private String perdayNum;
    /**
     * <开始饮酒年龄>
     */
    private String drinkStart;
    /**
     * <戒酒年龄>
     */
    private String stopAge;
    /**
     * <饮酒状态：0未戒酒；1已戒酒>
     */
    private String drinkStatus;
    /**
     * <酒类>
     */
    private MSelectOrOthers wines;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}