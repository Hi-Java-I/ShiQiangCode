package com.drstrong.health.user.service.erp.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.HttpUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.erp.query.model.DepartmentVo;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.user.dao.ErpDao;
import com.drstrong.health.user.domain.erp.ErpStaff;
import com.drstrong.health.user.dto.StaffInfoDTO;
import com.drstrong.health.user.feign.IErpInfoRemoteFeignClient;
import com.drstrong.health.user.properties.strong.StrongCrmProperties;
import com.drstrong.health.user.service.erp.IErpService;
import com.drstrong.health.user.vo.erp.BsUserManageDeptVO;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ErpServiceImpl implements IErpService {
    @Resource
    private StrongCrmProperties strongCrmProperties;
    @Resource
    private IErpInfoRemoteFeignClient erpInfoRemoteFeignClient;
    @Resource
    private ErpDao erpMapper;

    @Override
    public List<ErpDepartmentVO> getWholeDepartmentTree() {
        List<Long> treeIds = strongCrmProperties.getErpDeptTreeIds();
        List<ErpDepartmentVO> result = CollUtil.newLinkedList();

        if (CollUtil.isNotEmpty(treeIds)) {
            treeIds.forEach(treeId -> {
                DepartmentVo departmentVo;
                if (Boolean.TRUE.equals(strongCrmProperties.getUseFeign())) {
                    departmentVo = erpInfoRemoteFeignClient.getWholeDepartmentTree(treeId).getData();
                } else {
                    departmentVo = getDepartmentVoByHttpClient(treeId);
                }
                if (null != departmentVo) {
                    result.add(BeanUtil.toBean(departmentVo, ErpDepartmentVO.class));
                }
            });
        }

        return result;
    }

    @Override
    public ErpStaff getStaffBaseInfo(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowBusinessException("erpId不能为空");
        Result<ErpStaff> staffBaseInfo;
        if (Boolean.TRUE.equals(strongCrmProperties.getUseFeign())) {
            staffBaseInfo = erpInfoRemoteFeignClient.getStaffBaseInfo(erpId);
        } else {
            staffBaseInfo = Result.ok(getStaffBaseInfoByHttpClient(erpId));
        }

        if (null != staffBaseInfo && staffBaseInfo.getSuccess() && null != staffBaseInfo.getData()) {
            log.info("[调用远程erp接口success]，erpId:{}, 结果：{}", erpId, JSON.toJSONString(staffBaseInfo));
            return staffBaseInfo.getData();
        } else {
            log.info("[调用远程erp接口failed]，erpId:{}, 结果：{}", erpId, JSON.toJSONString(staffBaseInfo));
            return null;
        }

    }

    @Override
    public Boolean getIsGrassrootsEmployee(String erpId) {
        BsUserManageDeptVO bsUserManageDept = new BsUserManageDeptVO();
        bsUserManageDept.setErpId(erpId);
        Set<Long> managementDeptSet = erpMapper.selectManagementDeptIdSet(bsUserManageDept);
        return CollectionUtils.isEmpty(managementDeptSet);
    }

    @Override
    public Map<String, StaffInfoDTO> baseInfoList(List<String> staffSnList) {
        if (org.springframework.util.CollectionUtils.isEmpty(staffSnList)) {
            return Maps.newHashMap();
        }
        Map<String, StaffInfoDTO> result = Maps.newHashMap();
        List<StaffInfoDTO> staffInfo;
        try {
            cn.strong.common.base.Result<List<StaffInfoDTO>> staffInfoDTOResult = null;
            if (Boolean.TRUE.equals(strongCrmProperties.getUseFeign())) {
                staffInfoDTOResult = erpInfoRemoteFeignClient.baseInfoList(staffSnList);
            } else {
                staffInfoDTOResult = Result.ok(baseInfoListByHttpClient(staffSnList));
            }
            if (200 == staffInfoDTOResult.getCode()) {
                staffInfo = null != staffInfoDTOResult.getData() ? staffInfoDTOResult.getData() : Lists.newArrayList();
                result = staffInfo.stream().collect(Collectors.toMap(StaffInfoDTO::getStaffSn, s -> s, (k1, k2) -> k1));
            } else {
                log.error("[erp服务baseInfoList调用异常] params:{}, result:{}", staffSnList, staffInfoDTOResult);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[erp服务baseInfoList调用异常]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return result;
    }

    private List<StaffInfoDTO> baseInfoListByHttpClient(List<String> staffSnList) {
        try {
            if(CollectionUtils.isEmpty(staffSnList)){
                return Lists.newArrayList();
            }
            String staffSnListStr = StringUtils.join(staffSnList, ",");
            String s = HttpUtil.get(strongCrmProperties.getCrmUrl() + "/strong-crm/erp/info/baseInfoList?staffSnList=" + staffSnListStr);
            return JSON.parseArray(String.valueOf(JSON.parseObject(s).getJSONArray("data")), StaffInfoDTO.class);
        } catch (Exception e) {
            log.error("调用ERP失败", e);
            return null;
        }
    }

    public DepartmentVo getDepartmentVoByHttpClient(Long deptId) {
        try {
            String s = HttpUtil.get(strongCrmProperties.getCrmUrl() + "/strong-crm/erp/info/wholeDepartmentTree?dptId=" + deptId);
            return JSON.parseObject(String.valueOf(JSON.parseObject(s).getJSONObject("data")), DepartmentVo.class);
        } catch (Exception e) {
            log.error("调用ERP失败", e);
            return null;
        }
    }

    public ErpStaff getStaffBaseInfoByHttpClient(String erpId) {
        try {
            String s = HttpUtil.get(strongCrmProperties.getCrmUrl() + "/strong-crm/erp/info/staffBaseInfo?staffSn=" + erpId);
            return JSON.parseObject(String.valueOf(JSON.parseObject(s).getJSONObject("data")), ErpStaff.class);
        } catch (Exception e) {
            log.error("调用ERP失败", e);
            return null;
        }
    }
}
