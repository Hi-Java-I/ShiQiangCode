package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

@ApiModel("消息业务信息")
@Data
public class MessageDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("消息标题")
    private String title;

    @ApiModelProperty("消息内容格式")
    private String contentFormat;

    @ApiModelProperty("消息内容")
    private String content;

    /*----------- 跳转链接 -----------*/

    /**
     * 消息链接, 注意: 含有中文参数值时记得 url 转码
     */
    private String link;
    /**
     * 链接名称, 仅在推送渠道支持时生效
     */
    private String linkName;

    @ApiModelProperty("由业务系统自定义,业务码用于确定消息来自同一个行为或事件等")
    private String producerBizCode;

    // 接收者不得全部为空

    private Set<Long> receiverUserIds;

    /**
     * 接收者-机构 id
     */

    private Set<Long> receiverOrgIds;

    /**
     * 额外参数
     */
    private Map<String, String> extraConfigs;
}
