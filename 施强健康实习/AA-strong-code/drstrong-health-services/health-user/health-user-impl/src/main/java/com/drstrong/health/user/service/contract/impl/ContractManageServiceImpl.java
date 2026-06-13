package com.drstrong.health.user.service.contract.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.enums.AgencyIdEnum;
import com.drstrong.health.common.enums.DoctorCareerTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.dto.TemplateVersionDTO;
import com.drstrong.health.user.dto.request.contract.ContractListRequest;
import com.drstrong.health.user.entity.ContractAgreementTemplateEntity;
import com.drstrong.health.user.entity.QueryUserContractResultEntity;
import com.drstrong.health.user.enums.ContractStatusEnum;
import com.drstrong.health.user.enums.LaborRelationEnum;
import com.drstrong.health.user.enums.SceneTypeEnum;
import com.drstrong.health.user.enums.TemplateCodeEnum;
import com.drstrong.health.user.enums.TemplateTypeEnum;
import com.drstrong.health.user.mapper.DoctorMapper;
import com.drstrong.health.user.service.agreement.IContractAgreementTemplateService;
import com.drstrong.health.user.service.contract.ContractManageService;
import com.drstrong.health.user.service.contract.IUcUserContractService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.ucenter.IUcLaborRelationsService;
import com.drstrong.health.user.vo.contract.ContractTemplateInfoVO;
import com.drstrong.health.user.vo.contract.FirstPartyInfoVO;
import com.drstrong.health.user.vo.contract.PageContractListVO;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * 合同相关 service 实现类
 *
 * @author liuqiuyi
 * @date 2022/9/16 19:26
 */
@Slf4j
@Service
public class ContractManageServiceImpl implements ContractManageService {

	@Resource
	IContractAgreementTemplateService contractAgreementTemplateService;

	@Resource
	IUcUserContractService ucUserContractService;

	@Resource
	private IUcLaborRelationsService ucLaborRelationsService;

    @Autowired
    private IDoctorService doctorService;

	@Value("${contract.convert.time}")
	private String contractConvertTime;
	@Value("${contract.convert.name:合作协议}")
	private String contractConvertName;

	/**
	 * 获取所有的甲方信息
	 *
	 * @return 甲方信息
	 * @author liuqiuyi
	 * @date 2022/9/16 19:25
	 */
	@Override
	public List<FirstPartyInfoVO> queryAllFirstPartyInfo() {
		List<FirstPartyInfoVO> firstPartyInfoVOList = Lists.newArrayListWithCapacity(8);
		for (AgencyIdEnum agencyIdEnum : AgencyIdEnum.values()) {
			firstPartyInfoVOList.add(new FirstPartyInfoVO(agencyIdEnum.getCode(), agencyIdEnum.getName()));
		}
		return firstPartyInfoVOList;
	}

	/**
	 * 获取所有的合同模板名称
	 *
	 * @return 合同模板信息
	 * @author liuqiuyi
	 * @date 2022/9/16 19:26
	 */
	@Override
	public List<ContractTemplateInfoVO> queryAllContractTemplateInfo() {
		List<TemplateVersionDTO> templateVersionDTOList = contractAgreementTemplateService.getAllTemplateVersionByType(TemplateTypeEnum.CONTRACT.getCode());
		List<ContractTemplateInfoVO> resultTemplateInfoVOList = Lists.newArrayListWithCapacity(templateVersionDTOList.size());
		templateVersionDTOList.forEach(templateVersionDTO -> resultTemplateInfoVOList.add(new ContractTemplateInfoVO(templateVersionDTO.getTemplateCode(), templateVersionDTO.getTemplateName())));
		return resultTemplateInfoVOList;
	}

	/**
	 * 根据条件分页查询合同信息
	 *
	 * @param contractListRequest 查询入参
	 * @return 合同列表
	 * @author liuqiuyi
	 * @date 2022/9/17 11:19
	 */
	@Override
	public PageResult<PageContractListVO> pageContractList(ContractListRequest contractListRequest) {
		// 参数校验
		checkQueryParam(contractListRequest);
		// 1.分页查询合同列表信息
		Page<QueryUserContractResultEntity> ucUserContractEntityPage = ucUserContractService.pageContractList(contractListRequest);
		if (Objects.isNull(ucUserContractEntityPage) || CollectionUtils.isEmpty(ucUserContractEntityPage.getRecords())) {
			return new PageResult<>(new ArrayList<>(), 0, contractListRequest.getPageSize(), contractListRequest.getPageNo());
		}
		// 2.组装返回值
		Set<String> templateCodeList = Sets.newHashSetWithExpectedSize(4);
		List<QueryUserContractResultEntity> entityPageRecords = ucUserContractEntityPage.getRecords();
		List<PageContractListVO> contractListVOList = Lists.newArrayListWithCapacity(entityPageRecords.size());
		entityPageRecords.forEach(ucUserContractEntity -> {
			PageContractListVO pageContractListVO = new PageContractListVO();
			BeanUtils.copyProperties(ucUserContractEntity, pageContractListVO);
			pageContractListVO.setContractId(ucUserContractEntity.getId());
			pageContractListVO.setContractStatusStr(ContractStatusEnum.getValueByCode(pageContractListVO.getContractStatus()));
			pageContractListVO.setCreateTime(ucUserContractEntity.getCreatedAt());
			pageContractListVO.setUserId(ucUserContractEntity.getDoctorId());
			pageContractListVO.setAgencyName(AgencyIdEnum.getNameByCode(ucUserContractEntity.getAgencyId()));
            // 设置职业类型
            pageContractListVO.setCareerType(ucUserContractEntity.getCareerType());
            pageContractListVO.setCareerTypeString(DoctorCareerTypeEnum.getDescriptionByValue(pageContractListVO.getCareerType()));

			templateCodeList.add(ucUserContractEntity.getTemplateCode());
			contractListVOList.add(pageContractListVO);
		});
		// 3.设置合同名称
		List<ContractAgreementTemplateEntity> contractAgreementTemplateList = contractAgreementTemplateService.queryTemplateByCode(templateCodeList);
		Map<String, String> templateCodeNameMap = contractAgreementTemplateList.stream().collect(toMap(ContractAgreementTemplateEntity::getTemplateCode, ContractAgreementTemplateEntity::getTemplateName, (v1, v2) -> v1));
		contractListVOList.forEach(pageContractListVO -> pageContractListVO.setContractName(templateCodeNameMap.get(pageContractListVO.getTemplateCode())));
        // 4.返回
		return new PageResult<>(contractListVOList, (int) ucUserContractEntityPage.getTotal(), contractListRequest.getPageSize(), contractListRequest.getPageNo());
	}

	/**
	 * 根据 id 获取合同详情
	 *
	 * @param contractId 合同 id
	 * @return 合同详情
	 * @author liuqiuyi
	 * @date 2022/9/17 22:18
	 */
	@Override
	public UcContractDetailVO getContractDetailById(Long contractId) {
		if (Objects.isNull(contractId)) {
			return null;
		}
		// 1.先查询合同信息详情
		QueryUserContractResultEntity userContractEntity = ucUserContractService.getContractDetailById(contractId);
		if (Objects.isNull(userContractEntity)) {
			return null;
		}
		UcContractDetailVO ucContractDetailVO = new UcContractDetailVO();
		BeanUtils.copyProperties(userContractEntity, ucContractDetailVO);

        // 设置职业字符串
        ucContractDetailVO.setCareerTypeString(DoctorCareerTypeEnum.getDescriptionByValue(ucContractDetailVO.getCareerType()));

        // 未签署成功的合同,不展示签署时间(因为数据库中有默认值)
		if (CharSequenceUtil.isEmpty(userContractEntity.getContractUrl())) {
			ucContractDetailVO.setSignedTime(null);
		}
		ucContractDetailVO.setUserId(userContractEntity.getDoctorId());
		ucContractDetailVO.setAgencyName(AgencyIdEnum.getNameByCode(userContractEntity.getAgencyId()));
		ucContractDetailVO.setContractId(contractId);
		ucContractDetailVO.setContractStatusStr(ContractStatusEnum.getValueByCode(ucContractDetailVO.getContractStatus()));
		ucContractDetailVO.setCreateTime(userContractEntity.getCreatedAt());
		// 2.设置合同地址详情
		List<UcContractDetailVO.ContractUrlInfoVO> contractUrlInfoVoList = Lists.newArrayListWithCapacity(4);
		if (!StringUtils.isEmpty(userContractEntity.getContractUrl())) {
			contractUrlInfoVoList.add(new UcContractDetailVO.ContractUrlInfoVO(1, userContractEntity.getContractUrl()));
		}
		ucContractDetailVO.setContractUrlInfoVoList(contractUrlInfoVoList);
		// 3.获取合同名称
		ContractAgreementTemplateEntity agreementTemplateEntity = contractAgreementTemplateService.queryTemplateByCode(userContractEntity.getTemplateCode());
		if (Objects.nonNull(agreementTemplateEntity)) {
			if (ucContractDetailVO.getCreateTime().isAfter(DateUtil.parse(contractConvertTime).toLocalDateTime())) {
				ucContractDetailVO.setContractName(contractConvertName);
			}
//			contractUrlInfoVoList.add(new UcContractDetailVO.ContractUrlInfoVO(0, agreementTemplateEntity.getTemplateUrl()));
		}
		return ucContractDetailVO;
	}

	@Override
	public List<Long> filterNeedSignDoctor(List<Long> ucDoctorIds, Integer sceneCode) {
		String contractCode = contractAgreementTemplateService.queryLastTemplateCodeBySceneType(SceneTypeEnum.LICENSE_COOPERATION.getCode());
		List<UcContractDetailVO> oldContractList = ucUserContractService.selectByTemplateCodeAndContractStatus(ucDoctorIds, TemplateCodeEnum.LICENSE_COOPERATION_AGREEMENT.getCode(), ContractStatusEnum.SIGNATURE_SUCCESS.getCode());
		List<UcContractDetailVO> newContractList = ucUserContractService.selectByTemplateCodeAndContractStatus(ucDoctorIds, contractCode, ContractStatusEnum.SIGNATURE_SUCCESS.getCode());

		List<Long> oldDoctorIds = oldContractList.stream().map(UcContractDetailVO::getUserId).collect(Collectors.toList());
		List<Long> newDoctorIds = newContractList.stream().map(UcContractDetailVO::getUserId).collect(Collectors.toList());

		oldDoctorIds.removeAll(newDoctorIds);

		Map<Long, Integer> laborStatusByUcUserIds = ucLaborRelationsService.getLaborStatusByUcUserIds(oldDoctorIds);

		oldDoctorIds.removeIf(x -> LaborRelationEnum.isLabor(laborStatusByUcUserIds.getOrDefault(x, LaborRelationEnum.LABOR.getValue())));
		return oldDoctorIds;
	}


	private void checkQueryParam(ContractListRequest contractListRequest) {
		if (Objects.isNull(contractListRequest)) {
			throw new BusinessException(ResultStatus.PARAM_ERROR);
		}
		if (Objects.nonNull(contractListRequest.getAgencyId())) {
			List<Integer> agencyIds = queryAllFirstPartyInfo().stream().map(FirstPartyInfoVO::getAgencyId).collect(Collectors.toList());
			if (!agencyIds.contains(contractListRequest.getAgencyId())) {
				throw new BusinessException("甲方id传参不正确!");
			}
		}
		if (Objects.nonNull(contractListRequest.getContractStatus())) {
			if (!ContractStatusEnum.checkCodeIsExist(contractListRequest.getContractStatus())) {
				throw new BusinessException("合同状态不正确!");
			}
		}
	}
}
