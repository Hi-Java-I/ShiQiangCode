package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ContractManageFacade;
import com.drstrong.health.user.dto.request.contract.ContractListRequest;
import com.drstrong.health.user.dto.request.contract.ContractReceiveRequest;
import com.drstrong.health.user.service.agreement.IContractAgreementTemplateService;
import com.drstrong.health.user.service.agreement.impl.ContractAgreementTemplateServiceImpl;
import com.drstrong.health.user.service.contract.ContractManageService;
import com.drstrong.health.user.vo.contract.ContractTemplateInfoVO;
import com.drstrong.health.user.vo.contract.FirstPartyInfoVO;
import com.drstrong.health.user.vo.contract.PageContractListVO;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 合同管理相关 controller
 *
 * @author liuqiuyi
 * @date 2022/9/16 16:55
 */
@Api(tags = "合同管理")
@Slf4j
@Validated
@RestController
@RequestMapping("/inner/contract/manage")
public class ContractManageController implements ContractManageFacade {

	@Resource
	ContractManageService contractManageService;

	@Resource
	private IContractAgreementTemplateService contractAgreementTemplateService;


	@Override
	public Result<List<FirstPartyInfoVO>> queryAllFirstPartyInfo() {
		return Result.success(contractManageService.queryAllFirstPartyInfo());
	}

	@Override
	public Result<List<ContractTemplateInfoVO>> queryAllContractTemplateInfo() {
		return Result.success(contractManageService.queryAllContractTemplateInfo());
	}

	@Override
	public Result<PageResult<PageContractListVO>> pageContractList(@RequestBody ContractListRequest contractListRequest) {
		return Result.success(contractManageService.pageContractList(contractListRequest));
	}

	@Override
	public Result<UcContractDetailVO> getContractDetailById(@RequestParam("contractId") @NotNull(message = "合同 id 不能为空") Long contractId) {
		return Result.success(contractManageService.getContractDetailById(contractId));
	}

	@Override
	public Result<List<Long>> filterNeedSignDoctor(List<Long> ucDoctorIds, Integer sceneCode) {
		return Result.success(contractManageService.filterNeedSignDoctor(ucDoctorIds, sceneCode));
	}

	@Override
	public Result<String> queryLastTemplateCodeBySceneType(Integer sceneType) {
		Result<String> result = Result.success();
		result.data(contractAgreementTemplateService.queryLastTemplateCodeBySceneType(sceneType));
		return result;
	}
}
