package com.drstrong.health.third.party.invoice.maycur.utils;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.strong.storage.client.StorageClient;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.sleuth.utils.TraceUtil;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.invoice.maycur.dto.response.MaycurInvoiceResult;
import com.drstrong.health.third.party.invoice.maycur.dto.response.MaycurResult;
import com.drstrong.health.third.party.invoice.maycur.dto.response.TokenResponse;
import com.drstrong.health.third.party.invoice.maycur.properties.MaycurProperties;
import com.drstrong.health.third.party.invoice.maycur.service.IMaycurInvoiceService;
import com.drstrong.health.third.party.model.invoice.maycur.constant.InvoiceConstant;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoicePrintingRequest;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoicingRequest;
import com.drstrong.health.third.party.model.invoice.maycur.response.InvoiceAttachmentInfo;
import com.drstrong.health.third.party.model.invoice.maycur.response.InvoiceInfo;
import com.drstrong.health.third.party.model.invoice.maycur.response.TokenCache;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteMappingRequest;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.route.service.IRouteService;
import lombok.extern.slf4j.Slf4j;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/06 15:13
 */
@Component
@Slf4j
public class MaycurRequestUtil {

    @Resource
    private MaycurProperties maycurProperties;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private IMaycurInvoiceService maycurInvoiceService;

    @Resource
    private IRouteService iRouteService;

    @Autowired
    private StorageClient storageClient;

    @Value("${spring.profiles.active}")
    private String env;

    /**
     * 调用每刻<企业openAPI登录接口> API
     *
     * @return
     */
    public MaycurResult<TokenResponse> getTokenId() {
        String result = CharSequenceUtil.EMPTY;
        HashMap<String, Object> tokenRequestMap = new HashMap<>();
        try {
            Long timestamps = DateUtil.getCurrentTimeMillis();
            tokenRequestMap.put("secret", maycurProperties.getSecret(timestamps));
            tokenRequestMap.put("appCode", maycurProperties.getAppCode());
            tokenRequestMap.put("timestamp", timestamps);
            tokenRequestMap.put("Content-Type", "application/json");
            log.info("[每刻]获取token, url:{}, param:{}", maycurProperties.getAuthLoginUrl(), tokenRequestMap);
            result = HttpUtil.createPost(maycurProperties.getAuthLoginUrl()).contentType("application/json").body(JSON.toJSONString(tokenRequestMap)).execute().body();
            MaycurResult<TokenResponse> maycurResult = JSON.parseObject(result, MaycurResult.class);
            maycurResult.setClaszz(TokenResponse.class);
            log.info("[每刻]获取token, result:{}", maycurResult);
            return maycurResult;
        } catch (Exception e) {
            log.error("[每刻]获取token失败", e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.MAYCUR.getValue(), maycurProperties.getAuthLoginUrl(), JSON.toJSONString(tokenRequestMap), result);
            throw new BusinessException(ResultStatus.ERROR);
        }
    }


    /**
     * 调用每刻<开票申请单导入和更新>API
     *
     * @param invoicingRequests
     * @return
     */
    public MaycurInvoiceResult importOrUpdateInvoiceApply(List<InvoicingRequest> invoicingRequests) {
        String result = CharSequenceUtil.EMPTY;
        HashMap<String, String> requestHeaderMap = new HashMap<>();
        try {
            TokenCache tokenCache = maycurInvoiceService.getTokenCache();
            requestHeaderMap.put("entCode", tokenCache.getEntCode());
            requestHeaderMap.put("tokenId", tokenCache.getTokenId());
            requestHeaderMap.put("contentType", "application/json");
            buildMaycurRequestParam(invoicingRequests);
            log.info("[每刻]开票申请单导入和更新request, url:{}, param:{}", maycurProperties.getApplicationOaBatchUrl(), JSONUtil.toJsonStr(invoicingRequests));
            result = HttpUtil.createPost(maycurProperties.getApplicationOaBatchUrl()).addHeaders(requestHeaderMap).body(JSON.toJSONString(invoicingRequests)).execute().body();
            MaycurInvoiceResult maycurResult = JSON.parseObject(result, MaycurInvoiceResult.class);
            log.info("[每刻]开票申请单导入和更新response, result:{}", maycurResult);
            return maycurResult;
        } catch (Exception e) {
            log.error("[每刻]开票申请单导入和更新", e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.MAYCUR.getValue(), maycurProperties.getApplicationOaBatchUrl(), JSON.toJSONString(invoicingRequests), result);
            throw new BusinessException(ResultStatus.ERROR);
        }
    }


    /**
     * 调用每刻<电子发票文件路径查询接口>API
     *
     * @param invoicingRequests
     * @return
     */
    @Deprecated
    public MaycurInvoiceResult<List<InvoiceInfo>> invoicePrinting(InvoicePrintingRequest invoicingRequests) {
        String result = CharSequenceUtil.EMPTY;
        HashMap<String, String> requestHeaderMap = new HashMap<>();
        try {
            TokenCache tokenCache = maycurInvoiceService.getTokenCache();
            requestHeaderMap.put("entCode", tokenCache.getEntCode());
            requestHeaderMap.put("tokenId", tokenCache.getTokenId());
            requestHeaderMap.put("contentType", "application/json");
            log.info("[每刻]电子发票文件路径查询接口request, url:{}, param:{}", maycurProperties.getInvoicePrintingUrl(), JSONUtil.toJsonStr(invoicingRequests));
            result = HttpUtil.createPost(maycurProperties.getInvoicePrintingUrl()).addHeaders(requestHeaderMap).body(JSON.toJSONString(invoicingRequests)).execute().body();
            MaycurInvoiceResult maycurResult = JSON.parseObject(result, MaycurInvoiceResult.class);
            maycurResult.setClaszz(InvoiceInfo.class);
            log.info("[每刻]电子发票文件路径查询接口response, result:{}", maycurResult);
            return maycurResult;
        } catch (Exception e) {
            log.error("[每刻]电子发票文件路径查询接口", e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.MAYCUR.getValue(), maycurProperties.getInvoicePrintingUrl(), JSON.toJSONString(invoicingRequests), result);
            throw new BusinessException(ResultStatus.ERROR);
        }
    }

    /**
     * 调用每刻<电子发票文件路径查询接口>API
     *
     * @param invoicingRequests
     * @return
     */
    public MaycurInvoiceResult<List<InvoiceAttachmentInfo>> invoiceAttachmentQuery(InvoicePrintingRequest invoicingRequests) {
        String result = CharSequenceUtil.EMPTY;
        HashMap<String, String> requestHeaderMap = new HashMap<>();
        try {
            TokenCache tokenCache = maycurInvoiceService.getTokenCache();
            requestHeaderMap.put("entCode", tokenCache.getEntCode());
            requestHeaderMap.put("tokenId", tokenCache.getTokenId());
            requestHeaderMap.put("contentType", "application/json");
            log.info("[每刻][电票]电子发票文件路径查询接口request, url:{}, param:{}", maycurProperties.getInvoicePrintingUrl(), JSONUtil.toJsonStr(invoicingRequests));
            result = HttpUtil.createPost(maycurProperties.getInvoiceAttachmentQueryUrl()).addHeaders(requestHeaderMap).body(JSON.toJSONString(invoicingRequests)).execute().body();
            MaycurInvoiceResult maycurResult = JSON.parseObject(result, MaycurInvoiceResult.class);
            maycurResult.setClaszz(InvoiceAttachmentInfo.class);
            log.info("[每刻][电票]电子发票文件路径查询接口response, result:{}", maycurResult);
            return maycurResult;
        } catch (Exception e) {
            log.error("[每刻][电票]电子发票文件路径查询接口", e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.MAYCUR.getValue(), maycurProperties.getInvoiceAttachmentQueryUrl(), JSON.toJSONString(invoicingRequests), result);
            throw new BusinessException(ResultStatus.ERROR);
        }
    }


    public void buildMaycurRequestParam(List<InvoicingRequest> invoicingRequests) {
        String currentEnv = TraceUtil.getCurrentEnv();
        String targetEnv = TraceUtil.getTargetEnv();
        log.info("每刻api调用环境,env:{}, currentEnv:{}, targetEnv:{}", env, currentEnv, targetEnv);
        invoicingRequests.forEach(r -> {
            try {
                r.setEstimatedDate(DateUtil.getCurrentTimeMillis());
                if (!env.contains(InvoiceConstant.PRODUCT_ENV)) {
                    r.setLegalEntityBizCode(InvoiceConstant.TEST_LEGALENTITY_BIZ_CODE);
                    r.setSubmitterBizCode(InvoiceConstant.APPLICANT_BIZ_CODE);
                }
                //灰度发布，记录环境信息
                RouteMappingRequest request = new RouteMappingRequest();
                request.setBusinessId(r.getBizCode());
                request.setCallbackType(RouteConstant.MAYCUR_INVOICE_RECEIVE);
                request.setEnv(currentEnv);
                request.setTargetEnv(targetEnv);
                iRouteService.recordMapping(request);
            } catch (Exception e) {
                log.info("请求每刻api异常，msg:{}", e.getMessage());
            }
        });
    }

    public CommonResponse uploadWithUrl(String downloadUrl, String uploadUrl) {
        log.info("uploadWithUrl根据url上传文件,downloadUrl:[{}],uploadUrl:[{}]", downloadUrl, uploadUrl);
        if (StringUtils.isEmpty(downloadUrl) || StringUtils.isEmpty(downloadUrl)) {
            return CommonResponse.fail("参数不能为null");
        }
        CommonResponse<Void> result = CommonResponse.success();
        OkHttpClient okHttpClient = new OkHttpClient();
        Request request = new Request.Builder().url(downloadUrl).build();
        Call call = okHttpClient.newCall(request);
        Response execute = null;
        try {
            execute = call.execute();
            if (execute.isSuccessful()) {
                log.info("download file from maycur success, downloadUrl:[{}]", downloadUrl);
                storageClient.upload(uploadUrl, execute.body().bytes());
                log.info("upload file to qiniu success,uploadUrl:[{}]", uploadUrl);
            }
            log.info("download file from maycur,OkHttpClient返回结果：[{}]", execute);
        } catch (Exception e) {
            log.error("download file from maycur failed, downloadUrl:[{}], caused by:", downloadUrl, e);
            result = CommonResponse.fail(e.getMessage());
        }
        log.info("uploadWithUrl根据url上传文件,downloadUrl:[{}],uploadUrl:[{}]，结果：[{}]", downloadUrl, uploadUrl, result);
        return result;
    }
}
