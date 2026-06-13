package com.naiterui.ehp.bs.recommend.remote.plus;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.SunshineScanEffectiveRequest;
import com.drstrong.health.finance.model.request.policy.AllPolicyInfoRequest;
import com.drstrong.health.finance.model.request.policy.DoctorPolicyInfoBySkuCodesRequest;
import com.drstrong.health.finance.model.request.policy.OldPolicySynRequest;
import com.drstrong.health.finance.model.response.policy.AllPolicyInfoResponse;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.finance.model.response.policy.SkuCodePolicyDetailResponse;
import com.drstrong.health.finance.remote.api.DoctorSunshineIncomeRemoteApi;
import com.drstrong.health.finance.remote.api.MyIncomeRemoteApi;
import com.drstrong.health.finance.remote.api.PolicyInfoApi;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/11 11:18
 */
@Component
@Slf4j
public class FinanceFeignPlus {
    @Resource
    private MyIncomeRemoteApi myIncomeRemoteApi;

    @Resource
    private DoctorSunshineIncomeRemoteApi doctorSunshineIncomeRemoteApi;

    @Resource
    private PolicyInfoApi policyInfoApi;

    @Resource
    private RecomUtil recomUtil;

    /**
     * 同步老政策到新政策
     *
     * @author liuqiuyi
     * @date 2022/8/6 19:49
     */
    public void synOldPolicy(OldPolicySynRequest request) {

        log.info("invoke synOldPolicy.get() param:{}", request);
        try {
            Result<Void> result = policyInfoApi.synOldPolicy(request);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("invoke synOldPolicy.get() result is error!, result:{}", JSON.toJSONString(result));
            }
        } catch (Exception e) {
            log.error("invoke synOldPolicy.get() an error occurred!", e);
        }
    }

    public void scanInit(SunshineScanEffectiveRequest sunshineScanEffectiveRequest) {
        if (null == sunshineScanEffectiveRequest) {
            return;
        }

        try {
            doctorSunshineIncomeRemoteApi.scanInit(sunshineScanEffectiveRequest);
        } catch (Exception e) {
            log.info("初始化模式二医生扫码失败", e);
        }
    }


    public void scanEffective(SunshineScanEffectiveRequest sunshineScanEffectiveRequest) {
        if (null == sunshineScanEffectiveRequest) {
            return;
        }

        try {
            doctorSunshineIncomeRemoteApi.scanEffective(sunshineScanEffectiveRequest);
        } catch (Exception e) {
            log.info("生效模式二医生扫码失败", e);
        }
    }

    public Boolean judgeIsModelTwo(Long ucDoctorId) {
        if (null == ucDoctorId) {
            return false;
        }

        try {
            Result<Boolean> result = myIncomeRemoteApi.judgeIsModelTwo(ucDoctorId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.info("校验是否为模式二医生失败", e);
        }

        return false;
    }

    public List<CommonPolicyInfoResponse> getDoctorPolicyBySkuCodeListAndUcDoctorId(DoctorPolicyInfoBySkuCodesRequest request) {
        List<CommonPolicyInfoResponse> responses = Collections.emptyList();
        try {
            log.info("getDoctorPolicyBySkuCodeListAndUcDoctorId param:{}", request);

            // 调用接口并获取返回结果
            Result<List<CommonPolicyInfoResponse>> result = policyInfoApi.getDoctorPolicyBySkuCodeListAndUcDoctorId(request);

            // 截取长日志，如果日志长度超过固定个字符
            String resultLog = recomUtil.getSimpleLog(result);

            // 打印日志
            log.info("getDoctorPolicyBySkuCodeListAndUcDoctorId result:{}", resultLog);

            // 获取返回的数据
            responses = result.getData();
        } catch (Exception e) {
            log.error("getDoctorPolicyBySkuCodeListAndUcDoctorId 失败 e:{}", e.toString());
        }
        return responses;
    }

    public List<AllPolicyInfoResponse> getAllPolicy(AllPolicyInfoRequest request) {
        List<AllPolicyInfoResponse> responses = Collections.emptyList();
        try {
            log.info("getAllPolicy param:{}",request);
            Result<List<AllPolicyInfoResponse>> result = policyInfoApi.getAllPolicy(request);
            log.info("getAllPolicy result:{}",result);
            responses = result.getData();
        } catch (Exception e) {
            log.error("getAllPolicy 失败 e:{}", e.toString());
        }
        return responses;
    }

    public SkuCodePolicyDetailResponse skuCodePolicyDetail(String skuCode) {
        try {
            log.info("skuCodePolicyDetail param:{}",skuCode);
            Result<SkuCodePolicyDetailResponse> result = policyInfoApi.skuCodePolicyDetail(skuCode);
            log.info("skuCodePolicyDetail result:{}",result);
            return result.getData();
        } catch (Exception e) {
            log.error("skuCodePolicyDetail 失败 e:{}", e.toString());
        }
        return null;
    }


    public List<CommonPolicyInfoResponse> getNewPolicyByOriginalPolicyIds(Set<Long> oldPolicyIds) {
        List<CommonPolicyInfoResponse> responses = Collections.emptyList();
        try {
            log.info("getNewPolicyByOriginalPolicyIds param:{}",oldPolicyIds);
            Result<List<CommonPolicyInfoResponse>> result = policyInfoApi.getNewPolicyByOriginalPolicyIds(oldPolicyIds);
            log.info("getNewPolicyByOriginalPolicyIds 结束");
            responses = result.getData();
        } catch (Exception e) {
            log.error("getNewPolicyByOriginalPolicyIds 失败 e:{}", e.toString());
        }
        return responses;
    }
}
