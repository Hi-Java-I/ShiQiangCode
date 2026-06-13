package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.BacklogEntity;
import com.drstrong.health.assistant.model.request.BacklogRequest;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 待办日程表 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2022-06-30
 */
public interface BacklogDao extends BaseMapper<BacklogEntity> {

    IPage<BacklogVO> doctorBacklogList(Page<BacklogVO> page, @Param("backlogRequest") BacklogRequest backlogRequest);

    IPage<BacklogVO> doctorBacklogListByType(Page<BacklogVO> page, @Param("backlogRequest") BacklogRequest backlogRequest, @Param("typeList") List<Integer> typeList);

    IPage<BacklogVO> pageQueryBacklog(Page<BacklogVO> page, @Param("queryDoctorBacklogReq") QueryDoctorBacklogReq queryDoctorBacklogReq);

    IPage<BacklogVO> pageQueryBacklogV2(Page<BacklogVO> page, @Param("queryDoctorBacklogReq") QueryDoctorBacklogReq queryDoctorBacklogReq);

    List<BacklogVO> queryBacklogList( @Param("queryDoctorBacklogReq") QueryDoctorBacklogReq queryDoctorBacklogReq);

}
