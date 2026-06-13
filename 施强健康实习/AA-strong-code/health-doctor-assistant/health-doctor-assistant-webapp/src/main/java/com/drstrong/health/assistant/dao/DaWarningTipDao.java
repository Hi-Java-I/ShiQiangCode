package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.DaWarningTipEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.model.request.warningTip.WarningTipQueryPageRequest;
import com.drstrong.health.assistant.model.response.warningTip.WarningTipVO;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 预警提醒信息表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2023-11-23
 */
public interface DaWarningTipDao extends BaseMapper<DaWarningTipEntity> {

    IPage<WarningTipVO> warningTipQueryPage(Page<WarningTipVO> page, @Param("request") WarningTipQueryPageRequest request);

}
