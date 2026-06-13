package com.drstrong.health.im.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 医生团队成员
 * </p>
 *
 * @author lx
 * @since 2021-11-13
 */
@Data
public class DrTeamMember implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    /**
     * 团队ID
     */
    private Long teamId;

    /**
     * 成员类型：1医生，6医助
     */
    private Integer memberType;

    /**
     * 成员ID
     */
    private Long memberId;

    /**
     * 成员用户中心ID
     */
    private Long ucMemberId;

    /**
     * 成员姓名
     */
    private String memberName;

    /**
     * 成员头像
     */
    private String memberHeadUrl;

    /**
     * 群角色：1成员，2管理员
     */
    private Integer groupRole;

    /**
     * 入群时间
     */
    private Date joinTime;

    /**
     * 退群时间，包括主动退群和被动移除
     */
    private Date exitTime;

    /**
     * 是否已退出群聊：0未退群，1已退群
     */
    private Integer exitFlag;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生名称
     */
    private String doctorName;

    /**
     * 医生头像
     */
    private String doctorHeadImg;

    /**
     * 医院ID
     */
    private Integer hospitalId;

    /**
     * 医院名称
     */
    private String hospitalName;

    /**
     * 科室id
     */
    private Integer departmentId;

    /**
     * 科室名称
     */
    private String departmentName;

    /**
     * 职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师
     */
    private String titleId;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 删除标记：0-未删除，1-已删除
     */
    private Integer isDeleted;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 删除标记：0-未删除，1-已删除
     */
    private Integer deleteFlag;


}
