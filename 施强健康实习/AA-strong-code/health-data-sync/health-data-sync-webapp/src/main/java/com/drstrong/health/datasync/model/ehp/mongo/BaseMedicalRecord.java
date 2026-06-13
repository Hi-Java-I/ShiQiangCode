package com.drstrong.health.datasync.model.ehp.mongo;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.Date;
import java.util.Optional;

@SuppressWarnings("WeakerAccess")
@Data
public abstract class BaseMedicalRecord implements Serializable {

    private static final long serialVersionUID = 5559896602526410397L;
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

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
