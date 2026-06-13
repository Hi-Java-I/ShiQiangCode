package cn.strong.letao.work.order.dao.mybatis;

import cn.strong.letao.work.order.model.WorkorderEventRetryRecord;
import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 工单重试记录表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-27
 */
public interface WorkorderEventRetryRecordMapper extends CustomBaseMapper<WorkorderEventRetryRecord> {

    /**
     * 查询待处理的重试记录
     *
     * @param startId 开始ID
     * @param limit   查询条数
     * @return
     */
    List<WorkorderEventRetryRecord> selectNotSuccess(@Param("startId") Long startId, @Param("limit") Integer limit);

}
