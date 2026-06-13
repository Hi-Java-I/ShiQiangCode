package com.naiterui.ehp.bs.cms.modules.activity.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bp.domain.activity.ActivityGroupPatientDetail;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityGroupListDTO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityGroupInfoVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 临观分组详情表 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2023-04-14
 */
@DS(DsName.EHP)
public interface ActivityGroupPatientDetailMapper extends BaseMapper<ActivityGroupPatientDetail> {

    IPage<ActivityGroupInfoVO> listActivityGroup(Page<Long> pageParam, @Param("param") ActivityGroupListDTO activityGroupListDTO);

    List<ActivityGroupInfoVO> listActivityGroupWithoutPage(@Param("param") ActivityGroupListDTO request);
}

