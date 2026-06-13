package com.naiterui.ehp.bs.doctor.service;

import java.util.List;

import com.naiterui.ehp.bp.domain.QuickReply;

/**
 * 快捷回复服务
 *

 * @version 2015年6月21日 下午7:30:06 by chenlin
 * @Description 概述
 */
public interface IQuickReplyService {
    /**
     * <查询医生所有的快捷回复>
     * <p>
     * <详细描述>
     *
     * @param doctorId
     *
     * @return
     *
     * @Throws 异常信息
     * @History 2015年6月21日 下午7:32:09 by chenlin
     */
    List<QuickReply> findQuickReplyByDoctorId(Long doctorId);

    /**
     * <添加快捷回复>
     * <p>
     * <详细描述>
     *
     * @param id
     * @param content
     *
     * @return
     *
     * @Throws 异常信息
     * @History 2015年6月21日 下午7:33:18 by chenlin
     */
    void saveQuickReply(Long doctorId, String content);



    /**
     * <删除快捷回复>
     * <p>
     * <详细描述>
     *
     * @param ids
     *
     * @Throws 异常信息
     * @History 2015年6月21日 下午7:34:38 by chenlin
     */
    void deleteQuickReplyByIds(String ids);
}
