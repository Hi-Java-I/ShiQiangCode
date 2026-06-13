package com.drstrong.health.user.api;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.contract.ContractListRequest;
import com.drstrong.health.user.dto.request.contract.ContractReceiveRequest;
import com.drstrong.health.user.vo.contract.ContractTemplateInfoVO;
import com.drstrong.health.user.vo.contract.FirstPartyInfoVO;
import com.drstrong.health.user.vo.contract.PageContractListVO;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 合同管理远程接口
 *
 * @author liuqiuyi
 * @date 2022/9/16 16:58
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/inner/contract/manage")
public interface ContractManageFacade {

	/**
	 * 获取所有的甲方信息
	 *
	 * @return 甲方信息集合
	 * @author liuqiuyi
	 * @date 2022/9/16 17:08
	 */
	@GetMapping("/first/party/all")
	Result<List<FirstPartyInfoVO>> queryAllFirstPartyInfo();

	/**
	 * 获取所有的合同模板基础信息
	 *
	 * @return 模板基础信息
	 * @author liuqiuyi
	 * @date 2022/9/16 17:12
	 */
	@GetMapping("/template/all")
	Result<List<ContractTemplateInfoVO>> queryAllContractTemplateInfo();

	/**
	 * 根据条件分页查询合同信息
	 *
	 * @param contractListRequest 合同列表查询条件
	 * @return 合同列表返回值
	 * @author liuqiuyi
	 * @date 2022/9/16 17:52
	 */
	@PostMapping("/page/query")
	Result<PageResult<PageContractListVO>> pageContractList(@RequestBody ContractListRequest contractListRequest);

	/**
	 * 根据 id 获取合同详情
	 *
	 * @param contractId 合同 id
	 * @return 合同详情
	 * @author liuqiuyi
	 * @date 2022/9/17 22:18
	 */
	@GetMapping("/detail/id")
	Result<UcContractDetailVO> getContractDetailById(@RequestParam("contractId") @NotNull(message = "合同 id 不能为空") Long contractId);

	@PostMapping("/doctor/filterNeedSignDoctor")
	Result<List<Long>> filterNeedSignDoctor(@RequestParam("ucDoctorIds") List<Long> ucDoctorIds, @RequestParam("sceneCode") Integer sceneCode);

	@PostMapping("/queryLastTemplateCodeBySceneType")
	Result<String> queryLastTemplateCodeBySceneType(@RequestParam("sceneType") Integer sceneType);
}
