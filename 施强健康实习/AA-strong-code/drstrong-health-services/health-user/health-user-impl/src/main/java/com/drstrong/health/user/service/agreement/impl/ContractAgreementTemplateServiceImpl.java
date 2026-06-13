package com.drstrong.health.user.service.agreement.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.user.dao.ContractAgreementTemplateDao;
import com.drstrong.health.user.dto.TemplateVersionDTO;
import com.drstrong.health.user.dto.request.ContractAgreementTemplateRequest;
import com.drstrong.health.user.entity.ContractAgreementTemplateEntity;
import com.drstrong.health.user.service.agreement.IContractAgreementTemplateService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/15
 */
@Slf4j
@Service
public class ContractAgreementTemplateServiceImpl extends ServiceImpl<ContractAgreementTemplateDao, ContractAgreementTemplateEntity> implements IContractAgreementTemplateService {

    @Override
    public List<TemplateVersionDTO> getAllTemplateVersionByType(Integer type) {
        List<TemplateVersionDTO> templateVersionList = new ArrayList<>();
        List<TemplateVersionDTO> allTemplateVersionByType = baseMapper.getAllTemplateVersionByType(type);
        Map<String, List<TemplateVersionDTO>> listMap = allTemplateVersionByType.stream().collect(groupingBy(TemplateVersionDTO::getTemplateCode));
        Iterator<String> keys = listMap.keySet().iterator();
        while (keys.hasNext()) {
            List<TemplateVersionDTO> list = listMap.get(keys.next());
            TemplateVersionDTO templateVersionDTO = list.stream().max(Comparator.comparing(TemplateVersionDTO::getTemplateVersion)).get();
            templateVersionList.add(templateVersionDTO);
        }
        return templateVersionList;
    }

    @Override
    public void insertTemplate(ContractAgreementTemplateRequest contractAgreementTemplateRequest) {
        ContractAgreementTemplateEntity contractAgreementTemplateEntity = BeanUtil.toBean(contractAgreementTemplateRequest, ContractAgreementTemplateEntity.class);
        //若没有模板编号，则自动生成编号
        String templateCode = StrUtil.isNotEmpty(contractAgreementTemplateRequest.getTemplateCode()) ? contractAgreementTemplateRequest.getTemplateCode() : newTemplateCode(contractAgreementTemplateRequest.getTemplateType(), contractAgreementTemplateRequest.getTemplateName());
        contractAgreementTemplateEntity.setTemplateCode(templateCode);
        contractAgreementTemplateEntity.setTemplateVersion(Optional.ofNullable(queryTemplateByCode(templateCode).getTemplateVersion()).orElse(0) + 1);
        baseMapper.insert(contractAgreementTemplateEntity);
    }

    /**
     * 根据模板 code 获取最新的模板信息
     *
     * @param templateCodeList 模板 code
     * @return 模板信息
     * @author liuqiuyi
     * @date 2022/9/17 17:27
     */
    @Override
    public List<ContractAgreementTemplateEntity> queryTemplateByCode(Set<String> templateCodeList) {
        if (CollectionUtils.isEmpty(templateCodeList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ContractAgreementTemplateEntity> queryWrapper = new LambdaQueryWrapper<ContractAgreementTemplateEntity>()
                .eq(ContractAgreementTemplateEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .in(ContractAgreementTemplateEntity::getTemplateCode, templateCodeList)
                .orderByDesc(ContractAgreementTemplateEntity::getTemplateVersion);
        Map<String, ContractAgreementTemplateEntity> agreementTemplateMap = list(queryWrapper).stream().collect(toMap(ContractAgreementTemplateEntity::getTemplateCode, dto -> dto, (v1, v2) -> v1));
        return Lists.newArrayList(agreementTemplateMap.values());
    }

    /**
     * 根据模板 code 获取最新的模板信息
     *
     * @param templateCode 模板 code
     * @return 模板信息
     * @author liuqiuyi
     * @date 2022/9/17 17:27
     */
    @Override
    public ContractAgreementTemplateEntity queryTemplateByCode(String templateCode) {
        if (StringUtils.isEmpty(templateCode)) {
            return null;
        }
        List<ContractAgreementTemplateEntity> templateEntityList = queryTemplateByCode(Sets.newHashSet(templateCode));
        return CollectionUtils.isEmpty(templateEntityList) ? new ContractAgreementTemplateEntity() : templateEntityList.get(0);
    }

    @Override
    public String getAddress(String templateCode) {
        Ensure.that(templateCode).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return queryTemplateByCode(templateCode).getTemplateUrl();
    }

    @Override
    public String queryLastTemplateCodeBySceneType(Integer sceneType) {
        if (sceneType == null) {
            return StrUtil.EMPTY;
        }
        ContractAgreementTemplateEntity contractAgreementTemplateEntity = this.getOne(Wrappers.<ContractAgreementTemplateEntity>lambdaQuery()
                .eq(ContractAgreementTemplateEntity::getSceneType, sceneType)
                .eq(ContractAgreementTemplateEntity::getDelFlag, YesNoEnum.NO.getValue())
                .orderByDesc(ContractAgreementTemplateEntity::getId)
                .last("limit 1"));
        return contractAgreementTemplateEntity == null ? StrUtil.EMPTY : contractAgreementTemplateEntity.getTemplateCode();
    }

    @Override
    public List<String> queryTemplateCodeListBySceneType(Integer sceneType) {
        List<ContractAgreementTemplateEntity> contractAgreementTemplateList = this.list(Wrappers.<ContractAgreementTemplateEntity>lambdaQuery()
                .eq(ContractAgreementTemplateEntity::getSceneType, sceneType)
                .eq(ContractAgreementTemplateEntity::getDelFlag, YesNoEnum.NO.getValue())
                .orderByDesc(ContractAgreementTemplateEntity::getTemplateVersion));
        return contractAgreementTemplateList.stream().map(ContractAgreementTemplateEntity::getTemplateCode).collect(Collectors.toList());
    }


    /**
     * 生成模板编号 用 - 分割
     * 协议 A+模板名称拼音首字母+4位自增，如A-YSXY(隐私协议)
     * 合同 C+模板名称拼音首字母+4位自增，如C-WTXY(委托协议)
     */
    public static String newTemplateCode(int templateType, String templateName) {
        StringBuilder templateCode = new StringBuilder();
        //预约类型 1：协议，2：合同
        switch (templateType) {
            case 1:
                templateCode.append("A-");
                break;
            case 2:
                templateCode.append("C-");
                break;
            default:
                log.error("模板类型错误：{}", templateType);
        }
        String result = PinyinUtil.getFirstLetter(templateName, "").toUpperCase();
        return templateCode.append(result).toString();
    }
}
