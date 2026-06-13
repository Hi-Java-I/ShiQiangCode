package com.drstrong.health.user.service.contract;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.dto.request.contract.ContractListRequest;
import com.drstrong.health.user.dto.request.contract.ContractReceiveRequest;
import com.drstrong.health.user.vo.contract.ContractTemplateInfoVO;
import com.drstrong.health.user.vo.contract.FirstPartyInfoVO;
import com.drstrong.health.user.vo.contract.PageContractListVO;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;

import java.util.List;

/**
 * 合同相关 service
 *
 * @author liuqiuyi
 * @date 2022/9/16 19:24
 */
public interface ContractManageService {

	/**
	 * 获取所有的甲方信息
	 *
	 * @return 甲方信息
	 * @author liuqiuyi
	 * @date 2022/9/16 19:25
	 */
	List<FirstPartyInfoVO> queryAllFirstPartyInfo();

	/**
	 * 获取所有的合同模板名称
	 *
	 * @return 合同模板信息
	 * @author liuqiuyi
	 * @date 2022/9/16 19:26
	 */
	List<ContractTemplateInfoVO> queryAllContractTemplateInfo();

	/**
	 * 根据条件分页查询合同信息
	 *
	 * @param contractListRequest 查询入参
	 * @return 合同列表
	 * @author liuqiuyi
	 * @date 2022/9/17 11:19
	 */
	PageResult<PageContractListVO> pageContractList(ContractListRequest contractListRequest);

	/**
	 * 根据 id 获取合同详情
	 *
	 * @param contractId 合同 id
	 * @return 合同详情
	 * @author liuqiuyi
	 * @date 2022/9/17 22:18
	 */
	UcContractDetailVO getContractDetailById(Long contractId);

	List<Long> filterNeedSignDoctor(List<Long> ucDoctorIds, Integer sceneCode);
}
