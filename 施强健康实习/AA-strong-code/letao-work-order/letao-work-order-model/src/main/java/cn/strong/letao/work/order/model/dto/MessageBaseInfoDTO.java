package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;
@Data
@ApiModel("消息基础信息")
public class MessageBaseInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("机构ID")
    private Long orgRootId;

    @ApiModelProperty("生产者唯一标识")
    private String producerCode;

    @ApiModelProperty("业务码,业务系统唯一")
    private String msgBizCode;

    @ApiModelProperty("操作人Id")
    private Long operatorId;

    /**
     * ChannelTypeEnum（1-短信，5-乐桃公告，6-乐桃站内信，7-钉钉消息，8-浙政钉消息）
     */
    @ApiModelProperty("通道")
    private Set<String> channelTypes;

}
