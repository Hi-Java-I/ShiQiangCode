package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.util.List;

@Accessors(chain = true)
@Data
public class ChatSummaryUpdateVO {

    /**
     * 聊天小结ID
     */
    @NotNull(message = " chatSummaryId not null ")
    @ApiModelProperty(value = "聊天小结ID",hidden = false)
    private String chatSummaryId;

    /**
     * 内容
     */
    @ApiModelProperty(value = "内容",hidden = false)
    private String contents;

    /**
     * 环信msg_id
     */
    @ApiModelProperty(value = "环信msg_id",hidden = false)
    private List<Long> msgIdList;

    /**
     * 通话记录ID
     */
    @ApiModelProperty(value = "通话记录ID",hidden = false)
    private Long cdrId;

    /**
     * 直接从网管解析的信息中获取
     * AccountTypeEnum：3销售,4医助,7辅助账号
     * 为了跟创建小结的时候一致
     */
    @ApiModelProperty(value = "3销售,4医助,7辅助账号",hidden = true)
    private Integer changeByIdentityType;

    /**
     * 环信username  即平台的用户id
     */
    @ApiModelProperty(value = "环信username  即平台的用户id",hidden = true)
    private Long changeBy;

    /**
     * 群组ID
     */
    @ApiModelProperty(value = "群组ID，需要的是问诊会话群组ID")
    private String groupId;

    /**
     * 工单id
     */
    @ApiModelProperty(value = "工单id")
    private List<Long> workOrderIds;
}
