package com.naiterui.ehp.bs.doctor.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.domain.UserInformationStaging;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/12/13
 */
@Mapper
public interface UserInformationStagingMapper extends BaseMapper<UserInformationStaging> {


    UserInformationStaging selectByUserIdAndUserTypeAndStagingStatus(@Param("ucUserId") Long ucUserId, @Param("userType") Integer userType, @Param("source") String source, @Param("stagingStatus") Integer stagingStatus);
}
