package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Set;

/**
 * @desc 批量发送接口
 *
 * @author xushaohua
 * @date 2022-9-5
 */
@Data
@Accessors(chain = true)
public class BatchSendMsgDTO {

    /**
     * 销售每次请求的唯一标识：emUserId_timestamp
     */
    private String requestSerialNum;

    /**
     * 发送者环信id: emUserId
     */
    private String fromEmUserId;

    /**
     * 发送者用户中心id
     */
    private Long ucUserId;

    /**
     * 消息内容
     */
    private String msgContent;

    /**
     * 图片路径
     */
    private String imgUrl;

    /**
     * 标识是否需要考虑发送前加入群聊：为false时用户相关字段不需要传
     */
    private boolean needJoinFlag;

    /**
     * 姓名
     */
    private String username;

    /**
     * 加入者的身份类型：0：患者  1：医生 6：bd  7：医助
     */
    private Integer joinUserIdentityType;

    /**
     * 头像
     */
    private String headUrl;

    /**
     * 群组id
     */
    private List<String> groupIds;

    /**
     * 通过createPrivateGroupDTOS参数新创建的groupIds  传参时不需要该参数
     */
    private List<String> createGroupIds;

    /**
     * 需要提前创建群聊的数据
     */
    private List<CreatePrivateGroupDTO> createPrivateGroupDTOS;

    /**
     * 消息类型：msgType MsgTypeEnum.TXT 20001 文本  MsgTypeEnum.IMG 20002 图片
     * 拼接值：groupId_msgType
     * 传参时不需要该参数
     */
    private Set<String> groupIdMsgTypeSet;

}
