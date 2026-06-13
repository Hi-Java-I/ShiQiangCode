package com.drstrong.health.uaa.mapper;

import com.drstrong.health.mybatis.crypt.EncryptField;
import com.drstrong.health.uaa.domain.UcUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * <p>
 * 用户信息表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-27
 */
public interface UcUserMapper extends BaseMapper<UcUser> {
    UcUser selectByMobile(@EncryptField @Param("mobile") String mobile);

    UcUser selectByUnionId(String unionId);

    UcUser selectByMobileAndUnionId(@EncryptField @Param("mobile") String mobile, @Param("unionId") String unionId);

    UcUser selectById(@Param("id") Long id);

    Integer deleteById(Long id);
}
