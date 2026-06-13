package com.drstrong.health.message.model.response.notice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 公告推送
 *
 * @author lichaopi
 * @since 1.0.0
 */
@ApiModel(value = "NoticeVO", description = "公告")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NoticeVO {

    @ApiModelProperty(value = "推送id")
    private String id;

    @ApiModelProperty(value = "通知标题")
    private String noticeInfoTitle;

    @ApiModelProperty(value = "封面图片")
    private String noticeInfoCoverImg;

    @ApiModelProperty(value = "公告内容")
    private String noticeInfoContent;

    @ApiModelProperty(value = "通知时间")
    private Long noticeInfoSendTime;

    @ApiModelProperty(value = "通知来源")
    private String noticeInfoSource;

    @ApiModelProperty(value = "通知推送客户端类型：0全展示 1患者 2医生 3销售 4医助")
    private Integer noticeInfoClientType;

    @ApiModelProperty(value = "通知类型id")
    private Integer noticeTypeId;

    @ApiModelProperty(value = "通知类型状态，0-无效，1-有效")
    private Integer noticeTypeStatus;

    @ApiModelProperty(value = "是否已读：0未读 1已读")
    private Integer isRead;

    @ApiModelProperty(value = "业务id")
    private String businessId;
}
