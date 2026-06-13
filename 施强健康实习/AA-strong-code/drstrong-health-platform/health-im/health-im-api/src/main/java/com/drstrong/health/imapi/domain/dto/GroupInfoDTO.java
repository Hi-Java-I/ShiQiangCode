package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @description: 查询会话列表
 * @author: xushaohua
 * @date: 2021-10-25
 */
@Accessors(chain = true)
@Data
public class GroupInfoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 会话列表ids
     */
    @ApiModelProperty(value = "会话列表ids  拼接字符串", required = false)
    private String groupIds;

    /**
     * 1 医生，0患者，6医助
     */
    @ApiModelProperty(value = "1 医生，0患者，6医助  新接口必传", required = false)
    private Integer identityType;

    /**
     * 是否为空，是否需要从历史记录中获取消息
     */
    @ApiModelProperty(value = "是否为空，是否需要从历史记录中获取消息  为空时必传", required = false)
    private boolean empty;

    @ApiModelProperty(value = "患者名搜索key", required = false)
    private String patientSearchKey;

    /**
     * 患者问诊会话列表搜索类型【仅医生端使用】
     * - null: 表示列表无限制搜索
     * - 1:    表示待回复问诊列表搜索
     */
    @ApiModelProperty(value = "搜索类型", required = false)
    private Integer searchType;

    /**
     * 待回复列表筛选tab (0-表示全部,1-团队, 2-个人)
     */
    @ApiModelProperty(value = "待回复列表筛选tab", required = false)
    private Integer filterTab;
}
