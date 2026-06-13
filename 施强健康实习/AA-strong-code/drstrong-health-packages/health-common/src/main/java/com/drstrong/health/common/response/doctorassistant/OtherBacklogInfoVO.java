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
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description OtherBacklogInfoVO
 * @since 2025/5/8
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生工作台【其他】待办信息")
public class OtherBacklogInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("待办ID")
    private Long backlogId;

    @ApiModelProperty("待办类型")
    private Integer businessType;

    @ApiModelProperty("待办业务ID")
    private Long businessId;

    @ApiModelProperty("待办状态(0:待处理,1:已处理,2:失效)")
    private Integer backlogStatus;

    @ApiModelProperty("患者UCID")
    private Long patientUcId;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者性别:0-女,1-男")
    private Integer patientGender;

    @ApiModelProperty("待办标题")
    private String backlogTitle;

    @ApiModelProperty("加粗内容")
    private List<String> boldedContentList;

    @ApiModelProperty("待办内容")
    private String backlogContent;

    @ApiModelProperty("待办跳转链接")
    private String backlogUrl;

    @ApiModelProperty("待办创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date createTime;

    @ApiModelProperty("待办完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date completeTime;

    @ApiModelProperty("待办失效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date expiredTime;
}
