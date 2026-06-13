package com.naiterui.ehp.bs.cms.modules.taxation.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ContractManageFacade;
import com.drstrong.health.user.dto.request.contract.ContractListRequest;
import com.drstrong.health.user.enums.ContractStatusEnum;
import com.drstrong.health.user.vo.contract.ContractTemplateInfoVO;
import com.drstrong.health.user.vo.contract.FirstPartyInfoVO;
import com.drstrong.health.user.vo.contract.PageContractListVO;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.taxation.vo.StatusVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/7
 */
@Slf4j
@Validated
@Api(tags = "用户合同相关")
@RestController
@RequestMapping(value = "/finance/contract/manage/")
public class ContractManageController {

	@Resource
	ContractManageFacade contractManageFacade;

	@ApiOperation("获取所有的甲方信息")
	@GetMapping({"/first/party/all"})
	public Result<List<FirstPartyInfoVO>> queryAllFirstPartyInfo() {
		return contractManageFacade.queryAllFirstPartyInfo();
	}

	@ApiOperation("获取所有的合同模板信息")
	@GetMapping({"/template/all"})
	public Result<List<ContractTemplateInfoVO>> queryAllContractTemplateInfo() {
		return contractManageFacade.queryAllContractTemplateInfo();
	}

	@ApiOperation("获取合同状态")
	@GetMapping({"/status/all"})
	public Result<List<StatusVO>> queryAllContractStatus() {
		List<StatusVO> statusVOList = Lists.newArrayListWithCapacity(ContractStatusEnum.values().length);
		for (ContractStatusEnum contractStatusEnum : ContractStatusEnum.values()) {
			statusVOList.add(new StatusVO(contractStatusEnum.getCode(), contractStatusEnum.getValue()));
		}
		return Result.success(statusVOList);
	}

	@ApiOperation("获取合同管理列表")
	@PostMapping({"/page/query"})
	@PreAuthorize("hasPermission(authenticated,'cms:contract:list')")
	public Result<PageResult<PageContractListVO>> pageContractList(@RequestBody ContractListRequest contractListRequest) {
		return contractManageFacade.pageContractList(contractListRequest);
	}

	@ApiOperation("获取合同详情")
	@GetMapping({"/detail/id"})
	@PreAuthorize("hasPermission(authenticated,'cms:contract:detail')")
	public Result<UcContractDetailVO> getContractDetailById(@RequestParam("contractId") @NotNull(message = "合同 id 不能为空") Long contractId) {
		return contractManageFacade.getContractDetailById(contractId);
	}
}
