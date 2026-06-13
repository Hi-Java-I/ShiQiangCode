package com.drstrong.health.imapi.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author xushaohua
 * @desc 群组管理DTO
 * @date 2021-8-5
 */
@Data
@Accessors(chain = true)
public class CreateGroupDTO {

    /**
     * 群主的环信 ID。例如：{“owner”: “user1”}。
     */
    @ApiModelProperty(value = "群主的环信 ID", required = true)
    @NotNull(message = "群主不能为空")
    private Long owner;

    /**
     * 群组名称
     */
    @ApiModelProperty(value = "群组名称", required = true)
    @NotEmpty(message = "群聊名称不能为空")
    private String groupName;

    /**
     * 群组描述，根据用户输入创建，字符串类型。
     */
    private String description;

    /**
     * 群主基本信息
     */
    @ApiModelProperty(value = "群主基本信息", required = true)
    @Valid
    @NotNull(message = "群主基本信息不能为空")
    private GroupMemberDTO ownerInfo;

    /**
     * 初始群成员信息
     */
    @ApiModelProperty(value = "初始群成员信息", required = true)
    @Valid
    private List<GroupMemberDTO> groupMembers;

    /**
     * 群最大成员数
     */
    @ApiModelProperty(value = "群最大成员数, 不传默认为50", required = false)
    private Integer maxMembers = 50;

    /**
     * 新成员加入需要管理员审批
     */
    @ApiModelProperty(value = "新成员加入需要管理员审批， 不传默认否", required = false)
    private Boolean needApproveToJoin = Boolean.FALSE;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建群聊时间，不需要传，仅在处理历史数据时用", required = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime = new Date();

    /**
     * 删除标志
     */
    private Boolean deleteFlag;

    /**
     * 职业女性项目需求，不展示会话透传
     */
    private Integer sendMsgType;
}
