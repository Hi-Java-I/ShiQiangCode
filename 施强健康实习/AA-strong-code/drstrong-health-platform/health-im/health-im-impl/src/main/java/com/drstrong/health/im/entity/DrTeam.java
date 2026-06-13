package com.drstrong.health.im.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * <p>
 * 医生团队
 * </p>
 *
 * @author lx
 * @since 2021-11-13
 */
@Data
public class DrTeam implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    /**
     * 环信群组id
     */
    private String groupId;

    /**
     * 团长用户中心id
     */
    private Long ucTeamLeaderId;

    /**
     * 团长id
     */
    private Long teamLeaderId;

    /**
     * 团长名称
     */
    private String teamLeaderName;

    /**
     * 团队名称
     */
    private String teamName;

    /**
     * 团队头像
     */
    private String headImage;

    /**
     * 团队成员数
     */
    private Integer memberCount;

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
     * 团队公告
     */
    private String teamNotice;

    /**
     * 解散标志：0未解散，1已解散
     */
    private Integer dismissFlag;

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
