package com.drstrong.health.third.party.tax.linlong.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AgencyIdEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.TaxStatusRequest;
import com.drstrong.health.third.party.enums.LinLongCallbackContractEnum;
import com.drstrong.health.third.party.enums.LinLongTaxBizEnum;
import com.drstrong.health.third.party.model.tax.linlong.request.*;
import com.drstrong.health.third.party.model.tax.linlong.response.BizStatusModel;
import com.drstrong.health.third.party.tax.linlong.dto.response.LinLongResult;
import com.drstrong.health.third.party.model.tax.linlong.response.UserContractModel;
import com.drstrong.health.third.party.model.tax.linlong.response.UserStatusResponse;
import com.drstrong.health.third.party.tax.linlong.dto.request.LinLongRequest;
import com.drstrong.health.third.party.tax.linlong.properties.LinLongProperties;
import com.drstrong.health.third.party.tax.linlong.remote.FinanceRemoteApi;
import com.drstrong.health.third.party.tax.linlong.remote.UcUserContractFacadePlus;
import com.drstrong.health.third.party.tax.linlong.utils.LocalDateUtil;
import com.drstrong.health.third.party.tax.service.ITaxService;
import com.drstrong.health.third.party.tax.linlong.utils.LinLongRequestUtils;
import com.drstrong.health.user.dto.request.contract.ContractReceiveRequest;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.drstrong.health.user.enums.CompanyTypeEnum;
import com.drstrong.health.user.enums.TemplateCodeEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 21:00
 */
@Service
@Slf4j
public class LinLongTaxServiceImpl implements ITaxService {
    @Resource
    private LinLongRequestUtils linLongRequestUtils;
    @Resource
    private LinLongProperties linLongProperties;
    @Resource
    private FinanceRemoteApi financeRemoteApi;
    @Resource
    private UcUserContractFacadePlus ucUserContractFacadePlus;

    @Override
    public LinLongResult<Void> userAudit(UserAuditRequest userAuditRequestList) {
        return userBatchAudit(Collections.singletonList(userAuditRequestList));
    }

    @Override
    public LinLongResult<Void> userBatchAudit(List<UserAuditRequest> userAuditRequestList) {
        Ensure.that(userAuditRequestList).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (CollUtil.isNotEmpty(userAuditRequestList)) {
            List<List<UserAuditRequest>> userBatchList = ListUtil.split(userAuditRequestList, 50);

            for (List<UserAuditRequest> userList : userBatchList) {
                userList.forEach(x -> x.setTenantId(linLongRequestUtils.convertTenantId(x.getTenantId())));
                LinLongRequest linLongRequest = new LinLongRequest();
                TreeMap<String, Object> params = new TreeMap<>();
                params.put("userList", userList);
                linLongRequest.setParams(params);
                linLongRequest.setUrl(linLongProperties.getUserBatchUrl());
                LinLongResult<Void> execute = linLongRequestUtils.execute(linLongRequest);
                if (null != execute && Boolean.FALSE.equals(execute.isSuccess())) {
                    log.error("[霖拢云]url:{}, result:{}", linLongRequest.getUrl(), execute);
                    return execute;
                }
            }
        }
        return LinLongResult.success();
    }

    @Override
    public LinLongResult<BizStatusModel> userBizAudit(UserBizStatusRequest userBizStatusRequest) {
        Ensure.that(userBizStatusRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        LinLongRequest linLongRequest = new LinLongRequest();
        linLongRequest.setUrl(linLongProperties.getUserBizStatusUrl());
        userBizStatusRequest.setTenantId(linLongRequestUtils.convertTenantId(userBizStatusRequest.getTenantId()));
        linLongRequest.setParams(BeanUtil.beanToMap(userBizStatusRequest));
        return linLongRequestUtils.execute(linLongRequest, BizStatusModel.class);
    }

    @Override
    public LinLongResult<Void> userFile(UserFileRequest userFileRequest) {
        Ensure.that(userFileRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        LinLongRequest linLongRequest = new LinLongRequest();
        linLongRequest.setUrl(linLongProperties.getUserFileUrl());
        userFileRequest.setTenantId(linLongRequestUtils.convertTenantId(userFileRequest.getTenantId()));
        linLongRequest.setParams(BeanUtil.beanToMap(userFileRequest));
        return linLongRequestUtils.execute(linLongRequest);
    }

    @Override
    public LinLongResult<Void> contractApply(ContractApplyRequest contractApplyRequest) {
        Ensure.that(contractApplyRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        LinLongRequest linLongRequest = new LinLongRequest();
        linLongRequest.setUrl(linLongProperties.getContractApplyUrl());
        contractApplyRequest.setContractType(LinLongCallbackContractEnum.getValueByStrongValue(contractApplyRequest.getContractTemplateCode()));
        contractApplyRequest.setContractTemplateId(linLongRequestUtils.convertContractIdByTemplateCode(contractApplyRequest.getContractTemplateCode(), contractApplyRequest.getTenantId()));
        contractApplyRequest.setTenantId(linLongRequestUtils.convertTenantId(contractApplyRequest.getTenantId()));
        linLongRequest.setParams(BeanUtil.beanToMap(contractApplyRequest));
        return linLongRequestUtils.execute(linLongRequest);
    }

    @Override
    public Result<Void> linLongTaxReceive(List<TaxReceiveRequest> taxReceiveRequestList) {
        if (CollUtil.isEmpty(taxReceiveRequestList)) {
            log.warn("[霖拢云]接收税务状态请求集合为空， param:{}", taxReceiveRequestList);
            return Result.success();
        }

        financeRemoteApi.taxStatusReceive(convertToTaxStatusRequestList(taxReceiveRequestList));
        return Result.success();
    }

    private List<TaxStatusRequest> convertToTaxStatusRequestList(List<TaxReceiveRequest> taxReceiveRequestList) {
        List<TaxStatusRequest> taxStatusRequestList = Lists.newArrayList();

        taxReceiveRequestList.forEach(x -> {
            TaxStatusRequest taxStatusRequest = new TaxStatusRequest();
            taxStatusRequest.setAgencyId(linLongRequestUtils.convertAgencyId(x.getCompanyId()));
            taxStatusRequest.setIdCard(x.getIdCard());
            taxStatusRequest.setRemarks(x.getTaxMessage());
            taxStatusRequest.setTaxStatus(LinLongTaxBizEnum.getStrongValueByValue(x.getTaxStatus()));
            taxStatusRequest.setAuditStatus(x.getAuditStatus());
            taxStatusRequestList.add(taxStatusRequest);
        });
        return taxStatusRequestList;
    }

    @Override
    public LinLongResult<UserContractModel> userContractListQuery(UserContractListQueryRequest userContractListQueryRequest) {
        Ensure.that(userContractListQueryRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        LinLongRequest linLongRequest = new LinLongRequest();
        linLongRequest.setUrl(linLongProperties.getUserContractListQueryUrl());
        userContractListQueryRequest.setTenantId(linLongRequestUtils.convertTenantId(userContractListQueryRequest.getTenantId()));
        linLongRequest.setParams(BeanUtil.beanToMap(userContractListQueryRequest));
        LinLongResult<UserContractModel> result = linLongRequestUtils.execute(linLongRequest, UserContractModel.class);

        if (null != result && CollUtil.isNotEmpty(result.getDataList())) {
            List<UserContractModel> data = result.getDataList();
            data.forEach(x -> {
                x.setContractTemplateCode(LinLongCallbackContractEnum.getStrongValueByValue(x.getContractType()));
                if (TemplateCodeEnum.AUTHORIZED_AGENCY_AGREEMENT.getCode().equalsIgnoreCase(x.getContractTemplateCode())) {
                    x.setTenantId(AgencyIdEnum.TRIPARTITE_COMPANY.getCode());
                } else {
                    x.setTenantId(linLongRequestUtils.convertAgencyId(x.getTenantId()));
                }

            });
            result.setDataList(data);
        }
        return result;
    }

    @Override
    public Result<Void> linLongContractReceive(List<LinLongContractReceiveRequest> contractReceiveRequestList) {
        if (CollUtil.isEmpty(contractReceiveRequestList)) {
            log.warn("[霖拢云]接收合同请求集合为空， param:{}", contractReceiveRequestList);
            return Result.success();
        }
        ucUserContractFacadePlus.contractReceive(convertToContractReceiveRequestList(contractReceiveRequestList));
        return Result.success();
    }

    private List<ContractReceiveRequest> convertToContractReceiveRequestList(List<LinLongContractReceiveRequest> contractReceiveRequestList) {
        List<ContractReceiveRequest> contractStatusRequestList = Lists.newArrayList();

        contractReceiveRequestList.forEach(x -> {
            ContractReceiveRequest contractReceiveRequest = new ContractReceiveRequest();
            contractReceiveRequest.setTemplateCode(linLongRequestUtils.convertTemplateCodeByContractType(x.getContractType()));
            // contractType 为委托注册1的时候为0
            contractReceiveRequest.setAgencyId(linLongRequestUtils.convertAgencyIdByContractType(x.getContractType(), x.getCompanyId()));

            contractReceiveRequest.setContractNo(x.getContractNo());
            contractReceiveRequest.setContractUrl(x.getContractUrl());
            contractReceiveRequest.setPlatformType(1);
            contractReceiveRequest.setIdCard(x.getIdCard());
            contractReceiveRequest.setContractStatus(x.getContractStatus());
            if (null != x.getSignTime()) {
                contractReceiveRequest.setSignedTime(LocalDateUtil.dateToLocalDateTime(new Date(x.getSignTime())));
            }
            if (null != x.getContractFrom() &&  0 != x.getContractFrom()) {
                contractReceiveRequest.setContractEffectTime(new Date(x.getContractFrom()));
            }

            if (null != x.getContractTo() && 0 != x.getContractTo()) {
                contractReceiveRequest.setContractLoseEffectTime(new Date(x.getContractTo()));
            }
            contractStatusRequestList.add(contractReceiveRequest);
        });
        return contractStatusRequestList;
    }

    @Override
    public LinLongResult<UserStatusResponse> queryUserStatus(QueryUserStatusRequest queryUserStatusRequest) {
        Ensure.that(queryUserStatusRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        LinLongRequest linLongRequest = new LinLongRequest();
        linLongRequest.setUrl(linLongProperties.getUserStatusQueryUrl());
        queryUserStatusRequest.setTenantId(linLongRequestUtils.convertTenantId(queryUserStatusRequest.getTenantId()));
        linLongRequest.setParams(BeanUtil.beanToMap(queryUserStatusRequest));
        LinLongResult<UserStatusResponse> result = linLongRequestUtils.execute(linLongRequest, UserStatusResponse.class);


        if (null != result && null != result.getData()) {
            UserStatusResponse userStatusResponse = result.getData();
            if (CharSequenceUtil.isEmpty(userStatusResponse.getIdNo())) {
                userStatusResponse.setIdNo(queryUserStatusRequest.getIdNo());
            }
            userStatusResponse.setTenantId(linLongRequestUtils.convertAgencyId(userStatusResponse.getTenantId()));
            result.setData(userStatusResponse);
        }
        return result;
    }

    @Override
    public LinLongResult<Void> contractUpload(ContractUploadRequest contractUploadRequest) {
        Ensure.that(contractUploadRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        LinLongRequest linLongRequest = new LinLongRequest();
        linLongRequest.setUrl(linLongProperties.getContractUploadUrl());
        contractUploadRequest.setContractTemplateId(linLongRequestUtils.convertContractIdByTemplateCode(contractUploadRequest.getContractTemplateCode(), contractUploadRequest.getTenantId()));
        contractUploadRequest.setTenantId(linLongRequestUtils.convertTenantId(contractUploadRequest.getTenantId()));
        linLongRequest.setParams(BeanUtil.beanToMap(contractUploadRequest));
        return linLongRequestUtils.execute(linLongRequest);
    }
}
