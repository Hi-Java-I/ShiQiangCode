package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.ThirdPartyUserStatus;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author Zan
 * @Create 2025/3/31 15:05
 * @ClassName: ThirdPartyUserStatusMapper
 * @Description : 三方调用用户审核mapper
 */
@Mapper
public interface ThirdPartyUserStatusMapper extends BaseMapper<ThirdPartyUserStatus> {
}
