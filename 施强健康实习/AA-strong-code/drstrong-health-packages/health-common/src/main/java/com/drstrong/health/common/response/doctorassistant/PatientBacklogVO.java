package com.drstrong.health.common.response.doctorassistant;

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

/**
 * @author huangpeng
 * @description PatientBacklogVO
 * @since 2025/8/1
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者待办信息")
public class PatientBacklogVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("待办ID")
    private Long id;

    @ApiModelProperty("待办所属患者ucid")
    private Long ucOwnerId;

    @ApiModelProperty("待办类型")
    private Integer businessType;

    @ApiModelProperty("待办状态")
    private Integer backlogStatus;

    @ApiModelProperty("待办业务ID")
    private String businessId;

    /**
     *  就诊人ID
     */
    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("待办标题")
    private String backlogTitle;

    @ApiModelProperty("待办内容")
    private String backlogContent;

    @ApiModelProperty("待办备注")
    private String remark;

    @ApiModelProperty("待办完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime completeTime;

    @ApiModelProperty("待办失效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime expiredTime;

    @ApiModelProperty("待办创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createdAt;


}
