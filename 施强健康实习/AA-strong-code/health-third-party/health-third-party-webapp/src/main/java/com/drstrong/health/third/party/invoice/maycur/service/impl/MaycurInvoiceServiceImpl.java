package com.drstrong.health.third.party.invoice.maycur.service.impl;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoiceInfoItems;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.order.model.request.invoice.BizData;
import com.drstrong.health.order.model.request.invoice.MaycurCallBackParam;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.third.party.invoice.maycur.cache.MaycurCacheManager;
import com.drstrong.health.third.party.invoice.maycur.dto.response.MaycurInvoiceResult;
import com.drstrong.health.third.party.invoice.maycur.dto.response.MaycurResult;
import com.drstrong.health.third.party.invoice.maycur.dto.response.TokenResponse;
import com.drstrong.health.third.party.invoice.maycur.remote.plus.OrderRemotePlusService;
import com.drstrong.health.third.party.invoice.maycur.service.IMaycurInvoiceService;
import com.drstrong.health.third.party.invoice.maycur.utils.MaycurRequestUtil;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoicePrintingRequest;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoicingRequest;
import com.drstrong.health.third.party.model.invoice.maycur.response.InvoiceAttachmentInfo;
import com.drstrong.health.third.party.model.invoice.maycur.response.InvoiceInfo;
import com.drstrong.health.third.party.model.invoice.maycur.response.TokenCache;
import com.drstrong.health.third.party.model.storage.qniu.constant.QniuConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/06 18:10
 */
@Service
@Slf4j
public class MaycurInvoiceServiceImpl implements IMaycurInvoiceService {

    @Resource
    private MaycurCacheManager maycurCacheManager;

    @Resource
    private MaycurRequestUtil maycurRequestUtil;

    @Resource
    private OrderRemotePlusService orderRemotePlusService;

    @Value("${img.url}")
    private String imgUrl;

    @Override
    public TokenCache getTokenCache() {
        TokenCache tokenCache = maycurCacheManager.getToken();
        return null == tokenCache || tokenCache.isIllegal() ? refreshTokenCache() : tokenCache;
    }

    @Override
    public TokenCache refreshTokenCache() {
        MaycurResult<TokenResponse> tokenResult = maycurRequestUtil.getTokenId();
        TokenResponse tokenResponse = tokenResult.getResult();
        TokenCache tokenCache = new TokenCache();
        if (ObjectUtil.isNotNull(tokenResponse)) {
            tokenCache = new TokenCache(tokenResponse.getEntCode(), tokenResponse.getTokenId(), tokenResponse.getRefreshTokenId());
        }
        maycurCacheManager.setToken(tokenCache);
        return tokenCache;
    }

    @Override
    public Result<Void> importOrUpdateInvoiceApply(List<InvoicingRequest> invoicingRequests) {
        MaycurInvoiceResult maycurInvoiceResult = maycurRequestUtil.importOrUpdateInvoiceApply(invoicingRequests);
        if (null != maycurInvoiceResult) {
            return maycurInvoiceResult.isSuccess()
                    && StrUtil.isNotEmpty(maycurInvoiceResult.getMessageCode())
                    && StrUtil.equals(maycurInvoiceResult.getMessageCode(), MaycurInvoiceResult.SUCCESS_MESSAGE_CODE)
                    ? Result.success() : Result.failed(maycurInvoiceResult.getErrorMsg());
        } else {
            return Result.failed(ResultStatus.ERROR);
        }
    }

    @Override
    public MaycurCallbackResponse invoiceCallBackResult(MaycurInvoiceCallBackRequest request) {

        try {
            if (ObjectUtil.equal(Boolean.FALSE, checkIsOnline(request))) {
                log.info("手动开票默认返回true");
                return buildMaycurResponse("人工开票回调", Boolean.TRUE);
            }
            String bizCode = extractBizCode(request);
            request.setBizCode(bizCode);
            //中药请求编码规则：R+orderSn+yyyyMMdd 或者 R+OrderSn
            if (bizCode.startsWith("S") || bizCode.startsWith("R")) {
                int index = bizCode.indexOf("-");
                if (index != -1) {
                    bizCode = bizCode.substring(1, index);
                } else {
                    bizCode = bizCode.substring(1);
                }
            } else {
                //西药规则 orderSn+次数
                bizCode = bizCode.split("-")[0];
            }
            request.setOrderSn(bizCode);
            MaycurCallBackParam calloutParams = request.getCalloutParams();
            BizData bizData = calloutParams.getBizData();
            String pdfUrl = CharSequenceUtil.EMPTY;
            if (calloutParams != null) {
                if (bizData != null) {
                    pdfUrl = bizData.getPdfUrl();
                    if(StrUtil.isEmpty(pdfUrl)){
                      InvoicePrintingRequest invoicingRequest = buildInvoicePrintingRequest(bizData);
                    MaycurInvoiceResult<List<InvoiceAttachmentInfo>> invoiceResult = maycurRequestUtil.invoiceAttachmentQuery(invoicingRequest);
                        List<InvoiceAttachmentInfo> result = Optional.ofNullable(invoiceResult.getResult())
                                .map(jsonResult -> JSONObject.parseArray(String.valueOf(jsonResult), InvoiceAttachmentInfo.class))
                                .orElse(Collections.emptyList());
                        log.info("查询发票url结果，result:{}", result);
                        pdfUrl = result.isEmpty() ? CharSequenceUtil.EMPTY : result.get(0).getUrl();
                    }
                } else {
                    // 处理bizData为空的情况，例如打印日志或抛出异常
                    return buildMaycurResponse(String.format("orderSn:%s,bizData请求参数为空", request.getOrderSn()), Boolean.FALSE);
                }
            } else {
                // 处理calloutParams为空的情况，例如打印日志或抛出异常
                return buildMaycurResponse(String.format("orderSn:%s,calloutParams请求参数为空", request.getOrderSn()), Boolean.FALSE);
            }
            log.info("pdfUrl结果, pdfUrl:{}", pdfUrl);
            if (CharSequenceUtil.isEmpty(pdfUrl)) {
                //回调参数放入redis，定时任务扫描后再回调
                maycurCacheManager.setCallbackParam(request.getOrderSn(), request);
                return buildMaycurResponse("回调成功缺少pdfUrl,定时任务执行", Boolean.TRUE);
            }
            String fileName = bizData.getBizCode() + bizData.getInvoiceNumber() + ".pdf";
            String uploadPath = QniuConstant.BATH_PATH + QniuConstant.ORDER_INVOICE + DateUtil.getCurrentFormatDate() + "/" + fileName;
            // 去掉首字符/, 七牛云上传路径首字符不能是/
            String finalUploadPath = uploadPath.substring(1);
            CommonResponse commonResponse = maycurRequestUtil.uploadWithUrl(pdfUrl, finalUploadPath);
            if (commonResponse.isSuccess()) {
                bizData.setPdfUrl(imgUrl + uploadPath);
            } else {
                log.error("上传七牛云异常 finalUploadPath:{}", finalUploadPath);
                return MaycurCallbackResponse.builder().success(Boolean.FALSE).message("").build();
            }
            MaycurCallbackResponse data = orderRemotePlusService.maycurInvoiceReceive(request).getData();
            maycurCacheManager.delCallbackParam(request.getOrderSn());
            return data;
        } catch (Exception e) {
            log.error("maycur回调异常,msg:{}", e.getMessage());
            return buildMaycurResponse(e.getMessage(), Boolean.FALSE);
        }
    }

    private Boolean checkIsOnline(MaycurInvoiceCallBackRequest request) {
        return Optional.ofNullable(request)
                .map(MaycurInvoiceCallBackRequest::getCalloutParams)
                .map(MaycurCallBackParam::getBizData)
                .map(bizData -> StrUtil.equals(bizData.getImportedVia(), BizData.ONLINE))
                .orElse(Boolean.FALSE);
    }

    private String extractBizCode(MaycurInvoiceCallBackRequest request) {
        return Optional.ofNullable(request)
                .map(MaycurInvoiceCallBackRequest::getCalloutParams)
                .map(MaycurCallBackParam::getBizData)
                .map(BizData::getDocumentCorrelates)
                .filter(list -> !list.isEmpty())
                .map(list -> list.get(0).getBizCode())
                .orElse(null);
    }

    public InvoicePrintingRequest buildInvoicePrintingRequest(BizData bizData) {
        InvoicePrintingRequest invoicingRequest = new InvoicePrintingRequest();
        invoicingRequest.setDutyParagragh(bizData.getSellerTaxNumber());
        invoicingRequest.setEquipmentCode(bizData.getEquipmentCode());
        InvoiceInfoItems invoiceInfoItems = new InvoiceInfoItems();
        invoiceInfoItems.setInvoiceCode(bizData.getInvoiceBizCode());
        invoiceInfoItems.setInvoiceNumber(bizData.getInvoiceNumber());
        invoicingRequest.setInvoiceInfoItems(Arrays.asList(invoiceInfoItems));
        return invoicingRequest;
    }

    private MaycurCallbackResponse buildMaycurResponse(String message, boolean success) {
        return MaycurCallbackResponse.builder()
                .success(success)
                .message(message)
                .build();
    }
}
