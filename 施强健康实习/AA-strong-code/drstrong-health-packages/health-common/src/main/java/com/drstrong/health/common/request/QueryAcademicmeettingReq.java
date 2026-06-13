package com.drstrong.health.common.request;

import com.drstrong.health.common.model.PageRequestDTO;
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
 * @since 2025/10/20
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryAcademicmeettingReq extends PageRequestDTO implements Serializable {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("申请人")
    private Long addUserId;

    @ApiModelProperty("不包含Id")
    private List<Long> excludeIds;

    @ApiModelProperty("数据库")
    private String database;

    @ApiModelProperty("会议类型")
    private List<String> typeSnList;

    @ApiModelProperty("会议审批状态")
    private Integer wfState;

    @ApiModelProperty("关联纪要:1关联")
    private Integer relatedMinutes;

    @ApiModelProperty("ehp库")
    private String ehpDatabase;

}
