package com.naiterui.ehp.bs.recommend.service.properties;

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
import java.util.Random;

@Component
@Data
@Slf4j
public class RecommendConfigProperties {

    @Value("${recom.audit.random.min:8}")
    private int recomAuditRandomMin;

    @Value("${recom.audit.random.max:15}")
    private int recomAuditRandomMax;

    @Value("${version.union.preInstance.imMsg:4.5.9}")
    private String versionUnionPreInstanceImMsg;

    /**
     * 药品推荐配置
     * [
     * {
     * "recommendDesc": "推荐处方",
     * "weight": 1,
     * "rpRecommendType": 1
     * },
     * {
     * "recommendDesc": "套餐",
     * "weight": 2,
     * "rpRecommendType": 3
     * }
     * ]
     */
    @ApolloJsonValue("${recommend.drugRecommendConfigs:[]}")
    private List<DrugRecommendConfig> drugRecommendConfigs;

    /**
     * 最优结果配置
     * [
     * {
     * "bestResultDesc": "患者价格最优",
     * "weight": 2,
     * "bestResultType": 1
     * },
     * {
     * "bestResultDesc": "医生提成最优",
     * "weight": 1,
     * "bestResultType": 2
     * }
     * ]
     */
    @ApolloJsonValue("${recommend.bestResultConfigs:[]}")
    private List<BestResultConfig> bestResultConfigs;


    /**
     * 阳光化收入结算联合消息类型发送版本校验
     */
    public boolean checkSendUnionImMsgVersion() {
        boolean flag = false;
        try {
            String version = RequestContextHolderUtil.getRequest().getHeader(HeaderConstant.HEADER_VERSION);
            log.info("发送处方实例version：{}, settingVersion:{}", version, versionUnionPreInstanceImMsg);
            if (!StringUtils.isEmpty(version)) {
                flag = VersionUtil.compareGteVersion(version, versionUnionPreInstanceImMsg);
            }
        } catch (Exception e) {
            log.error("处方实例IM消息兼容-获取版本号异常：msg:{}", e.getMessage());
        }
        return flag;
    }

    @Data
    public static class DrugRecommendConfig {
        /**
         * 推荐描述
         */
        private String recommendDesc;

        /**
         * 推荐权重
         */
        private Integer weight;

        /**
         * 推荐类型
         */
        private Integer rpRecommendType;
    }

    @Data
    public static class BestResultConfig {
        /**
         * 最优描述
         */
        private String bestResultDesc;

        /**
         * 推荐权重
         */
        private Integer weight;

        /**
         * 最优类型
         */
        private Integer bestResultType;
    }

    /**
     * 处方审核时间（5s-10s随机）
     *
     * @return
     */
    public Integer getRecomAuditTime() {
        int min = Math.max(1, recomAuditRandomMin);
        int max = Math.max(min + 1, recomAuditRandomMax);
        return new Random().nextInt(max - min + 1) + min;
    }
}
