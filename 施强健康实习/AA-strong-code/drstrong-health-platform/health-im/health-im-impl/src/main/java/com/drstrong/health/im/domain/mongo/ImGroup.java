package com.drstrong.health.im.domain.mongo;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @description: 环信群聊基本信息
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Document(collection = "im_group")
@Data
@Accessors(chain = true)
public class ImGroup implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 群聊id
     */
    private String groupId;

    /**
     * 群类型,0医患群、1医生团队群、2患者和医助群聊、3患者的导诊群
     */
    private Integer groupType;

    /**
     * 群主id
     */
    private Long owner;

    /**
     * 群业务id：医患群为ucPatientId、医生团队群为teamId、患者和医助群聊为ucDoctorId、患者的导诊群为-1
     */
    private String groupBusinessId;

    /**
     * 群聊名称
     */
    private String groupName;

    /**
     * 群组描述，根据用户输入创建，字符串类型。
     */
    private String description;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 群最大成员数  默认设置50
     */
    private Integer maxMembers;

    /**
     * 公有群or私有群 默认公有群
     */
    private Boolean publicFlag = Boolean.TRUE;

    /**
     * 新成员加入需要管理员审批 默认否
     */
    private Boolean needApproveToJoin = Boolean.FALSE;

    /**
     * 群主的基本信息
     */
    private GroupMember ownerInfo;

    /**
     * 群成员信息
     */
    private List<GroupMember> groupMembers;

    /**
     * 群黑名单列表
     */
    private Set<Long> blockJoinList;

    /**
     * 删除标志
     */
    private Boolean deleteFlag;
}
