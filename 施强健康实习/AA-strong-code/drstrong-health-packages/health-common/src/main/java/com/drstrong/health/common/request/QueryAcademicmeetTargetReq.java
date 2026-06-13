package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhangzhenwu
 * @description
 * @since 2025/10/21
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryAcademicmeetTargetReq implements Serializable {

    @ApiModelProperty("学术会议申请ID")
    private Long acId;

    @ApiModelProperty("学术会议申请ID列表")
    private List<Long> acIds;

    @ApiModelProperty("数据库")
    private String database;

}
