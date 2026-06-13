package com.naiterui.ehp.bs.doctor.vo.survey;

import com.drstrong.health.common.utils.UserUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * <pre>
 * 使用问卷参数
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/23 下午8:39
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UseSurveyParamVO implements Serializable {
    private static final long serialVersionUID = 3214122169347343202L;

    @ApiModelProperty(value = "问卷ID，发送单个量表使用")
    private Long surveyId;
    @ApiModelProperty(value = "问卷ID，批量发送量表使用")
    private List<Long> surveyIds;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "患者ID")
    private Long patientId;
    @ApiModelProperty(value = "发送时间")
    private Long sendTime;
    
    @ApiModelProperty(value = "健康管家ID")
    private Long businessId;

    @ApiModelProperty(value = "pc医助ID")
    private Long assistantId;

    @ApiModelProperty(value = "群聊id")
    private Long groupId;

    @ApiModelProperty(value = "处方笺")
    private String serialNumber;

    @ApiModelProperty(value = "是否临观")
    private Integer activityFlag;

    @ApiModelProperty("量表来源 null:默认 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访")
    private Integer surveySource;

    @ApiModelProperty("发送人id")
    private Long sendPersonId;

    @ApiModelProperty("发送人类型")
    private Integer sendPersonType;

    @ApiModelProperty(value = "量表类型 0-老量表 1-新量表（动态表单）")
    private Integer surveyType = 0;

    @ApiModelProperty(value = "项目编码")
    private String projectCode;

    @ApiModelProperty(value = "用户中心的用户id")
    private Long ucUserId;

    @ApiModelProperty(value = "用户类型：1患者、2医生、3销售、4医助")
    private Integer userType;

    @ApiModelProperty(value = "是否单病种随访 0：非单病种量表 1：单病种量表")
    private Integer followUpSurvey = 0;

    @ApiModelProperty(value = "是否免打扰")
    private Boolean ifNoDisturb = Boolean.FALSE;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

    public void fillUseSurveyParamVO(){
        if (Objects.isNull(this.sendPersonType)) {
            Integer role = UserUtil.getRole();
            this.setSendPersonType(role);
        }
        if (Objects.isNull(this.sendPersonId)) {
            Long userId = UserUtil.getUserId();
            this.setSendPersonId(userId);
        }
    }
}
