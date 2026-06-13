package com.drstrong.health.common.vo.scale;

import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2025/10/14 15:38
 * @ClassName: SurveySendParamVO
 * @Description : 量表发送参数VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("量表发送参数VO类")
public class SurveySendParamVO {

    @ApiModelProperty("量表发送对象")
    private List<SendSurveyVO> surveyVOList;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("发送时间")
    private Long sendTime;

    @ApiModelProperty(value = "健康管家ID")
    private Long businessId;

    @ApiModelProperty(value = "pc医助ID")
    private Long assistantId;

    @ApiModelProperty("发送人id")
    private Long sendPersonId;

    @ApiModelProperty("发送人类型")
    private Integer sendPersonType;

    @ApiModelProperty(value = "群聊id")
    private String groupId;

    public void fillSurveySendParamVO(){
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
