package com.naiterui.ehp.bs.doctor.service;

import java.util.Date;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.notice.AppNoticeUtil;
import com.naiterui.ehp.bs.doctor.vo.PAMessageVo;

public interface IPAService {

    /**
     * 查看历史推送数据
     *
     * @param doctorId
     * @param page
     * @param num
     * @param createTime
     *
     * @return
     *
     * @Throws 异常信息
     * @History 2015年7月17日 下午7:12:57 by chenlin
     */
    PageVO<PAMessageVo> findPagePaList(Long doctorId, int page, int num, Date createTime);

    /**
     * 查看诊后随访消息数据
     *
     * @param doctorId
     * @param page
     * @param num
     * @param createTime
     *
     * @return
     */
    PageVO<PAMessageVo> findPageFollowList(Long doctorId, int page, int num, Date createTime);


    /**
     * 保存系统消息并通知
     * IPAService.savePaWithNotice()
     *
     * @param doctorId
     * @param paramValue
     * @param type
     * @param notice
     *
     * @throws BusinessException
     * @throws JsonProcessingException
     * @throws Exception
     * @Author Amber
     * @Date 2017年8月10日
     * @since 1.0.0
     */
    void savePaWithNotice(Long doctorId, String paramValue, int type, AppNoticeUtil.DrDynamicInfo notice)
            throws BusinessException, JsonProcessingException, Exception;


    /**
     * 医生实时推送动态消息并保存到私人助理中()</p>
     * 含推送功能，弃用，参考savePaMessage使用，系统消息存储和通知分开处理
     * IPAService.saveNotice()
     *
     * @param doctorId
     * @param params
     * @param templateTypeAcountModify
     *
     * @throws BusinessException
     * @throws JsonProcessingException
     * @Date 2016年1月18日
     * @since 2.0.0
     */
    @Deprecated
    void saveNotice(Long doctorId, Object[] params, int templateTypeAcountModify) throws BusinessException, JsonProcessingException;


    /**
     * 获取指定类型模板文案
     * IPAService.getTemplateByType()
     *
     * @param type
     *
     * @return
     *
     * @Author Amber
     * @Date 2017年8月10日
     * @since 1.0.0
     */
    String getContentByType(int type, Object... params);

    /**
     * 发送站内通知，带跳转参数
     * IPAService.saveNoticeWithLinkParam()
     *
     * @param doctorId
     * @param templateParam
     * @param linkParam
     * @param type
     * @param notice
     *
     * @throws BusinessException
     * @Date 2018年3月27日
     * @since 2.16
     */
    void saveNoticeWithLinkParam(Long doctorId, String templateParam, String linkParam, int type, AppNoticeUtil.DrDynamicInfo notice)
            throws Exception;

    void saveNoticeWithLinkParam(Long doctorId, String[] templateParam, String[] linkParam, int type, AppNoticeUtil.DrDynamicInfo drNoticeInfo)
            throws Exception;

    void saveFollowup(Long doctorId, Integer typeId, Long recordId, AppNoticeUtil.FollowUpResult followUpResult);
}