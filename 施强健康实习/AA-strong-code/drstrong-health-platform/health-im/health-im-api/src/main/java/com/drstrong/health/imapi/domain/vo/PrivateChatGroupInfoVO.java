package com.drstrong.health.imapi.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrivateChatGroupInfoVO {

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 私聊群为医生id
     */
    private String groupBusinessId;

    /**
     * 群主id
     */
    private Long owner;

    /**
     * 医助信息
     */
    private List<GroupMemberInfoVO> doctorAssistantInfos;
}
