package com.drstrong.health.im.domain.vo;

import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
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
 * @description WaitForReplyInfoVO
 * @since 2025/6/14
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生工作台待回复会话信息")
public class WaitForReplyInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    public static final Integer CONVERSATION_TYPE_DOCTOR_TEAM = 1;

    @ApiModelProperty("会话类型(0-群聊会话,1-医生团队待接诊会话)")
    @Builder.Default
    private Integer conversationType = 0;

    @ApiModelProperty("普通群聊会话")
    private GroupInfoVO groupInfoVO;

    @ApiModelProperty("医生团队待接诊会话信息")
    private DoctorReplyConsultInfo doctorReplyConsultInfo;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("医生团队待接诊会话信息")
    public static class DoctorReplyConsultInfo implements Serializable {

        private static final long serialVersionUID = -1L;

        @ApiModelProperty("待办ID")
        private Long backlogId;

        @ApiModelProperty("待办内容")
        private String backlogContnet;

        @ApiModelProperty("患者ucid")
        private Long patientUcId;

        @ApiModelProperty("患者姓名")
        private String patientName;

        @ApiModelProperty("患者年龄")
        private Integer patientAge;

        @ApiModelProperty("患者性别(0-女,1-男)")
        private Integer patientGender;

        @ApiModelProperty("患者头像")
        private String patientHeadUrl;

        @ApiModelProperty("参加的项目名称")
        private String joinProjectName;

        @ApiModelProperty("问诊倒计时剩余毫秒数")
        private Long leftMilliseconds;

        @ApiModelProperty("创建时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date createTime;

        @ApiModelProperty("医患加入项目标签信息")
        private List<UserJoinProjectInfoVO.ProjectInfoVO> doctorPatientProjectLabelInfoList;
    }

}
