package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.entity.DaDoctorListLog;
import com.drstrong.health.assistant.model.response.DoctorListCountVO;

import java.util.List;


/**
 * <p>
 * 医生黑白名单 操作日志表 Mapper 接口
 * </p>
 *
 * @author cf
 * @since 2022-09-15
 */
public interface DaDoctorListLogDao extends BaseMapper<DaDoctorListLog> {

    /**
     * 获取黑白名单数量
     * @return
     */
    List<DoctorListCountVO> doctorCountList();

    /**
     * 获取更新时间
     * @return
     */
    List<DoctorListCountVO> doctorGetTime();
}
