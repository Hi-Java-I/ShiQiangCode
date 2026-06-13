package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * @author zkp
 * @date 2023/03/28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssistantNoticeMqMsg extends BaseMessage {

    @ApiModelProperty(value = "通知标题")
    private String noticeInfoTitle;

    @ApiModelProperty(value = "通知外标题")
    private String noticeInfoOutTitle;

    @ApiModelProperty(value = "公告内容")
    private String noticeInfoContent;

    @ApiModelProperty(value = "通知时间")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss",timezone = "GMT+8")
    private Date noticeInfoSendTime;

    @ApiModelProperty(value = "通知来源")
    private String noticeInfoSource;

    @ApiModelProperty(value = "通知推送客户端类型：0全展示 1患者 2医生 3销售 4医助")
    private Integer noticeInfoClientType;

    @ApiModelProperty(value = "通知类型id")
    private Integer noticeTypeId;

    @ApiModelProperty(value = "是否已读：0未读 1已读")
    private Integer isRead;

    @ApiModelProperty(value = "业务id")
    private Long businessId;

    @ApiModelProperty(value = "通知状态：0无，1待处理，2同意，3拒绝，4超时自动取消")
    private Integer noticeStatus;

    @ApiModelProperty(value = "用户id")
    private Long ucUserId;

    @ApiModelProperty(value = "来源用户id")
    private Long fromUcUserId;


    @Override
    public String getSerialNumber() {
        return String.valueOf(this.businessId);
    }
}
