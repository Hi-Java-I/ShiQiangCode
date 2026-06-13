package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangpeng
 * @description 用户应用通知信息
 * @since 2025/3/13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("app_notice_board")
public class AppNoticeBoard implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final Integer NOTICE_READ_FLAG = 1;

    public static final Integer NOTICE_READ_NOT_FLAG = 0;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户类型:AccountTypeEnum
     */
    private Integer userType;

    /**
     * 用户UCID
     */
    private Long ucUserId;

    /**
     * 通知类型(NoticeTypeEnum)
     */
    private Integer noticeType;

    /**
     * 业务ID
     */
    private Long bussinessId;

    /**
     * 已读标识,1-已读
     */
    private Integer readFlag;

    @Version
    private Integer version;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    private Long changedBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

/*
    @TableLogic
*/
    private Integer delFlag;
}
