package com.drstrong.health.im.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * <p>
 * 群组通知
 * </p>
 *
 * @author lx
 * @since 2021-11-04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImGroupNotice {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    /**
     * 群组操作记录id
     */
    private Long operateRecordId;

    /**
     * 环信群组id
     */
    private String groupId;

    /**
     * 事件类型：1创建群，2申请入群，3同意入群，4拒绝入群，5移除群，6主动退群，7解散群
     */
    private Integer eventType;

    /**
     * 通知来源：1成员，2管理员或群主
     */
    private Integer source;

    /**
     * 发起人类型：0患者，1医生，6医助
     */
    private Integer fromType;

    /**
     * 发起人id
     */
    private Long fromId;

    /**
     * 发起人用户中心id
     */
    private Long fromUcId;

    /**
     * 发起人姓名
     */
    private String fromName;

    /**
     * 发起人头像url，即通知头像url
     */
    private String fromHeadUrl;

    /**
     * 接收人类型：0患者，1医生，6医助
     */
    private Integer toType;

    /**
     * 接收人id
     */
    private Long toId;

    /**
     * 接收人用户中心id
     */
    private Long toUcId;

    /**
     * 接收人姓名
     */
    private String toName;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 通知状态：0无，1待处理，2同意，3拒绝，4超时自动取消
     */
    private Integer noticeStatus;

    /**
     * 是否已读：0未读，1已读
     */
    private Integer readFlag;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0-未删除，1-已删除
     */
    private Integer deleteFlag;

    /**
     * 乐观锁
     */
    private Integer version;


}
