package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * notice_type
 *
 * @author zws
 */
@Data
public class NoticeType implements Serializable {
    private Integer id;

    /**
     * 通知类型名称
     */
    private String noticeTypeName;

    /**
     * 通知类型
     */
    private Integer noticeTypeKind;

    /**
     * 主题logo图
     */
    private String noticeTypeLogoImg;

    /**
     * 通知类型状态，0-无效，1-有效
     */
    private Integer noticeTypeStatus;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleteFlag;

    private static final long serialVersionUID = 1L;
}