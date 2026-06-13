package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bp.domain.MessagePushHistory;
import com.naiterui.ehp.bs.doctor.request.NoticeMessageQueryRequest;
import org.apache.ibatis.annotations.Param;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author zws
 * 旧系统消息
 */
@Mapper
@Repository
public interface MessagePushHistoryMapper extends BaseMapper<MessagePushHistory> {

    /**
     * 查询未读的消息
     *
     * @param doctorId
     * @param contents
     * @return
     */
    List<MessagePushHistory> listUnreadMessage(@Param("doctorId") Long doctorId, @Param("contents") List<String> contents);

    /**
     * 查询医生最后一条消息
     *
     * @param doctorId
     * @param contents
     * @return
     */
    MessagePushHistory getLastMessage(@Param("doctorId") Long doctorId, @Param("contents") List<String> contents);

    /**
     * 分页查询医生消息
     *
     * @param page
     * @param request
     * @return
     */
    IPage<MessagePushHistory> page(Page<MessagePushHistory> page, @Param("request") NoticeMessageQueryRequest request, @Param("contents") List<String> contents);

}
