package com.drstrong.health.message.model.response.notice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 公告类型
 *
 * @author lichaopi
 * @since 1.0.0
 */
@ApiModel(value = "NoticeTypeVO", description = "公告类型")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NoticeTypeVO implements Serializable {

    @ApiModelProperty(value = "类型：1：行业新闻，2：医生学院，3：系统公告，4：系统通知，5：随访结果通知 6:运营通知")
    private Integer noticeType;

    @ApiModelProperty(value = "LOGO图")
    private String logo;

    @ApiModelProperty(value = "名称：医生学院等")
    private String name;

    @ApiModelProperty(value = "最近一条标题内容（如果为空说明患者没有这种类型消息）")
    private String title;

    @ApiModelProperty(value = "发送时间(时间戳)")
    private Long sendTime;

    @ApiModelProperty(value = "跳转页面")
    private String linkUrl;
}
