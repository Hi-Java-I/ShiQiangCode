package com.naiterui.ehp.bs.emr.entity.mongo;

import java.util.Date;
import java.util.Optional;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bp.utils.date.DateUtil;

/**
 * 实体基本属性
 *
 * @author wangzehao
 * @date 2018/11/21 11:17 AM
 * @since 1.0.0
 */
@SuppressWarnings("WeakerAccess")
public abstract class BaseMedicalRecord implements java.io.Serializable {
    private static final long serialVersionUID = 1706865260308793769L;
    /**
     * <主键>
     */
    @Id
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String id;

    /**
     * 病历失效状态 0：正常 1：删除
     */
    private Integer invalid;
    /**
     * 病历失效时间
     */
    @JsonFormat(pattern = DateUtil.DATE_TIME)
    private Date invalidTime;
    /**
     * <创建时间>
     */
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private Date createAt;
    /**
     * <创建人>
     */
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private String createBy;
    /**
     * <修改时间>
     */
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private Date changeAt;
    /**
     * <修改人>
     */
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private String changeBy;

    public void initSave(String createBy) {
        this.setInvalid(MedicalRecord.INVALID_STATUS_NORMAL);
        this.setCreateAt(Optional.ofNullable(this.getCreateAt()).orElse(new Date()));
        this.setChangeAt(new Date());
        this.setCreateBy(createBy);
        this.setChangeBy(createBy);
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getInvalid() {
        return this.invalid;
    }

    public void setInvalid(Integer invalid) {
        this.invalid = invalid;
    }

    public Date getInvalidTime() {
        return this.invalidTime;
    }

    public void setInvalidTime(Date invalidTime) {
        this.invalidTime = invalidTime;
    }

    public Date getCreateAt() {
        return this.createAt;
    }

    public void setCreateAt(Date createAt) {
        this.createAt = createAt;
    }

    public String getCreateBy() {
        return this.createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getChangeAt() {
        return this.changeAt;
    }

    public void setChangeAt(Date changeAt) {
        this.changeAt = changeAt;
    }

    public String getChangeBy() {
        return this.changeBy;
    }

    public void setChangeBy(String changeBy) {
        this.changeBy = changeBy;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
