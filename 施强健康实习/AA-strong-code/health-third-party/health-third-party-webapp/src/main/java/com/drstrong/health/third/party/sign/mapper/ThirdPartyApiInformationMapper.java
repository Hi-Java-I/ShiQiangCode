package com.drstrong.health.third.party.sign.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.third.party.sign.entity.mysql.ThirdPartyApiInformationEntity;
import org.apache.ibatis.annotations.Mapper;

/**
* @author liuyi
* @description 针对表【third_party_api_information(第三方API信息表)】的数据库操作Mapper
* @createDate 2025-03-28 09:11:21
* @Entity com.drstong.health.third.party.sign.ThirdPartyApiInformation
*/
@Mapper
public interface ThirdPartyApiInformationMapper extends BaseMapper<ThirdPartyApiInformationEntity> {

}




