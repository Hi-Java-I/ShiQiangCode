package com.drstrong.health.imapi.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
public class PrivateGroupMemberInfoVO {

    @ApiModelProperty(value = "群聊id")
    private String groupId;

    @ApiModelProperty(value = "群类型,0医患群、1医生团队群 2、患者和医助群聊")
    private Integer groupType;

    @ApiModelProperty(value = "群主id")
    private Long owner;

    @ApiModelProperty("群主的基本信息")
    private GroupMemberInfoVO ownerInfo;

    @ApiModelProperty(value = "如果是医患群组，存患者id,如果是私聊存医生Id")
    private String groupBusinessId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "群聊名称" )
    private String groupName;

    @ApiModelProperty(value = "群组描述")
    private String description;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "群成员信息")
    private List<GroupMemberInfoVO> groupMembers;
}
