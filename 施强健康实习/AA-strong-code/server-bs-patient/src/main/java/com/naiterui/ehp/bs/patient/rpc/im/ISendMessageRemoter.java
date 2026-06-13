package com.naiterui.ehp.bs.patient.rpc.im;

import com.naiterui.ehp.bp.bo.emr.params.SyncScaleDataBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.bo.im.PublishEduBO;
import com.naiterui.ehp.bp.bo.im.ScaleReceiptBO;
import com.naiterui.ehp.bs.patient.bo.CcmReportBO;

/**
 * 调IM发消息接口
 * @author wangchuan
 * @since V2.19.0
 */
public interface ISendMessageRemoter {

    /**
     * 发送量表提醒
     * ISendMessageRemoter.sendScaleRemind()
     * @author wangchuan
     * @Date 2018年6月28日
     * @since V2.19.0
     * @param scaleBO
     */
    void sendScaleRemind(ScaleReceiptBO scaleBO) throws BusinessException;

    /**
     * 发送患者扫码量表推送-金数据
     * @param eduBO
     * @throws BusinessException
     */
    void sendPublishEdu(PublishEduBO eduBO) throws BusinessException;

    void sendEmrData(SyncScaleDataBO syncScaleDataBO) throws BusinessException;

    /**
     * 发送报告
     * @param reportBO
     *
     * @throws BusinessException
     */
    void sendReport(CcmReportBO reportBO) ;
}
