package com.drstrong.health.im.config;

import cn.hutool.core.collection.CollUtil;
import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 首页会话数量配置
 */
@Component
@Data
@Slf4j
public class ConversationNumConfig {

    /**
     * 医生首页会话数量，默认500(不包含医生私聊群和置顶群)
     */
    @Value(value = "${common.doctor.index.conversation.num:500}")
    private Integer commonDoctorIndexConversationNumConfig;

    @ApolloJsonValue("${doctor.index.conversation.num:[]}")
    private List<DoctorIndexConversationConfig> doctorIndexConversationNumConfig;

    @Value("${conversation.num.version:4.6.2}")
    private String conversationNumVersion;

    @Data
    public static class DoctorIndexConversationConfig {
        /**
         * 医生ucId
         */
        private Long ucDoctorId;

        /**
         * 会话数量
         */
        private Integer conversationNum;
    }

    public boolean checkConversationNumVersion() {
        boolean flag = false;
        try {
            String version = RequestContextHolderUtil.getRequest().getHeader(HeaderConstant.HEADER_VERSION);
            log.info("医生首页会话列表优化version：{}, settingVersion:{}", version, conversationNumVersion);
            if (!StringUtils.isEmpty(version)) {
                flag = VersionUtil.compareGteVersion(version, conversationNumVersion);
            }
        } catch (Exception e) {
            log.error("医生首页会话列表优化-获取版本号异常：msg:{}", e.getMessage());
        }
        return flag;
    }

    public Integer getDoctorIndexConversationNum(Long ucDoctorId) {
        if (CollUtil.isEmpty(doctorIndexConversationNumConfig)) {
            return commonDoctorIndexConversationNumConfig;
        }
        Map<Long, Integer> doctorConversationNumMap = doctorIndexConversationNumConfig.stream()
                .collect(Collectors.toMap(DoctorIndexConversationConfig::getUcDoctorId, DoctorIndexConversationConfig::getConversationNum));
        return doctorConversationNumMap.getOrDefault(ucDoctorId, commonDoctorIndexConversationNumConfig);
    }
}
