package com.naiterui.ehp.bs.emr.entity.mongo;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 家族病史
 *

 * @since 2.16
 */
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

    public Integer getMember() {
        return this.member;
    }

    public void setMember(Integer member) {
        this.member = member;
    }

    public MSelectOrOthers getDisease() {
        return this.disease;
    }

    public void setDisease(MSelectOrOthers disease) {
        this.disease = disease;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
