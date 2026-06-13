package com.drstrong.health.im.domain.mongo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.List;

@Document(collection = "im_chat_summary")
@Data
@Accessors(chain = true)
public class ChatSummary implements Serializable {

    private static final long serialVersionUID = -6254788400633256189L;

    public static Integer DEFAULT_TYPE = 0;

    public static Integer GUIDE_RESULT_TYPE = 1;

    /**
     * mongoId
     */
    private String _id;

    /**
     * 群聊id
     */
    private String groupId;

    /**
     * 群类型,0医患群、1医生团队群、2私聊群
     */
    private Integer groupType;

    /**
     * 0 - 默认小结, 2 - AI生成的导诊小结
     */
    private Integer type;

    /**
     * 内容
     */
    private String contents;

    /**
     * 聊天记录主键
     */
    private List<String> recordIdList;

    /**
     * 环信msg_id
     */
    private List<Long> msgIdList;

    /**
     * 0-未转发 1-已转发
     */
    private Integer pushStatus;

    /**
     * 转发的群聊
     */
    private List<String> pushGroupId;

    /**
     * 通话记录ID
     */
    private Long cdrId;

    /**
     * 1医生,0患者,6销售,7医助,8辅助账号
     */
    private Integer createByIdentityType;

    /**
     * 环信username  即平台的用户id
     */
    private Long createBy;

    /**
     * 1医生,0患者,6销售,7医助,8辅助账号
     */
    private Integer changeByIdentityType;

    /**
     * 是否关联工单，0否，1是
     */
    private Integer relationWorkOrder;

    /**
     * 关联工单id列表
     */
    private List<Long> workOrderIds;

    /**
     * 父处方编号
     */
    private List<String> parentSns;

    /**
     * 预约单信息
     */
    private Long cureReserveId;

    /**
     * 环信username  即平台的用户id
     */
    private Long changeBy;

    /**
     * 创建时间
     */
    private Long createdAt;

    /**
     * 修改时间
     */
    private Long changeAt;

    /**
     * 删除标志
     */
    private Boolean deleteFlag;
}
