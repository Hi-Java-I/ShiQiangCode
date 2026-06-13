package com.drstrong.health.user.service.agreement.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.dao.UcUserAgreementResultDao;
import com.drstrong.health.user.dto.TemplateVersionDTO;
import com.drstrong.health.user.dto.request.AgreementResultStatusRequest;
import com.drstrong.health.user.entity.UcUserAgreementResult;
import com.drstrong.health.user.enums.AgreementResultEnum;
import com.drstrong.health.user.enums.TemplateTypeEnum;
import com.drstrong.health.user.service.agreement.IContractAgreementTemplateService;
import com.drstrong.health.user.service.agreement.IUcUserAgreementResultService;
import com.drstrong.health.user.vo.AgreementVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户协议结果 服务实现类
 * </p>
 *
 * @author lx
 * @since 2022-08-18
 */
@Service
public class UcUserAgreementResultServiceImpl extends ServiceImpl<UcUserAgreementResultDao, UcUserAgreementResult> implements IUcUserAgreementResultService {

    // todo 从配置文件中取或从数据库中读取
    public static final Integer AGREEMENT_VERSION = 1;

    @Autowired
    IContractAgreementTemplateService contractAgreementTemplateService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> saveIfNotExist() {
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        Result<Boolean> booleanResult = saveIfNotExistWithParam(userId, role);
        Boolean flag = Optional.ofNullable(booleanResult).map(Result::getData).orElse(false);
        return flag ? Result.success(1) : Result.success(0);
    }

    @Override
    public Result<Boolean> saveIfNotExistWithParam(Long ucUserId, Integer userType) {
        LambdaQueryWrapper<UcUserAgreementResult> lambdaQueryWrapper = Wrappers.<UcUserAgreementResult>lambdaQuery()
                .eq(UcUserAgreementResult::getUcUserId, ucUserId)
                .eq(UcUserAgreementResult::getUserType, userType)
                .eq(UcUserAgreementResult::getAgreementVersion, AGREEMENT_VERSION);
        int count = this.count(lambdaQueryWrapper);
        if (count > 0) {
            // 已弹出协议
            return Result.success(Boolean.TRUE);
        }
        saveWithUserIdAndUserType(ucUserId, userType);
        return Result.success(Boolean.FALSE);
    }

    private boolean saveWithUserIdAndUserType(Long userId, Integer userType) {
        UcUserAgreementResult ucUserAgreementResult = new UcUserAgreementResult();
        ucUserAgreementResult.setUcUserId(userId);
        ucUserAgreementResult.setUserType(userType);
        ucUserAgreementResult.setAgreementVersion(AGREEMENT_VERSION);
        ucUserAgreementResult.setResult(AgreementResultEnum.DEFAULT.getValue());
        ucUserAgreementResult.setCreatedBy(userId);
        ucUserAgreementResult.setCreatedBy(userId);
        return this.save(ucUserAgreementResult);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> updateUserAgreementResult(Integer agreementResult) {
        if (!(Objects.equals(agreementResult, AgreementResultEnum.AGREED.getValue()) || Objects.equals(agreementResult, AgreementResultEnum.REFUSED.getValue()))) {
            return Result.failed("无效的参数");
        }
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        LambdaUpdateWrapper<UcUserAgreementResult> updateWrapper = Wrappers.<UcUserAgreementResult>lambdaUpdate()
                .set(UcUserAgreementResult::getResult, agreementResult)
                .set(UcUserAgreementResult::getChangedBy, userId)
                .eq(UcUserAgreementResult::getUcUserId, userId)
                .eq(UcUserAgreementResult::getUserType, role)
                .eq(UcUserAgreementResult::getAgreementVersion, AGREEMENT_VERSION)
                .eq(UcUserAgreementResult::getResult, AgreementResultEnum.DEFAULT.getValue());
        return Result.success(this.update(updateWrapper));
    }

    @Override
    public Result<Boolean> insertUserAgreementResultStatus(AgreementResultStatusRequest agreementResultStatusRequest) {
        if (!(Objects.equals(agreementResultStatusRequest.getAgreementResult(), AgreementResultEnum.AGREED.getValue()) || Objects.equals(agreementResultStatusRequest.getAgreementResult(), AgreementResultEnum.REFUSED.getValue()) ||
                CollectionUtil.isNotEmpty(agreementResultStatusRequest.getAgreementCodeList()))) {
            return Result.failed("无效的参数");
        }
        Long userId = null != agreementResultStatusRequest.getUcUserId() ? agreementResultStatusRequest.getUcUserId() : UserUtil.getUserId();
        Integer role = null != agreementResultStatusRequest.getRoleId() ? agreementResultStatusRequest.getRoleId() : UserUtil.getRole();
        List<UcUserAgreementResult> results = new ArrayList<>();
        for (String code : agreementResultStatusRequest.getAgreementCodeList()) {
            Integer templateVersion = contractAgreementTemplateService.queryTemplateByCode(code).getTemplateVersion();
            LambdaQueryWrapper<UcUserAgreementResult> lambdaQueryWrapper = Wrappers.<UcUserAgreementResult>lambdaQuery()
                    .eq(UcUserAgreementResult::getUcUserId, userId)
                    .eq(UcUserAgreementResult::getUserType, role)
                    .eq(UcUserAgreementResult::getTemplateCode, code)
                    .eq(UcUserAgreementResult::getAgreementVersion, templateVersion)
                    .eq(UcUserAgreementResult::getResult, agreementResultStatusRequest.getAgreementResult())
                    .last("limit 1");
            UcUserAgreementResult dbResult = baseMapper.selectOne(lambdaQueryWrapper);
            if (dbResult == null){
                UcUserAgreementResult ucUserAgreementResult = new UcUserAgreementResult();
                ucUserAgreementResult.setUserType(role);
                ucUserAgreementResult.setUcUserId(userId);
                ucUserAgreementResult.setResult(agreementResultStatusRequest.getAgreementResult());
                ucUserAgreementResult.setTemplateCode(code);
                ucUserAgreementResult.setAgreementVersion(templateVersion);
                ucUserAgreementResult.setCreatedBy(userId);
                ucUserAgreementResult.setChangedBy(userId);
                results.add(ucUserAgreementResult);
            }
        }
        //批量存
        if (CollectionUtil.isNotEmpty(results)){
            this.saveBatch(results);
        }
        return Result.success();
    }

    @Override
    public Result<List<AgreementVO>> getUserUnread(Long ucUserId, Integer userType) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        //获取当前所有协议
        List<TemplateVersionDTO> templateList = contractAgreementTemplateService.getAllTemplateVersionByType(TemplateTypeEnum.AGREEMENT.getCode());
        //获取用户已读协议列表
        LambdaQueryWrapper<UcUserAgreementResult> lambdaQueryWrapper = Wrappers.<UcUserAgreementResult>lambdaQuery()
                .eq(UcUserAgreementResult::getUcUserId, ucUserId)
                .eq(UcUserAgreementResult::getUserType, userType)
                .eq(UcUserAgreementResult::getResult, AgreementResultEnum.AGREED.getValue());
        List<UcUserAgreementResult> agreementResults = this.list(lambdaQueryWrapper);
        //筛选用户未读模板
        return Result.success(filterUserUnreadTemplates(agreementResults,templateList));
    }

    private List<AgreementVO> filterUserUnreadTemplates(List<UcUserAgreementResult> agreementResults, List<TemplateVersionDTO> templateList) {
        List<AgreementVO> agreementVOs = new ArrayList<>();
        Map<String, List<UcUserAgreementResult>> listMap = agreementResults.stream().sorted(Comparator.comparing(UcUserAgreementResult::getAgreementVersion).reversed())
                .collect(Collectors.groupingBy(UcUserAgreementResult::getTemplateCode));
        for (TemplateVersionDTO templateVersionDTO : templateList) {
            //判断用户是否已读
            List<UcUserAgreementResult> results = listMap.get(templateVersionDTO.getTemplateCode());
            if (CollectionUtil.isNotEmpty(results)) {
                //判断是否最新版本号
                if (results.get(0).getAgreementVersion() < templateVersionDTO.getTemplateVersion()) {
                    AgreementVO agreementVO = BeanUtil.toBean(templateVersionDTO, AgreementVO.class);
                    agreementVOs.add(agreementVO);
                }
            }
        }
        return agreementVOs;
    }
}
