package com.drstrong.health.uaa.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.uaa.domain.UcPostInfo;
import com.drstrong.health.uaa.domain.UcRole;
import com.drstrong.health.uaa.domain.UcRolePost;
import com.drstrong.health.uaa.mapper.UcPostInfoMapper;
import com.drstrong.health.uaa.service.*;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 岗位表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
@Service
@Slf4j
public class UcPostInfoServiceImpl extends ServiceImpl<UcPostInfoMapper, UcPostInfo> implements IUcPostInfoService {

    @Resource
    private IUcRoleService ucRoleService;

    @Resource
    private IUcRolePostService ucRolePostService;

    @Resource
    private IUcUserRoleService ucUserRoleService;

    @Autowired
    private IUcUserService ucUserService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generatePostInfoAndBindRole(Long ucUserId, UcPostInfo ucPostInfo) {
        // erp用户登录时,根据岗位生成对应角色,首先查询该岗位
        Ensure.that(ucPostInfo).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        if (null == ucPostInfo.getPostId() || null == ucPostInfo.getCompanyId()) {
            return;
        }

        UcPostInfo ucPostInfoInDb = getBaseMapper().selectByCompanyIdAndPostId(ucPostInfo.getCompanyId(), ucPostInfo.getPostId());
        // 如果岗位不存在
        if (null == ucPostInfoInDb) {
            // 保存岗位信息
            save(ucPostInfo);
            ucPostInfoInDb = ucPostInfo;

            // 生成岗位角色并保存
            UcRole ucRole = buildRoleByUcPostInfo(ucPostInfo);
            ucRoleService.save(ucRole);

            // 保存角色和岗位的关系
            UcRolePost ucRolePost = buildUcRolePost(ucRole.getId(), ucPostInfo.getId());
            ucRolePostService.save(ucRolePost);
        }

        // 绑定角色
        Long roleId = ucRolePostService.selectRoleIdByPostId(ucPostInfoInDb.getId());
        ucUserRoleService.bindRole(ucUserId, roleId);
    }

    @Override
    public List<String> initAssistantPermission() {
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        if (AccountTypeEnum.DOCTOR_HELPER.getValue().equals(role)) {
            //辅助账号权限 TODO
            return Lists.newArrayList(
                    "doctorHelper:news",
                    "doctorHelper:communication",
                    "doctorHelper:index"
            );
        } else if (AccountTypeEnum.ASSISTANT.getValue().equals(role)) {
            //BD权限
            return ucUserService.selectPermsById(userId);
        }
        return Lists.newArrayList();
    }

    /**
     * 目前只有销售端才有岗位
     * @param ucPostInfo
     * @return
     */
    private UcRole buildRoleByUcPostInfo(UcPostInfo ucPostInfo) {
        UcRole ucRole = new UcRole();
        ucRole.setRoleName(ucPostInfo.getPostName());
        ucRole.setParentId(AccountTypeEnum.ASSISTANT.getLongValue());
        ucRole.init();
        return ucRole;
    }

    private UcRolePost buildUcRolePost(Long roleId, Long postId) {
        UcRolePost ucRolePost = new UcRolePost();
        ucRolePost.setRoleId(roleId);
        ucRolePost.setPostId(postId);
        ucRolePost.init();
        return ucRolePost;
    }
}
