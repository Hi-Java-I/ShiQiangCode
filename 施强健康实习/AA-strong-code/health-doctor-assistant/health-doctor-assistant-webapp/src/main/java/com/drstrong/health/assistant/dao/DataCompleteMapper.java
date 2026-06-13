package com.drstrong.health.assistant.dao;

import com.drstrong.health.assistant.entity.DataComplete;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.response.DataAnalyseDataCompeteResp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 医生助手数据完善统计表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Mapper
public interface DataCompleteMapper extends BaseMapper<DataComplete> {


    List<DataComplete> selectAllByUcUserIdAndStatDateTypeDataCompletes(@Param("ucUserId") Long ucUserId, @Param("statType") Integer statType, @Param("statDate") LocalDate statDate);

    Long selectAllByUcUserIdAndStatDateAndDataCompletesAndBusinessType(@Param("ucUserId") Long ucUserId, @Param("statType") Integer statType, @Param("statDate") LocalDate statDate , @Param("businessType") Integer businessType);

    /**
     * 通过ID 增加数据完善度数量
     */
    void addCountById(@Param("id") Long id, @Param("num") Long num);


    /**
     * 数据中心列表 - 数据完善度
     */
    List<DataComplete> listDataComplete(@Param("request") DataAnalyseRequest request, @Param("timeFrom") LocalDateTime timeFrom , @Param("timeTo") LocalDateTime timeTo);
}
