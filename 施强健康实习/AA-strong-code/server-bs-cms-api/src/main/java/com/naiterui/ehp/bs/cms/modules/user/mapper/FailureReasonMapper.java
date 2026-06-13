package com.naiterui.ehp.bs.cms.modules.user.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.ExistFailureReasonsBO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/5/19
 * @Description:
 */
@DS(DsName.CMS)
public interface FailureReasonMapper {
    /**
     * 所有审核不通过原因
     *
     * @param userId
     */
    @Transactional(readOnly = true)
    List<ExistFailureReasonsBO> selectFailureReason(@Param("userId") Long userId, @Param("value") String value, @Param("type") Integer type);

    /**
     * 增加审核不通过原因
     *
     * @param name
     * @param userId
     */
    void insertFailureReason(@Param("name") String name, @Param("userId") Long userId, @Param("type") Integer type);

    /**
     * 删除不通过原因
     *
     * @param id
     * @param userId
     */
    void deleteFailureReason(@Param("id") Long id, @Param("userId") Long userId, @Param("type") Integer type);

    /**
     * 更新不通过原因
     *
     * @param id
     * @param userId
     */
    void updateFailureReason(@Param("id") Long id, @Param("value") String value, @Param("userId") Long userId, @Param("type") Integer type);
}