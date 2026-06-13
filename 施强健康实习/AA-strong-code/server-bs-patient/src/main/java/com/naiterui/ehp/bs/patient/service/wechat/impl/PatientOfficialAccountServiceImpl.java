package com.naiterui.ehp.bs.patient.service.wechat.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.naiterui.ehp.bp.bo.patient.wechat.PatientCheckAttentionRequest;
import com.naiterui.ehp.bp.bo.patient.wechat.PatientCheckAttentionVO;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.patient.mq.handler.HealthLogMqHandler;
import com.naiterui.ehp.bs.patient.service.IPatientMybatisService;
import com.naiterui.ehp.bs.patient.service.wechat.PatientOfficialAccountService;
import com.naiterui.ehp.bs.wechat.protocol.result.UserInfo;
import com.naiterui.ehp.bs.wechat.service.IWeChatUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/4/18 10:55
 */
@Slf4j
@Service
public class PatientOfficialAccountServiceImpl implements PatientOfficialAccountService {

    @Resource
    IPatientMybatisService patientMybatisService;

    @Resource
    IWeChatUserService weChatUserService;

    @Resource
    HealthLogMqHandler healthLogMqHandler;

    /**
     * 引导关注公众号的总开关
     * <p>
     * 示例:  attention.official.account.init =  {'pay_success':true,'mini_program_home_page':true}
     */
    @Value("#{${attention.official.account.init}}")
    private Map<String, Boolean> attentionOfficialAccountInitMap;

    /**
     * 跳转链接配置项
     * <p>
     * 示例:  wechat.jumpLink.init =  {'pay_success':'','mini_program_home_page':''}
     */
    @Value("#{${wechat.jumpLink.init}}")
    private Map<String, String> wechatJumpLinkInitMap;

    /**
     * 校验患者是否关注公众号
     *
     * @param patientCheckAttentionRequest
     * @param patientCheckAttentionRequest
     * @param ucUserId
     * @author liuqiuyi
     * @date 2024/4/18 10:54
     */
    @Override
    public PatientCheckAttentionVO checkAttention(PatientCheckAttentionRequest patientCheckAttentionRequest, Long ucUserId) {
        // 1.总开关校验
        Boolean flag = attentionOfficialAccountInitMap.getOrDefault(patientCheckAttentionRequest.getRequestSource(), Boolean.FALSE);
        if (Objects.equals(Boolean.FALSE, flag)) {
            log.info("当前业务场景未启用，默认返回已关注，业务场景为：{}", patientCheckAttentionRequest.getRequestSource());
            return PatientCheckAttentionVO.builder().subscribe(Boolean.TRUE).build();
        }
        // 2.查询patient表获取openId
        Patient patient = patientMybatisService.getPatientByUcUserId(ucUserId);
        Assert.notNull(patient, () -> new BusinessException("用户不存在"));
        if (StrUtil.isBlank(patient.getOpenId())) {
            log.info("当前患者openId为空，返回未关注，患者id为：{}", ucUserId);
            return PatientCheckAttentionVO.builder().subscribe(Boolean.FALSE).jumpLink(wechatJumpLinkInitMap.get(patientCheckAttentionRequest.getRequestSource())).build();
        }
        // 3.调用微信接口，判断是否关注公众号
        UserInfo userInfo = weChatUserService.userInfo(patient.getAgencyId(), patient.getOpenId());
        if (Objects.isNull(userInfo) || Objects.equals(UserInfo.SUBSCRIBE_NO, userInfo.getSubscribe())) {
            return PatientCheckAttentionVO.builder().subscribe(Boolean.FALSE).jumpLink(wechatJumpLinkInitMap.get(patientCheckAttentionRequest.getRequestSource())).build();
        } else {
            return PatientCheckAttentionVO.builder().subscribe(Boolean.TRUE).build();
        }
    }

    /**
     * 保存患者点击链接事件
     *
     * @param patientCheckAttentionRequest
     * @param userId
     * @author liuqiuyi
     * @date 2024/4/18 15:30
     */
    @Override
    public void saveGetAttentionEvent(PatientCheckAttentionRequest patientCheckAttentionRequest, Long userId) {
        String requestSource = patientCheckAttentionRequest.getRequestSource();
        String jumpLink = wechatJumpLinkInitMap.get(requestSource);
        healthLogMqHandler.sendSaveGetAttentionEvent(requestSource, jumpLink, userId);
    }
}
