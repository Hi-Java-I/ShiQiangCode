package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * notice_detail
 * @author zws
 */
@Data
public class NoticeDetail implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 通知标题
     */
    private String noticeDetailTitle;

    /**
     * 封面图片
     */
    private String noticeDetailCoverImg;

    /**
     * 公告内容
     */
    private String noticeDetailContent;

    /**
     * 通知时间
     */
    private Date noticeDetailSendTime;

    /**
     * 通知来源
     */
    private String noticeDetailSource;

    /**
     * 通知推送客户端类型：0全展示 1患者 2医生 3销售 4医助
     */
    private Integer noticeDetailClientType;

    /**
     * 通知类型id
     */
    private Integer noticeTypeId;

    /**
     * 业务id
     */
    private String businessId;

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