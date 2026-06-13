package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/3/18 14:37
 * @ClassName: SendScaleResultMsgRequest
 * @Description : 发送量表消息请求类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendScaleResultMsgRequest {

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("BD用户中心ID")
    private Long bdUcUserId;

    @ApiModelProperty("量表记录")
    private ActivityRecordResponse userScaleRecordInfo;

}
