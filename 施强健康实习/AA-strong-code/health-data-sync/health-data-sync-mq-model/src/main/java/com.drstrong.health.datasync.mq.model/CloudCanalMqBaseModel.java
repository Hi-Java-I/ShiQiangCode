package com.drstrong.health.datasync.mq.model;

import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 公共的 Canal 处理类
 *
 * @date 2022/11/11 10:19
 */
@Data
public class CloudCanalMqBaseModel implements IMqMessage,Serializable {
    private static final long serialVersionUID = -2331648389680808934L;

    public static final String INSERT = "INSERT";
    public static final String BOOTSTRAP_INSERT = "BOOTSTRAP-INSERT";
    public static final String UPDATE = "UPDATE";
    public static final String BOOTSTRAP_UPDATE = "BOOTSTRAP-UPDATE";
    public static final String DELETE = "DELETE";
    public static final String BOOTSTRAP_DELETE = "BOOTSTRAP-DELETE";

    /**
     * 手动设置的唯一 id,便于日志中打印
     */
    private String uniqueId;

    @NotBlank(message = "操作类型不能为空!")
    private String action;

    private List<Map<String,Object>> before;
    private int bid;
    private List<Map<String,Object>> data;
    private String db;
    private Map<String,Object> dbvaltype;
    private boolean ddl;
    private String entryType;
    private Long execTs;
    private Map<String,String>  jdbcType;
    private List<String> pks;
    private String schema;
    private Long sendts;
    private String sql;

    @NotBlank(message = "要操作的数据库表名不能为空!")
    private String table;

    /**
     * 通过该字段区分使用的业务场景
     */
    @NotBlank(message = "业务场景不能为空!")
    private String businessUniqueType;

    @Override
    public String getSerialNumber() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
