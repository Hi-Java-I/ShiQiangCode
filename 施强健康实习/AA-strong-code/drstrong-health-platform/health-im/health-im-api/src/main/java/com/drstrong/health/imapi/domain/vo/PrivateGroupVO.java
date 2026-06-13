package com.drstrong.health.imapi.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrivateGroupVO {
    /**
     * 群聊id
     */
    private String groupId;


    /**
     * 群成员信息
     */
    private List<GroupMemberInfoVO> groupMembers;
}
