package com.naiterui.ehp.bs.emr.entity.mongo;

import java.io.Serializable;
import java.util.List;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 病历推荐信息
 *
 * @author wangzehao
 */
@SuppressWarnings("unused")
public class MedicalRecordRecom implements Serializable {

    /**
     * 推荐失效状态 正常 0
     */
    public static final int INVALID_STATUS_NORMAL = 0;
    /**
     * 推荐失效状态 失效 1
     */
    public static final int INVALID_STATUS_INVALID = 1;
    private static final long serialVersionUID = 749704160348545086L;
    /**
     * 推荐id
     */
    private Long recommendId;

    /**
     * 推荐删除状态 0：正常 1：删除
     */
    private Integer invalid;

    /**
     * 联合处方父编号
     */
    private String unionPreParentSn;

    /**
     * 联合处方子实例id
     */
    private List<Long> unionPreInstanceId;



    public Long getRecommendId() {
        return this.recommendId;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

    public Integer getInvalid() {
        return this.invalid;
    }

    public void setInvalid(Integer invalid) {
        this.invalid = invalid;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
