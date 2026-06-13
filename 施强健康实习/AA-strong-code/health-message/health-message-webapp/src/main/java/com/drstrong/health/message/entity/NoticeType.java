package com.drstrong.health.message.entity;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.drstrong.health.message.model.response.notice.NoticeTypeVO;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * notice_type
 *
 * @author zws
 */
@Data
public class NoticeType implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
     * 通知类型名称
     */
    private String noticeTypeName;

    /**
     * 通知类型
     */
    private Integer noticeTypeId;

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

    public static List<NoticeTypeVO> transformNoticeTypeVOList(List<NoticeType> noticeTypeList) {
        List<NoticeTypeVO> noticeTypeVOList = new ArrayList<>();
        if (CollUtil.isEmpty(noticeTypeList)) {
            return noticeTypeVOList;
        }
        for (NoticeType noticeType : noticeTypeList) {
            NoticeTypeVO noticeListTypeVO = new NoticeTypeVO()
                    .setNoticeType(noticeType.getNoticeTypeId())
                    .setLogo(noticeType.getNoticeTypeLogoImg())
                    .setName(noticeType.getNoticeTypeName());
            noticeTypeVOList.add(noticeListTypeVO);
        }
        return noticeTypeVOList;
    }
}