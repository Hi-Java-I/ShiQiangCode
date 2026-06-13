package com.naiterui.ehp.bs.cms.modules.doctorNotice.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

@ApiModel(value = "NoticeVO", description = "公告")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NoticeDetailVO {

    @ApiModelProperty(value = "推送id")
    private String id;

    @ApiModelProperty(value = "通知标题")
    private String noticeDetailTitle;

    @ApiModelProperty(value = "公告内容")
    private String noticeDetailContent;

    @ApiModelProperty(value = "通知时间")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss",timezone = "GMT+8")
    private Date noticeDetailSendTime;

    @ApiModelProperty(value = "通知来源")
    private String noticeDetailSource;

    @ApiModelProperty(value = "通知推送客户端类型：0全展示 1患者 2医生 3销售 4医助")
    private Integer noticeDetailClientType;

    @ApiModelProperty(value = "通知类型ID")
    private Integer noticeTypeId;

    @ApiModelProperty(value = "通知人用户中心Id")
    private Long noticeUserId;

    @ApiModelProperty(value = "业务id")
    private Long businessId;

}
