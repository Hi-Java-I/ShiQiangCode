package com.naiterui.ehp.bs.doctor.vo.notice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

@ApiModel(value = "NoticeReserveVO", description = "明日预约复诊")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NoticeReserveVO {

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "最近一条标题内容（如果为空说明患者没有这种类型消息）")
    private String content;

    @ApiModelProperty(value = "1:账户动态，2：诊后随访结果 3:明日复诊预约")
    private Integer type;

    @ApiModelProperty(value = "发送时间(时间戳)")
    private Date createdAt;

    @ApiModelProperty(value = "扩展字段：业务相关ID")
    private Long recordId;

    @ApiModelProperty(value = "跳转页面")
    private String linkUrl;
}
