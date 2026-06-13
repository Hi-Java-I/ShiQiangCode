package com.drstrong.health.common.dto.im;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description SendDelayMsgByAdminDTO
 * @since 2024/11/18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("发送系统消息监控的消息体")
public class AdminMsgSendMonitoringDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty("患者UCID")
    private Long ucPatientId;

    @ApiModelProperty("指定发送消息的群ID")
    private String groupId;

    @ApiModelProperty("系统消息体")
    @NotEmpty(message = "系统消息体不能为空")
    private String content;

    @ApiModelProperty("延迟消息判断的指定群类型")
    @NotNull(message = "延迟消息判断的指定群类型不能为空")
    private List<Integer> checkGroupTypeList;

    @ApiModelProperty("监控时间(秒)【发系统消息前需要检测群聊消息的时间,默认三小时】")
    @Builder.Default
    private Long monitoringSeconds = 3 * 60 * 60L;

    /**
     * 例如需要设置 21:30 ~ 8:30 为免打扰时间,需进行如下参数设置:
     * notdisturbFlag = True
     * notdisturbStartHour = 21
     * notdisturbStartMinutes = 30
     * notdisturbEndHour = 8
     * notdisturbEndMinutes = 30
     */
    @ApiModelProperty("免打扰设置")
    @Builder.Default
    private Boolean notdisturbFlag = Boolean.FALSE;

    @ApiModelProperty("免打扰开始时间(小时)")
    @Builder.Default
    private Integer notdisturbStartHour = 22;

    @ApiModelProperty("免打扰开始时间(分)")
    @Builder.Default
    private Integer notdisturbStartMinutes = 0;

    @ApiModelProperty("免打扰结束时间(小时)")
    @Builder.Default
    private Integer notdisturbEndHour = 8;

    @ApiModelProperty("免打扰结束时间(分)")
    @Builder.Default
    private Integer notdisturbEndMinutes = 0;

    @ApiModelProperty("免打扰时间间隔天数")
    @Builder.Default
    private Integer intervalDays = 1;

    /**
     * 用于发完消息自定义的业务逻辑,例如:
     * callBackUrl: https://apitest4.drstrong.cn/health-recommend/inner/accept/signForMsg/delay/callback-1
     * businessJSON: JSON 字符串
     */
    @ApiModelProperty("回调URL")
    private String callBackUrl;

    @ApiModelProperty("业务参数,回调携带")
    private String businessJSON;
}
