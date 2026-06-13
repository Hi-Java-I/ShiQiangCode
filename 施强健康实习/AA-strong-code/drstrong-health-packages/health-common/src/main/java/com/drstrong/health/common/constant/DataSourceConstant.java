package com.drstrong.health.common.constant;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/8 11:50
 */

@Data
public class DataSourceConstant implements Serializable {
    public static final String MASTER = "master";

    public static final String SLAVE = "slave";

    /**
     * 绩效管理库
     */
    public static final String PERFORMANCE_MANAGEMENT = "performance-management";

    /**
     * 大数据库
     */
    public static final String ANALYSE = "analyse";

    /**
     * 大数据clickhouse
     */
    public static final String CLICKHOUSE = "clickhouse";

}
