package com.drstrong.health.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.im.entity.BatchSendMsgRecordEntity;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * BD群发信息表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-09-16
 */
public interface BatchSendMsgRecordMapper extends BaseMapper<BatchSendMsgRecordEntity> {

    void insertRecord(@Param("entity") BatchSendMsgRecordEntity entity);

    void updateSuccessRecordStatus(@Param("entity") BatchSendMsgRecordEntity entity);

    void updateSuccessRecordStatusByJob(@Param("entity") BatchSendMsgRecordEntity entity);

}
