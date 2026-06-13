package com.drstrong.health.user.service.contract;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.third.party.model.tax.linlong.request.UserContractListQueryRequest;
import com.drstrong.health.user.dto.request.ContractSyncJobRequest;
import com.drstrong.health.user.dto.request.contract.AsignContractReceiveRequest;
import com.drstrong.health.user.dto.request.contract.ContractListRequest;
import com.drstrong.health.user.dto.request.contract.ContractReceiveRequest;
import com.drstrong.health.user.dto.request.contract.PushFaceBacklogRequest;
import com.drstrong.health.user.entity.QueryUserContractResultEntity;
import com.drstrong.health.user.entity.UcUserContractEntity;
import com.drstrong.health.user.entity.criteria.UcUserContractCriteria;
import com.drstrong.health.user.vo.ContractAgreeVO;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 用户合同信息表 服务类
 * </p>
 *
 * @author liuqiuyi
 * @since 2022-09-16
 */
public interface IUcUserContractService extends IService<UcUserContractEntity> {
    /**
     * 根据条件分页查询合同信息
     *
     * @param contractListRequest 查询入参
     * @return 合同列表
     * @author liuqiuyi
     * @date 2022/9/17 11:19
     */
    Page<QueryUserContractResultEntity> pageContractList(ContractListRequest contractListRequest);

    ContractAgreeVO agree(String templateCode, Integer sceneType);

    boolean getContractExist(Long ucUserId, String templateCode);

    boolean getContractExist(Long ucUserId, Integer sceneType);

	UcUserContractEntity selectByUcUserIdAndTemplateCode(Long ucUserId, String templateCode);

    String asignContractReceive(AsignContractReceiveRequest asignContractReceiveRequest);

    List<UcUserContractEntity> selectByCriteria(UcUserContractCriteria ucUserContractCriteria);

	/**
	 * 接收霖珑合同
	 * @param contractReceiveRequestList
	 */
	void contractReceive(List<ContractReceiveRequest> contractReceiveRequestList);

//	void initContractReceive(List<ContractReceiveRequest> contractReceiveRequestList);

	List<UcContractDetailVO> selectByUserIdAndAgencyId(Long ucUserId, Set<Integer> agencyIds);

	void contractSyncJob(ContractSyncJobRequest contractSyncJobRequest);

	void contractSyncSingle(UserContractListQueryRequest contractSyncJobRequest);

//	void contractSyncInit(UserContractListQueryRequest contractSyncJobRequest);
//
//	void delete(String createdAt);

    UcUserContractEntity getContract(Long ucUserId, String templateCode, Integer contractStatus, Integer agencyId);

    List<UcUserContractEntity> getContractList(Long ucUserId, List<String> templateCode, List<Integer> contractStatus, Integer agencyId);

    /**
     * 根据 id 获取合同详情
	 *
	 * @param contractId 主键 id
	 * @return 合同详情
     * @author liuqiuyi
     * @date 2022/9/26 14:53
     */
	QueryUserContractResultEntity getContractDetailById(Long contractId);

	List<UcContractDetailVO> selectByTemplateCode(String templateCode);

	List<UcContractDetailVO> selectByTemplateCodeAndContractStatus(String templateCode, Integer contractStatus);

	List<UcContractDetailVO> selectByTemplateCodeAndContractStatus(List<Long> ucDoctorIds, String templateCode, Integer contractStatus);

	void repealContract(Long ucUserId, String templateCode);

	void repealContract(List<Long> ucUserId, String templateCode);

	List<UcContractDetailVO> selectByTemplateCodeAndUserId(String templateCode, Long ucUserId);

	Integer contractPreCheck(Integer businessType);

	boolean getContractExistByStatus(Long ucUserId, String templateCode, List<Integer> contractStatus);

	Integer cancelContract(Long ucUserId, List<String> templateCodes);

	UcContractDetailVO selectLastContractBySceneCodeAndUserId(Integer sceneCode, Long ucUserId);

	List<UcContractDetailVO> selectContractBySceneCodeAndUserId(Integer sceneCode, List<Long> ucUserIds);

	String queryUserThirdAuthUrl();

	void completeFacialRecognition(Long ucUserId, Integer agencyId);

	void pushFaceBacklog(PushFaceBacklogRequest pushFaceBacklogRequest);

	void facialRecognitionSyncJob();
}
