package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/3/11 16:38
 * @ClassName: DoctorAuditRecordLogRequest
 * @Description : 医生审核日志请求类
 */
@Data
@ApiModel(value = "DoctorHospitalMappingRequest", description = "医生审核日志请求类")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorAuditRecordLogRequest {

    @ApiModelProperty("医生ID列表")
    private List<Long> doctorIdList;

    @ApiModelProperty("审核类型，认证/备案，目前都是认证")
    private Integer auditType;

    @ApiModelProperty("审核状态")
    private List<Integer> auditStatusList;
}
