package com.drstrong.health.third.party.model.followup.request;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class OrgConfigRequest implements Serializable {

    /**
     * 机构id
     */
    private Long loginUserId;

    /**
     * 配置编码
     */
    private String configCode;

    private List<String> configCodes;

    /**
     * 机构id
     */
    private Long orgId;

    /**
     * 机构id
     */
    private List<Long> orgIds;

    /**
     * 配置类型
     */
    private String configType;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置值
     */
    private List<String> configValues;
}
