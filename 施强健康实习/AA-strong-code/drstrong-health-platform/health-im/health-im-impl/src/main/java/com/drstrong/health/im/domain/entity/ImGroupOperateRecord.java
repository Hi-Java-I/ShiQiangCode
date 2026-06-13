package com.drstrong.health.im.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * <p>
 * 群组操作记录
 * </p>
 *
 * @author lx
 * @since 2021-11-01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImGroupOperateRecord{

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    /**
     * 环信群组id
     */
    private String groupId;

    /**
     * 事件类型：1创建群，2申请入群，3同意入群，4拒绝入群，5移除群，6主动退群，7解散群
     */
    private Integer eventType;

    /**
     * 发起人类型：0患者，1医生，6医助
     */
    private Integer createdUserType;

    /**
     * 发起人ID
     */
    private Long createdUserId;

    /**
     * 发起人姓名
     */
    private String createdUsername;

    /**
     * 被处理人类型：0患者，1医生，6医助
     */
    private Integer targetUserType;

    /**
     * 被处理人ID
     */
    private Long targetUserId;

    /**
     * 被处理人用户中心ID
     */
    private Long targetUcUserId;

    /**
     * 被处理人姓名
     */
    private String targetUsername;

    /**
     * 创建时间，也是操作时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createdAt;

    /**
     * 创建人用户中心ID，也是发起人用户中心ID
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
    @TableLogic
    private Integer deleteFlag;

    /**
     * 乐观锁
     */
    private Integer version;


}
