package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.user.dto.request.contract.ContractListRequest;
import com.drstrong.health.user.entity.QueryUserContractResultEntity;
import com.drstrong.health.user.entity.UcUserContractEntity;
import com.drstrong.health.user.entity.criteria.UcUserContractCriteria;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户合同信息表 Mapper 接口
 * </p>
 *
 * @author liuqiuyi
 * @since 2022-09-16
 */
public interface UcUserContractMapper extends BaseMapper<UcUserContractEntity> {

	/**
	 * 分页查询合同列表
	 *
	 * @author liuqiuyi
	 * @date 2022/9/17 11:45
	 */
	Page<QueryUserContractResultEntity> pageContractList(Page<UcUserContractEntity> entityPage, @Param("queryParam") ContractListRequest contractListRequest);


	List<UcUserContractEntity> selectByCriteria(@Param("ucUserContractCriteria") UcUserContractCriteria ucUserContractCriteria);

	QueryUserContractResultEntity getContractDetailById(@Param("contractId") Long contractId);

	void deleteByCreatedAt(@Param("createdAt") String createdAt);

	Integer cancelContract(@Param("ucUserId") Long ucUserId, @Param("templateCodes") List<String> templateCodes);
}
