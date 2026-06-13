package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息暂存表
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/12/13
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("user_information_staging")
public class UserInformationStaging implements Serializable {


    private static final long serialVersionUID = -6914980629264334504L;
    /**
     * 主键
     */
    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 用户中心ID
     */
    private Long ucUserId;

    /**
     * 用户类型：1患者、2医生、3销售、4医助
     */
    private Integer userType;

    /**
     * 来源
     */
    private String source;

    /**
     * 暂存内容
     */
    private String stagingContent;

    /**
     * 暂存状态（0：暂存中，1：已落库，2：已作废）
     */
    private Integer stagingStatus;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 备注
     */
    private String remarks;
}
