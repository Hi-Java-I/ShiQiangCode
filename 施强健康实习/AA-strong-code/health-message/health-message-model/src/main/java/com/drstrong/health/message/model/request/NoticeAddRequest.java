package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 新增消息
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/2
 */
@Data
public class NoticeAddRequest implements Serializable {

    private static final long serialVersionUID = 7394162343583144406L;

    @ApiModelProperty(value = "批量唯一对外关联key")
    private String msgKey;

    @ApiModelProperty(value = "healthDoctorApp（医生端） healthAssistantApp (医助端)")
    private String terminalCode;

    @ApiModelProperty(value = "消息分类 1-系统消息 2-banner图，msgKind=1 对应 type=1、3、4，msgKind=2 对应 type= 3")
    private Integer msgKind;

    @ApiModelProperty(value = "消息类型 1-简单消息（纯文本） 2-模版消息 3-图片消息 4-图文消息")
    private Integer type;

    @ApiModelProperty(value = "消息标题")
    private String msgTitle;

    @ApiModelProperty(value = "消息内容对象")
    private NoticeContent msgContent;

    @ApiModelProperty(value = "接收用户")
    private List<Long> receivers;

}
