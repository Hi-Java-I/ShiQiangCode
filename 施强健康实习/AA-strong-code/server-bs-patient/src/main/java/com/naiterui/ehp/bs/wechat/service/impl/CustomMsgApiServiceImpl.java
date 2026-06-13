package com.naiterui.ehp.bs.wechat.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.naiterui.ehp.bs.patient.dto.recommend.LatestPrescriptionDoctorDTO;
import com.naiterui.ehp.bs.patient.feign.RecomFeginClient;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.wechat.param.custom.BaseCustomParam;
import com.naiterui.ehp.bs.wechat.param.custom.TextMsgParam;
import com.naiterui.ehp.bs.wechat.protocol.msg.custom.CustomMsg;
import com.naiterui.ehp.bs.wechat.service.IAccessTokenService;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.utils.WeChatApiUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * @author zhoupeipei
 * @date 2019-06-18 15:42
 * @since 1.0.0
 */
@Slf4j
@Service
public class CustomMsgApiServiceImpl implements ICustomMsgApiService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomMsgApiServiceImpl.class);
    @Autowired
    IAccessTokenService accessTokenService;


    public static final int DOCTOR_LIST = 1;
    public static final int MEDICATION_GUIDE = 2;
    public static final int PRESCRIPTION = 2;
    public static final int ORDER_LIST = 3;
    public static final int CUSTOMER_SERVICE = 4;
    public static final int DOCTOR_ASSISTANT = 6;

    String index = ConfigKeyUtil.getString("wachat.miniprogram.path.index");
//    String doctorList = ConfigKeyUtil.getString("wachat.miniprogram.path.doctorList");


//    String doctorDetail = ConfigKeyUtil.getString("wx.miniprogram.path.doctorList");
    String cart = ConfigKeyUtil.getString("wachat.miniprogram.path.cart");
//    String order = ConfigKeyUtil.getString("wachat.miniprogram.path.order");


    @Value("${wechat.reply.default:请输入对应的数字选择您要咨询的问题： \n【1】如何联系医生%s\n【2】用药指导%s\n【3】复诊复购%s\n【4】订单物流%s \n【5】联系人工客服}")
    private String defaultMessage;


    /**
     * 医生列表
     */
    @Value("${wechat.reply.mini-program.doctor-list.path}")
    private String doctorList;

    @Value("${wechat.reply.mini-program.doctor-list.msg:点击链接与医生交流}")
    private String doctorListMsg;




    /**
     * 用药指导（医生详情-最近开方）
     */
    @Value("${wechat.reply.mini-program.doctor-detail.path}")
    private String doctorDetail;

    /**
     * 用药指导（医生详情-最近开方）
     */
    @Value("${wechat.reply.mini-program.medication-guide.msg:点击联系}")
    private String medicationGuideMsg;



    /**
     * 复诊复购（我的处方）
     */
    @Value("${wechat.reply.mini-program.prescription.path}")
    private String prescription;

    @Value("${wechat.reply.mini-program.prescription.msg:点击}")
    private String prescriptionMsg;



    /**
     * 订单
     */
    @Value("${wechat.reply.mini-program.order.path}")
    private String order;

    @Value("${wechat.reply.mini-program.order.msg:点击查询}")
    private String orderMsg;


    /**
     * 联系客服
     */
    @Value("${wechat.reply.customer-service.path}")
    private String customerService;

    @Value("${wechat.reply.customer-service.msg}")
    private String customerServiceMsg;



    /**
     * 6
     */
    @Value("${wechat.reply.doctor-assistant.path}")
    private String doctorAssistant;

    @Value("${wechat.reply.doctor-assistant.msg}")
    private String doctorAssistantMsg;


    @Autowired
    private RecomFeginClient recomFeginClient;

    @Override
    public void sendSystemMsg(Integer agencyId, String openId, String content) {
        if (StringUtils.isEmpty(openId) || StringUtils.isEmpty(content)) {
            LOGGER.error("系统客服消息发送参数异常，openId{};content:{}", openId, content);
        }
        TextMsgParam textMsgParam = new TextMsgParam(openId, content);
        sendCustomMsg(agencyId, textMsgParam);
    }

    @Override
    public void sendSystemMsgByNavigationWords(Long ucPatientId, Integer agencyId, String openId, String navigationWords) {

        int navigation = 0;
        try {
            navigation = Integer.parseInt(navigationWords);
        } catch (NumberFormatException e) {
            LOGGER.warn("用户输入内容非导航词，发送默认消息");
        }

        String content = null;
        switch (navigation) {
            case DOCTOR_LIST:
                content = doctorListMsg + doctorList;
                break;
//            case MEDICATION_GUIDE:
//                content = medicationGuideMsg + getPrescriptionDoctor(ucPatientId, agencyId);
//                break;
            case PRESCRIPTION:
                content = prescriptionMsg + prescription;
                break;
            case ORDER_LIST:
                content = orderMsg + order;
                break;
            case CUSTOMER_SERVICE:
                content = customerServiceMsg + customerService;
                break;
//            case DOCTOR_ASSISTANT:
//                content = doctorAssistantMsg + doctorAssistant;
//                break;
            default:
                content = String.format(defaultMessage, doctorList, prescription, order, customerService);
                log.info("content:{}", content);
                break;
        }
        TextMsgParam textMsgParam = new TextMsgParam(openId, content);
        sendCustomMsg(agencyId, textMsgParam);
    }

    /**
     * 获取最近一次开方医生详情，拼接参数
     * @param ucPatientId
     * @param agencyId
     * @return
     */
    private String getPrescriptionDoctor(Long ucPatientId, Integer agencyId){
        LatestPrescriptionDoctorDTO doctorPrescription = null;
        if (Objects.isNull(ucPatientId)){
            LOGGER.warn("ucPatientId为空，直接返回医生列表", ucPatientId);
            return doctorList;
        }
        try {
            doctorPrescription = recomFeginClient.getLatestPrescriptionDoctor(ucPatientId);
        } catch (Exception e) {
            LOGGER.error("获取最近一次开方医生信息异常ucPatientId：{}", ucPatientId, e);
        }
        if(Objects.nonNull(doctorPrescription)){
            return String.format(doctorDetail, doctorPrescription.getUcDoctorId(), doctorPrescription.getDoctorId(), agencyId);
        }else {
            return doctorList;
        }
    }

    @Override
    public void sendCustomMsg(Integer agencyId, BaseCustomParam customMsgParam) {
        CustomMsg customMsg = Optional.ofNullable(customMsgParam).
                map(customParam -> customParam.getCustomProtocol()).orElse(null);
        Optional.ofNullable(customMsg)
                .ifPresent(msg -> WeChatApiUtil.sendCustomMsg(accessTokenService.accessTokenSaaS(agencyId), msg));

    }
}
