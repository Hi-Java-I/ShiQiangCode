package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

/**
 * 家族病史
 *

 * @since 2.16
 */
@Data
public class MFamilyDisease implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1952739761899672926L;
    /**
     * 成员关系：0：父亲；1：母亲；2：兄弟姐妹；3：子女
     */
    private Integer member;

    private MSelectOrOthers disease;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
