package com.drstrong.health.imapi.domain.vo;


import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: GroupAndChatVo
 * @Description:
 * @Author: yaofeng
 * @create: 2024-08-01 14:16
 **/
@Data
@Accessors(chain = true)
public class GroupAndChatVo implements Serializable {

    /***
     * 群组基本信息
     */
    private GroupBaseInfoVO groupBaseInfoVO;

    /***
     * 群成员列表
     */
    private List<GroupMemberInfoVO> groupMemberInfoVO;

    /***
     * 群组内消息列表
     */
    private List<SimpleChatRecordVO> chatRecordVOS;
}
