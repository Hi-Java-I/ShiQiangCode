package com.drstrong.health.third.party.push.getui.service.impl;

import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.third.party.push.getui.entity.UserCidRelationEntity;
import com.drstrong.health.third.party.push.getui.mapper.UserCidRelationMapper;
import com.drstrong.health.third.party.push.getui.service.IGeTuiUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/14 20:52
 */
@Service
@Slf4j
public class GeTuiGeTuiUserServiceImpl implements IGeTuiUserService {

    @Resource
    private UserCidRelationMapper userCidRelationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateCid(String appTerminalCode, String cid) {
        log.info("记录用户CID, appTerminalCode:{}, role:{}, ucUserId:{}, cid:{}", appTerminalCode, UserUtil.getRole(), UserUtil.getUserId(), cid);
        userCidRelationMapper.cleanCid(appTerminalCode, cid);

        UserCidRelationEntity userCidRelationEntity = userCidRelationMapper.selectUserCid(appTerminalCode, UserUtil.getRole(), UserUtil.getUserId());
        if (userCidRelationEntity != null && !userCidRelationEntity.getUserCid().equals(cid)) {
            log.info("用户CID替换, role:{}, ucUserId:{}, oldCid:{}, newCid:{}", UserUtil.getRole(), UserUtil.getUserId(), userCidRelationEntity.getUserCid(), cid);
            userCidRelationEntity.setUserCid(cid);
            userCidRelationEntity.setChangedAt(new Date());
            userCidRelationMapper.updateById(userCidRelationEntity);
        } else {
            UserCidRelationEntity saveUserCidRelationEntity = new UserCidRelationEntity();
            saveUserCidRelationEntity.setAppTerminalCode(appTerminalCode);
            saveUserCidRelationEntity.setUserRole(UserUtil.getRole());
            saveUserCidRelationEntity.setUserId(UserUtil.getUserId());
            saveUserCidRelationEntity.setUserCid(cid);
            userCidRelationMapper.insert(saveUserCidRelationEntity);
        }
    }

}
