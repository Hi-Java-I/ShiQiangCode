package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.SurveySendReportEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <p>
 * 随访量表推送统计表 Mapper 接口
 * </p>
 *
 * @author zkp
 * @since 2021-09-06
 */
public interface SurveySendReportDao extends BaseMapper<SurveySendReportEntity> {

    /**
     * 累加提交总数
     * @param surveyId
     * @param offset
     */
    void updateSubmitCount(@Param("surveyId") Long surveyId, @Param("offset") Integer offset);

}
