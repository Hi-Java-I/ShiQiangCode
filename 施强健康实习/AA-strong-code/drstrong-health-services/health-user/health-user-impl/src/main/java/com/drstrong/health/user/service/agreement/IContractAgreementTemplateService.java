package com.drstrong.health.user.service.agreement;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.dto.TemplateVersionDTO;
import com.drstrong.health.user.dto.request.ContractAgreementTemplateRequest;
import com.drstrong.health.user.entity.ContractAgreementTemplateEntity;

import java.util.List;
import java.util.Set;

/**
 * 协议合同模板service
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/15
 */
public interface IContractAgreementTemplateService extends IService<ContractAgreementTemplateEntity> {

    /**
     * 根据类型，获取所有模板最新版本
     */
    List<TemplateVersionDTO> getAllTemplateVersionByType(Integer type);

    /**
     * 新增模板
     */
    void insertTemplate(ContractAgreementTemplateRequest contractAgreementTemplateRequest);

    /**
     * 根据模板 code 获取最新的模板信息
     *
     * @param templateCodeList 模板 code
     * @return 模板信息
     * @author liuqiuyi
     * @date 2022/9/17 17:27
     */
    List<ContractAgreementTemplateEntity> queryTemplateByCode(Set<String> templateCodeList);

    /**
     * 根据模板 code 获取最新的模板信息
     *
     * @param templateCode 模板 code
     * @return 模板信息
     * @author liuqiuyi
     * @date 2022/9/17 17:27
     */
    ContractAgreementTemplateEntity queryTemplateByCode(String templateCode);

    String getAddress(String templateCode);

    String queryLastTemplateCodeBySceneType(Integer sceneType);

    List<String> queryTemplateCodeListBySceneType(Integer sceneType);

}
