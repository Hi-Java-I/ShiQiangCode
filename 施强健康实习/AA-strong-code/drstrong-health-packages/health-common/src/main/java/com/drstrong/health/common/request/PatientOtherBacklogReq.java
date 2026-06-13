package com.drstrong.health.common.request;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author huangpeng
 * @description PatientOtherBacklogReq
 * @since 2025/8/1
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者工作台【其他】待办请求对象")
public class PatientOtherBacklogReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 为空表示查询所有待办状态
     */
    @ApiModelProperty("待办状态(0:待处理,1:已处理,2:失效)")
    private Integer backlogStatus;

    @ApiModelProperty("患者UCID")
    private Long patientUcId;

    /**
     * 为空表示查询所有其他待办类型
     */
    @ApiModelProperty("待办类型")
    private Integer businessType;

    @ApiModelProperty("待办搜索开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date searchStartTime;

    @ApiModelProperty("待办搜索结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date searchEndTime;
}
