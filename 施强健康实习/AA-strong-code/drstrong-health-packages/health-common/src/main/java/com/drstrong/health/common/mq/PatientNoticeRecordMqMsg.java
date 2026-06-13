package com.drstrong.health.common.mq;

import com.drstrong.health.common.response.PatientNoticeRecordContentBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("患者通知MQ消息")
public class PatientNoticeRecordMqMsg extends BaseMessage {

    /** 通知类型（枚举值，对应 PatientNoticeRecordTypeEnum） */
    @ApiModelProperty("通知类型（枚举值，对应 PatientNoticeRecordTypeEnum）")
    private Integer patientNoticeRecordType;

    @ApiModelProperty("对象id  医生公告及门诊更新对应医生ucDoctorId, 医生团队相关对应doctorTeamId")
    private Long toUcUserId;

    /** 业务关联 ID（如公告 ID、门诊 ID、医生团队 ID 等，根据具体通知类型确定） */
    private String businessId;

    @ApiModelProperty("患者ucId")
    private List<Long> ownerUcUserIds;

    /** 通知标题（可选，部分类型可能需要） */
    private String title;

    /** 内容对象 */
    @ApiModelProperty("内容对象")
    private PatientNoticeRecordContentBO contentBO;

    /** 业务事件触发时间（如医生发布公告的时间、门诊时间变更的时间） */
    private Date bizEventTime;

    @ApiModelProperty("备注")
    private String remark;

}
