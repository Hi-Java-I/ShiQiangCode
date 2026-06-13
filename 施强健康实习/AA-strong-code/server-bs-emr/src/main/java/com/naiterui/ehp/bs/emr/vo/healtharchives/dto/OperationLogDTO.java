package com.naiterui.ehp.bs.emr.vo.healtharchives.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Author zkp
 * @Date 2022/6/10 15:09
 **/

@ApiModel(value = "OperationLogDTO", description = "操作日志 DTO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OperationLogDTO {


    @ApiModelProperty(value = "日志表 id")
    private String id;

    @ApiModelProperty(value = "患者 id")
    private Long businessId;

    @ApiModelProperty(value = "操作人 Id")
    private String createdById;

    @ApiModelProperty(value = "操作人 对应的医生 id")
    private String createdBy;

    @ApiModelProperty(value = "操作时间")
    private Date createdAt;




    @Data
    @Builder
    @ApiModel(value = "日志详情")
    public static class LogDetail{
        @ApiModelProperty(value = "记录数据 id（如 病历 id、患者档案 id、检查单 id 等）")
        private String dataId;

        @ApiModelProperty(value = "主题")
        private String theme;

        @ApiModelProperty(value = "主题类型标识")
        private String themeType;

        @ApiModelProperty(value = "用户角色")
        private Integer userType;

        @ApiModelProperty(value = "操作人动作")
        private String operation;

        @ApiModelProperty(value = "主诉")
        private String mainComplaint;

        @ApiModelProperty(value = "病历图片")
        private List<String> imgUrls;

        @ApiModelProperty(value = "诊断 （，分隔）")
        private String diagnosisNameList;

        @ApiModelProperty(value = "小结内容")
        private String content;
    }

}
