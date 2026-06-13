package com.drstrong.health.third.party.sign.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.third.party.constant.DBName;
import com.drstrong.health.third.party.sign.entity.pgsql.ThirdPartyInterfaceCallRecordEntity;
import org.apache.ibatis.annotations.Mapper;

/**
* @author liuyi
* @description 针对表【third_party_interface_call_record(第三方接口调用记录表)】的数据库操作Mapper
* @createDate 2025-03-28 11:05:38
* @Entity com.drstong.health.third.party.sign.ThirdPartyInterfaceCallRecord
*/
@Mapper
@DS(DBName.PG)
public interface ThirdPartyInterfaceCallRecordMapper extends BaseMapper<ThirdPartyInterfaceCallRecordEntity> {

}




