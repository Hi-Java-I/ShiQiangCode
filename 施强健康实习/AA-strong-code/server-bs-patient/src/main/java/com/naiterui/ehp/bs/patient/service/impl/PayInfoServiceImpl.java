package com.naiterui.ehp.bs.patient.service.impl;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.bo.payment.NotifyBusinessPayBO;
import com.naiterui.ehp.bp.constants.OrderSnType;
import com.naiterui.ehp.bp.constants.PayStatus;
import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.ehp.bp.domain.DrConsultComment;
import com.naiterui.ehp.bp.domain.PayBackLog;
import com.naiterui.ehp.bp.domain.PayInfo;
import com.naiterui.ehp.bp.domain.PayInfoItem;
import com.naiterui.ehp.bp.domain.Reward;
import com.naiterui.ehp.bp.domain.RewardProp;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bs.patient.dao.IConsultSessionDao;
import com.naiterui.ehp.bs.patient.dao.IPayBackLogDao;
import com.naiterui.ehp.bs.patient.dao.IPayInfoDao;
import com.naiterui.ehp.bs.patient.dao.IPayInfoItemDao;
import com.naiterui.ehp.bs.patient.dao.IRewardDao;
import com.naiterui.ehp.bs.patient.dao.IRewardPropDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientDoctorService;
import com.naiterui.ehp.bs.patient.service.IPayInfoService;
import com.naiterui.ehp.bs.patient.utils.OrderUtils;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;

@Service
public class PayInfoServiceImpl implements IPayInfoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PayInfoServiceImpl.class);

    @Autowired
    private IRewardDao rewardDao;

    @Autowired
    private IPayInfoDao payInfoDao;

    @Autowired
    private IPayBackLogDao payBackLogDao;

    @Autowired
    private IRewardPropDao rewardProDao;

    @Autowired
    private IPayInfoItemDao payInfoItemDao;

    @Autowired
    private IConsultSessionDao consultSessionDao;

    @Autowired
    private IPatientDoctorService patientDoctorService;

    /**
     * <P>功能描述 : 更新打赏 </P>
     * <P>Method Name : updateQueryStatus </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-04-05 13:38:44</P>
     *
     * @param orderStatus 查询订单状态
     *
     * @since 2.7
     */
    @Override
    public void updateQueryStatus(String orderSn, Integer orderStatus) {

        if (orderStatus == null) {
            return;
        }

        // 如果支付成功，那么设置commentStatus为PatientConstant.COMMENT_PENDING_AUDIT_STAUTS 这样页面就跳转了
        if (PayStatus.PAY_SUCCESS.getValue() == orderStatus) {
            this.payInfoDao.updateStatus(orderSn);
        }

    }

    @Override
    public PayInfo savePayInfo(Long userId, Integer userType, Long oid, Integer source, Long extId, Integer origin) throws Exception {

        // 1.根据用户和extId判断支付订单是否已创建,若已经创建则返回订单号
        PayInfo info = this.payInfoDao.findByUserAndExtId(userId, userType, String.valueOf(extId));
        if (info != null) {
            return info;
        }
        // 打赏记录查询和判断
        Reward reward = this.rewardDao.get(oid);
        if (reward == null) {
            LOGGER.error("pay info param is not correct,reward record is not exsit,oid is {}", oid);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 2.如果订单不存在,则判断用户类型和支付来源
        PayInfo saveInfo = this.preparedPayOrder(userId, userType, reward, source, extId);
        // 3.保存支付单,并返回支付单号
        long id = this.payInfoDao.save(saveInfo);
        // 4.保存订单打赏明细
        this.savePayInfoItems(id, reward);
        // 5.更新订单号
        String appraiseOrderSn = OrderUtils.getOrderSn(OrderSnType.APPRAISE_ORDERSN);
        saveInfo.setOrderSn(appraiseOrderSn);
        // 实际支付金额为0订单状态直接置为成功
        if (saveInfo.getActualPrice() == 0) {
            saveInfo.setStatus(PayInfo.PAY_STATUS_SUCCESS);
        }

        // 判断平台，如果是微信 如果是患者APP
        if (HeaderConstant.HEADER_ORIGIN_PATIENT_WX == origin) {
            saveInfo.setThirdPayType(PayInfo.PAY_TYPE_WX_PUB_NO);
        } else {
            saveInfo.setThirdPayType(PayInfo.PAY_TYPE_APP_PUB_NO);
        }

        this.payInfoDao.saveOrUpdate(saveInfo);
        if (saveInfo.getActualPrice() == 0) {
            // 积分日志表生成一条记录
            this.payBackLogDao.save(new PayBackLog(saveInfo.getId(), saveInfo.getOrderSn(), PayBackLog.BACK_TYPE_REWARD));
            // 处理打赏,评价,会话状态
            this.handleAfterPay(saveInfo);
            // 实际支付金额为零，则订单号直接给0
            return null;
        }
        return saveInfo;
    }

    private PayInfo preparedPayOrder(Long userId, Integer userType, Reward reward, Integer source, Long extId) throws PatientBusinessException {
        // 订单来源判断
        if (source == null || source != PayInfo.PAY_SOURCE_REWARD) {
            LOGGER.error("pay info param is not correct,source real is {} not 1-reward", source);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 用户类型判断
        if (userType == null || userType != PayInfo.PAY_USER_TYPE_PT) {
            LOGGER.error("pay info param is not correct,user real is {} not 0-bs,1-dr,2-pt", userType);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        // 获取打赏记录中用户选择的打赏物品列表
        String rewardInfo = reward.getRewardInfo();
        if (StringUtils.isBlank(rewardInfo)) {
            LOGGER.error("pay info param is not correct,reward prop is null,oid is {}", reward.getId());
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        rewardInfo = rewardInfo.trim();
        List<RewardProp> propList = this.rewardProDao.getRewardByIds(rewardInfo);
        if (propList.isEmpty()) {
            LOGGER.error("pay info param is not correct,reward prop list is empty,oid is {}", reward.getId());
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 打赏物品对应总金额,总积分,支付描述的汇总
        StringBuilder desc = new StringBuilder();
        // 支付金额(对账用)
        int price = 0;
        // 实际支付金额（支付按照此金额支付）
        int actualPrice = 0;
        int point = 0;
        for (RewardProp prop : propList) {
            desc.append(prop.getName()).append(",");
            // 是免费道具判断是否有免费次数否则直接计算实际支付金额，1是免费道具id
            if (1L == prop.getId()) {
                // 判断是否有免费次数
                boolean haveFree = this.patientDoctorService.haveFreeReward(userId, 1L);
                // 没有免费次数才计算实际支付金额
                if (!haveFree) {
                    actualPrice += prop.getPrice();
                }
            } else {
                // 不是免费道具直接计算实际支付金额
                actualPrice += prop.getPrice();
            }
            // 计算总金额(不支付，对账用)
            price += prop.getPrice();
            // 计算积分
            point += prop.getPoint();
        }
        if (desc.lastIndexOf(",") == desc.length() - 1) {
            desc = new StringBuilder(desc.substring(0, desc.length() - 1));
        }

        PayInfo info = new PayInfo();// 构造支付对象

        info.setUserId(userId);// 用户id

        info.setUserType(userType);// 用户类型0:商务代表,1:医院,2:患者

        info.setOid(reward.getId());// 关联id

        info.setSource(source);// 支付来源

        info.setStatus(PayInfo.PAY_STATUS_PRE);// 支付转态:0:待支付;1:支付失败;2支付成功

        info.setCreatedAt(new Date());// 创建时间

        info.setDes(desc.toString());// 支付描述

        info.setPrice(price);// 支付金额(单位为分)

        info.setPoint(point);// 支付金额对应积分数

        info.setActualPrice(actualPrice);// 实际支付金额

        info.setExtId(String.valueOf(extId));// 标识

        return info;
    }

    /**
     * 保存打赏物品明细
     * PayInfoServiceImpl.savePayInfoItems()
     *
     * @return
     *
     * @Author xuchong
     * @Date 2016年7月21日
     * @since 1.0.0
     */
    private void savePayInfoItems(Long payInfoId, Reward reward) throws PatientBusinessException {
        if (reward.getRewardInfo() != null && !"".equals(reward.getRewardInfo())) {
            // 获取会话id
            Long consultSessionId = reward.getConsultSessionId() != null ? reward.getConsultSessionId() : Long.valueOf(0);
            // 取消支付后仍有保存的打赏道具明细，先清除在保存最新的打赏道具明细
            this.payInfoItemDao.delPayInfoItemByConsultSession(consultSessionId);
            // 打赏道具明细
            String[] rewardInfoArr = reward.getRewardInfo().split(",");
            for (String aRewardInfoArr : rewardInfoArr) {
                PayInfoItem payInfoItem = new PayInfoItem();
                payInfoItem.setOrderId(payInfoId);
                payInfoItem.setPatientId(reward.getPatientId());
                payInfoItem.setDoctorId(reward.getDoctorId());
                payInfoItem.setConsultSessionId(reward.getConsultSessionId());
                payInfoItem.setCreatedAt(new Date());
                payInfoItem.setRewardId(Long.parseLong(aRewardInfoArr));
                // 1是免费道具id
                if ("1".equals(aRewardInfoArr)) {
                    // 判断是否有免费次数
                    boolean haveFree = this.patientDoctorService.haveFreeReward(reward.getPatientId(), 1L);
                    // 没有免费次数才计算实际支付金额
                    if (haveFree) {
                        payInfoItem.setIsFree(1);
                    } else {
                        payInfoItem.setIsFree(0);
                    }
                } else {
                    payInfoItem.setIsFree(0);
                }
                this.payInfoItemDao.save(payInfoItem);
            }
        }
    }

    @Override
    public String getOrderSign(long userId, Integer userType, String orderId) {
        String source = "pay_" + userId + "-" + userType + "-" + orderId;
        return MD5.md5(source);
    }

    private void handleAfterPay(PayInfo info) {
        // 1.修改打赏表打赏为有效。
        if (info.getSource() != PayInfo.PAY_SOURCE_REWARD) {
            LOGGER.error("--pay callback param payInfo source is not reward,but is {}", info.getSource());
            return;
        }
        long oid = info.getOid();
        Reward reward = this.rewardDao.get(oid);
        if (reward == null) {
            LOGGER.error("--pay callback param reward is null and oid is {},orderSn {}", info.getOid(), info.getOrderSn());
            return;
        }
        if (reward.getStatus() != PatientConstant.REWARD_INVALID_STATUS) {
            LOGGER.error("--pay callback param reward is status {} is not invalid,and oid is {},orderSn {}", reward.getStatus(), info.getOid(),
                    info.getOrderSn());
            return;
        }
        reward.setStatus(PatientConstant.REWARD_EFFECTIVE_STAUTS);
        reward.setChangedAt(new Date());
        this.rewardDao.update(reward);
        // 2.修改评价表状态为待处理。
        long patientId = reward.getPatientId();
        long commId = reward.getCommentId();
        /*DrConsultComment comment = this.drCommentDao.get(commId);
        if (comment == null) {
            LOGGER.error("--pay callback param comment is null and commId is {},orderSn {}", commId, info.getOrderSn());
            return;
        }
        if (comment.getStatus() != PatientConstant.COMMENT_INVALID_STATUS) {
            LOGGER.error("--pay callback param comment status {} is not invalid and commId is {},orderSn {}", comment.getStatus(), commId,
                    info.getOrderSn());
            return;
        }
        comment.setStatus(PatientConstant.COMMENT_PENDING_AUDIT_STAUTS);
        comment.setChangedAt(new Date());
        this.drCommentDao.update(comment);
        // 3.修改评级会话表状态为已评价。
        ConsultSession session = this.consultSessionDao.get(comment.getConsultSessionId());
        if (session == null) {
            LOGGER.error("--pay callback param session is null and sessionId is {},orderSn {}", comment.getConsultSessionId(), info.getOrderSn());
            return;
        }
        if (session.getCommnetStatus() != null && session.getCommnetStatus() == ConsultSession.HAVE_COMMENT) {
            LOGGER.error("--pay callback param session status {} is already comm and sessionId is {},orderSn {}", session.getCommnetStatus(),
                    comment.getConsultSessionId(), info.getOrderSn());
            return;
        }
        session.setCommnetStatus(ConsultSession.HAVE_COMMENT);
        this.consultSessionDao.update(session);*/
        // 4.调用积分服务,给医生赠送积分。
        long doctorId = reward.getDoctorId();
        int point = info.getPoint();
        long payId = info.getId();
        int payMoney = info.getPrice();
        //this.payRemoteService.saveSendDrPoint(doctorId, patientId, point, payId, payMoney);
    }

    @Override
    public PayInfo findPayInfoByOrderSn(Long patientId, String orderSn) {
        return this.payInfoDao.findByUserAndOrderSn(patientId, PayInfo.PAY_USER_TYPE_PT, orderSn);
    }

    @Override
    public void updateOrderStatusByOrderNo(String orderNo, Integer status) {
        this.payInfoDao.updateOrderStatusByOrderNo(orderNo, status);
    }

    @Override
    public void updateNotifyPay(NotifyBusinessPayBO request) throws PatientBusinessException {
        String orderSn = request.getOrderSn();
        // 查询订单
        PayInfo payInfo = this.payInfoDao.findByOrderSn(orderSn);
        if (payInfo == null) {
            throw new PatientBusinessException(ExceptionCodes.PAY_ORDER_NOT_FIND);
        }
        // 支付成功
        if (request.getPayStatus() == NotifyBusinessPayBO.PAY_FAIL) {
            // 支付失败，开始记录失败原因等等
            LOGGER.info("订单：{} 支付失败， 错误提示信息: {}", orderSn, request.getErrMsg());
            // 设置错误信息
            payInfo.setFailMsg(request.getErrMsg());
            // 支付失败
            payInfo.setStatus(PayInfo.PAY_STATUS_FAIL);
            // 更新时间
            payInfo.setChangedAt(new Date());
            this.payInfoDao.update(payInfo);
            return;
        }
        Integer payInfoStatus = payInfo.getStatus();
        // 如果是待支付的,还有支付结果未确认的，才能修改状态，否则直接返回
        if (payInfoStatus != PayInfo.PAY_STATUS_PRE && payInfoStatus != PayInfo.PAY_STATUS_NOT_CONFIRMED) {
            LOGGER.error("打赏订单当前状态不正确，不能修改订单状态，订单号:{}", orderSn);
            return;
        }
        // 支付单号(第三方返回)
        payInfo.setThirdPaySn(request.getChannelTradeSn());
        // 支付成功
        payInfo.setStatus(PayInfo.PAY_STATUS_SUCCESS);
        payInfo.setChangedAt(new Date());// 更新时间
        this.payInfoDao.update(payInfo);// 更新
        if (payInfo.getStatus() == PayInfo.PAY_STATUS_SUCCESS) {
            // 创建支付回调记录
            this.payBackLogDao.save(new PayBackLog(payInfo.getId(), orderSn, PayBackLog.BACK_TYPE_REWARD));
            // 处理打赏,评价,会话状态
            this.handleAfterPay(payInfo);
        }
    }

}
