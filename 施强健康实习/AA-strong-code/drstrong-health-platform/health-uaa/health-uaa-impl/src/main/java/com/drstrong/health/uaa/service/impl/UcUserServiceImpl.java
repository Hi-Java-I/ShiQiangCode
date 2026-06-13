package com.drstrong.health.uaa.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffVo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.uaa.domain.UcRole;
import com.drstrong.health.uaa.domain.UcUser;
import com.drstrong.health.uaa.feign.IStaffFeignClient;
import com.drstrong.health.uaa.mapper.*;
import com.drstrong.health.uaa.service.IUcUserService;
import com.drstrong.health.user.api.ErpFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.StaffInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户信息表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-27
 */
@Service
@Slf4j
public class UcUserServiceImpl extends ServiceImpl<UcUserMapper, UcUser> implements IUcUserService {
    @Autowired
    UcUserFacade ucUserFacade;

    @Autowired
    private IStaffFeignClient staffFeignClient;

    @Autowired
    private UcRolePermissionMapper ucRolePermissionMapper;

    @Autowired
    private BsUserInfoMapper bsUserInfoMapper;

    @Autowired
    private UcPostInfoMapper ucPostInfoMapper;

    @Autowired
    private ErpFacade erpFacade;

    @Override
    public UcUser selectByMobile(String mobile) {
        if (CharSequenceUtil.isEmpty(mobile)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR.getMessage());
        }
        return getBaseMapper().selectByMobile(mobile);
    }

    @Override
    public UcUser selectByMobileAndUnion(String mobile, String unionId) {
        if (CharSequenceUtil.isEmpty(mobile) || CharSequenceUtil.isEmpty(unionId)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR.getMessage());
        }
        return getBaseMapper().selectByMobileAndUnionId(mobile, unionId);
    }

    @Override
    public UcUser selectByUnionId(String unionId) {
        if (CharSequenceUtil.isEmpty(unionId)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR.getMessage());
        }
        return getBaseMapper().selectByUnionId(unionId);
    }

    @Override
    public UcUser selectById(Long id) {
        Ensure.that(id).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectById(id);
    }

    @Override
    public List<String> selectPermsById(Long id) {
        Ensure.that(id).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
       /* UcUser ucUser = getBaseMapper().selectById(id);
        HashSet<String> result = new HashSet<>();
        if (null != ucUser) {
            List<UcRole> ucRoleList = ucUser.getUcRoleList();
            if (CollUtil.isNotEmpty(ucRoleList)) {
                ucRoleList.forEach(ucRole -> result.addAll(ucRole.getPermissionList()));
            }
        }*/
        List<String> list = new ArrayList<>();
        String erpId = bsUserInfoMapper.selectErpIdByUcUserId(id);
        //获取主岗 职位
        Map<String, StaffInfoDTO> stringStaffInfoDTOMap = erpFacade.baseInfoList(Arrays.asList(erpId));
        log.info("erp身份获取 :{}", stringStaffInfoDTOMap);
        StaffInfoDTO staffInfoDTO = stringStaffInfoDTOMap.get(erpId);
        if (staffInfoDTO != null) {
            if (staffInfoDTO.getCompanyId() != null && staffInfoDTO.getJobId() != null) {
                Long roleId = ucPostInfoMapper.selectRoleId(staffInfoDTO);
                if (roleId != null) {
                    list = ucRolePermissionMapper.selectPermsByRoleId(roleId);
                    log.info("用户数据权限:{}", list);
                }
            }
        }
        return new ArrayList<>(list);
    }

    @Override
    public List<String> selectRoleById(Long id) {
        Ensure.that(id).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        UcUser ucUser = getBaseMapper().selectById(id);
        Set<String> result = new HashSet<>();
        if (null != ucUser) {
            // 以ID作为标记是否会有问题
            result = ucUser.getUcRoleList().stream().map(UcRole::getId).map(String::valueOf).collect(Collectors.toSet());
        }
        return new ArrayList<>(result);
    }

    @Override
    @Async("asyncServiceExecutor")
    public Boolean asyncSaveUserAgreementResult(Long userId, Integer userType) {
        ucUserFacade.saveUserAgreementResult(userId, userType);
        return true;
    }
}
