package com.drstrong.health.uaa.mapper;

import cn.strong.erp.query.model.StaffVo;
import com.drstrong.health.uaa.domain.UcPostInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.dto.StaffInfoDTO;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * <p>
 * 岗位表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
public interface UcPostInfoMapper extends BaseMapper<UcPostInfo> {

    UcPostInfo selectByCompanyIdAndPostId(@Param("companyId") Integer companyId, @Param("postId") Integer postId);

    /**
     * 获取角色id
     * @param data
     * @return
     */
    Long selectRoleId(StaffInfoDTO data);
}
