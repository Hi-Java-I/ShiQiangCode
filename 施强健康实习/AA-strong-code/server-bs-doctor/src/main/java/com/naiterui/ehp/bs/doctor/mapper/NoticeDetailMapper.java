package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.domain.NoticeDetail;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Repository;

/**
 * @author zws
 */
@Repository
@Mapper
public interface NoticeDetailMapper extends BaseMapper<NoticeDetail> {
}