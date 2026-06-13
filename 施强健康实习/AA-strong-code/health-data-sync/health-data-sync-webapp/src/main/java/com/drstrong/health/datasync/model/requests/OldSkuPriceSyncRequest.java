package com.drstrong.health.datasync.model.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2024/10/29 16:05
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class OldSkuPriceSyncRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("白名单")
    private Set<String> whiteListSkuCodes;

    @ApiModelProperty("黑名单")
    private Set<String> blacklistSkuCodes;
}
