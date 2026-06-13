package com.drstrong.health.eventcenter.maxwel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * MaxWell 基础
 *
 * @author liuqiuyi
 * @date 2022/12/23 15:14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MaxwellMqBaseMode implements Serializable {

    private static final long serialVersionUID = 7756144237546133902L;

    /**
     * 数据库名
     */
    private String database;

    /**
     * 表名
     */
    private String table;

    /**
     * 数据库操作类型：insert、update、delete
     */
    private String type;

    /**
     * 数据库操作时间戳
     */
    private Long ts;

    /**
     * 事务id
     */
    private Long xid;

    /**
     * 事务在binlog中的偏移量
     */
    private Long xoffset;

    /**
     * 事务提交状态
     */
    private Boolean commit;

    /**
     * 表数据模型
     */
    private List<Map<String,Object>> data;

    /**
     * 旧数据
     */
    private List<Map<String,Object>> old;
}