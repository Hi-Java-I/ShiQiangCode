package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;


import java.io.Serializable;
import java.util.Date;



/**
 * 医生备案结构关系实体
 * @author Amber
 * @since 1.0.0
 */
@Data
@TableName("dr_record_relation")
public class DrRecordRelation implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 6453658207955964907L;
    /**
     * 主键：<code>id</code>
     */
    private Long id;
    /**
     * 医生id：<code>doctorId</code>
     */
    private Long doctorId;
    /**
     * 机构id：<code>agencyId</code>
     */
    private Integer agencyId;

    /**
     * 创建时间：<code>createdAt</code>
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间：<code>changedAt</code>
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    private Integer version;


    @Override
    public String toString() {
    	return ToStringBuilder.reflectionToString(this);
    }
}
