package com.drstrong.health.third.party.model.push.getui.request;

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

/**
 * @author huangpeng
 * @description BacklogGeTuiPayloadInfo
 * @since 2025/6/12
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("待办个推通知信息消息体")
public class BacklogGeTuiPayloadInfo implements Serializable {

    public static final long serialVersionUID = -1L;

    @ApiModelProperty("通知类型")
    private Integer type;

    @ApiModelProperty("待办通知补充信息")
    private BacklogGeTuiPayloadExtra extra;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("待办通知补充信息")
    public static class BacklogGeTuiPayloadExtra implements Serializable {

        @ApiModelProperty("待办ID")
        private Long backlogId;

        @ApiModelProperty("待办业务ID")
        private Long businessId;

        @ApiModelProperty("待办类型")
        private Integer businessType;

        @ApiModelProperty("关联业务的类型(预病历): 1-西药处方 2-中药处方")
        private Integer businessRelationType;

        @ApiModelProperty("待办标题")
        private String backlogTitle;

        @ApiModelProperty("待办内容")
        private String backlogContent;

        @ApiModelProperty("待办跳转URL")
        private String backlogUrl;

        @ApiModelProperty("待办备注")
        private String remark;

        @ApiModelProperty("待办创建时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
        private Date createTime;
    }


}
