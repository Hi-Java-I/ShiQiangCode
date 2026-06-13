package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bp.domain.PayInfo;
import com.naiterui.ehp.bp.bo.payment.NotifyBusinessPayBO;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;

/**
 * <P>功能描述 : 患者打赏业务处理 </P>
 * <P>Method Name : IPayInfoService </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017-03-06 17:57:24</P>
 * @since 2.7
 */
public interface IPayInfoService {

    /**
     * <P>功能描述 : 更新打赏 </P>
     * <P>Method Name : updateQueryStatus </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-04-05 13:38:44</P>
     * @param orderStatus 查询订单状态
     * @since 2.7
     */
    void updateQueryStatus(String orderSn, Integer orderStatus);

    /**
     * 保存支付订单信息
     * IPayInfoService.savePayInfo()
     * @param userId 用户id
     * @param userType 用户类型 0商务代表,1医院,2患者;
     * @param oid 关联id
     * @param source 支付来源:1.打赏支付
     * @param extId 提交支付唯一识别(系统时间)
     * @param o 来源
     * @return string string
     * @throws PatientBusinessException the patient business exception
     * @Author chenlin
     * @Date 2016年6月20日
     * @since 1.0.0
     */
    PayInfo savePayInfo(Long userId, Integer userType, Long oid, Integer source, Long extId, Integer origin) throws Exception;

    /**
     * 订单sign生成
     * IPayInfoService.getOrderSign()
     * @param userId the user id
     * @param userType the user type
     * @param orderId the order id
     * @return order sign
     * @Author xuchong
     * @Date 2016年6月24日
     * @since 1.0.0
     */
    String getOrderSign(long userId, Integer userType, String orderId);

    /**
     * 根据订单号查询订单
     * IPayInfoService.getPayInfoByOrderSn()
     * @param patientId the patient id
     * @param orderSn the order sn
     * @return pay info
     * @Author xuchong
     * @Date 2016年8月2日
     * @since 1.0.0
     */
    PayInfo findPayInfoByOrderSn(Long patientId, String orderSn);

    /**
     * 根据订单号修改订单状态
     * IPayInfoService.updateOrderStatusByOrderNo()
     * @param orderNo the order no
     * @param status the status
     * @Author xuchong
     * @Date 2016年7月21日
     * @since 1.0.0
     */
    void updateOrderStatusByOrderNo(String orderNo, Integer status);

    void updateNotifyPay(NotifyBusinessPayBO request) throws PatientBusinessException;
}
