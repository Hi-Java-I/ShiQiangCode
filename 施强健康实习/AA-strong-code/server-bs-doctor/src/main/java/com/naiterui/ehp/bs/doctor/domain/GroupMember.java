package com.naiterui.ehp.bs.doctor.domain;

import com.naiterui.ehp.bp.bo.im.group.GroupMembers;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/8/25
 * @Description:
 */
@Data
public class GroupMember implements Serializable {

    private static final long serialVersionUID = 7723651073732081323L;
    /**
     * 主键
     */
    @Id
    private String id;
    /**
     * 群组Id group_医生id_患者id
     */
    private String groupId;
    /**
     * 群成员信息
     */
    private List<GroupMembers> members;
}