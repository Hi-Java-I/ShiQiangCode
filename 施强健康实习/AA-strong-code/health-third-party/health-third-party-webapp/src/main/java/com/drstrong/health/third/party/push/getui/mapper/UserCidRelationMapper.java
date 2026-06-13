package com.drstrong.health.third.party.push.getui.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.third.party.push.getui.entity.UserCidRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserCidRelationMapper extends BaseMapper<UserCidRelationEntity> {

    void cleanCid(@Param("appTerminalCode") String appTerminalCode, @Param("cid") String cid);

    UserCidRelationEntity selectUserCid(@Param("appTerminalCode") String appTerminalCode, @Param("role") Integer role, @Param("userId") Long userId);
}




