package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhangzhenwu
 */
@Accessors(chain = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImPreAuditMsgDTO implements Serializable {

    @ApiModelProperty(value = "消息id")
    private Long msgId;

    @ApiModelProperty("治疗方案审核状态")
    private Integer auditStatus;

    @ApiModelProperty("复诊预约ID")
    private Long reserveId;

    @ApiModelProperty("子实例信息")
    private List<ChildPrescriptionInstanceInfo> childPrescriptionInstanceInfos;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ChildPrescriptionInstanceInfo {

        @ApiModelProperty(value = "处方实例ID")
        private Long recommendId;

        @ApiModelProperty(value = "编码")
        private String serialNumber;

        @ApiModelProperty(value = "处方类型(1西药 2中药 3健康辅助方)")
        private Integer recomType;

        @ApiModelProperty(value = "来源类型:1协定方")
        private Integer sourceType;

    }

}
