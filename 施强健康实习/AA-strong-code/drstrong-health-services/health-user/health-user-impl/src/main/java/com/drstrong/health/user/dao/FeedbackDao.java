package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.controller.dataInitialization.FeedbackDTO;
import com.drstrong.health.user.entity.FeedbackEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 用户使用反馈表 Mapper 接口
 * </p>
 *
 * @author zkp
 * @since 2021-09-04
 */
@Mapper
public interface FeedbackDao extends BaseMapper<FeedbackEntity> {

    List<FeedbackDTO> getList();
}
