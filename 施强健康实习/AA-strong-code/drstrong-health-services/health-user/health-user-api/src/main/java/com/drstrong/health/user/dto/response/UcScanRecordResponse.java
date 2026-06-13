package com.drstrong.health.user.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2025/3/4 20:25
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("用户扫码信息")
public class UcScanRecordResponse implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("受邀者微信唯一标识")
    private String inviteeUnionId;

    @ApiModelProperty("来源标记")
    private Integer userSource;

    @ApiModelProperty("用户扫码时间")
    private Date scanTime;

    @ApiModelProperty("绑定医生ucId")
    private Long doctorUcId;

    @ApiModelProperty("备注")
    private String remarks;
}
