package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.domain.NoticeType;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Repository;

/**
 * @author zws
 */
@Repository
@Mapper
public interface NoticeTypeMapper extends BaseMapper<NoticeType> {
}