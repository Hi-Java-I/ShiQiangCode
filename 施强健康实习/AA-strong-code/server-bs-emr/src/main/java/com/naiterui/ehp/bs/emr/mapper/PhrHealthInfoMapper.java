package com.naiterui.ehp.bs.emr.mapper;

import com.naiterui.ehp.bs.emr.dto.HealthInfoDTO;
import com.naiterui.ehp.bs.emr.entity.mysql.PhrHealthInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 患者健康信息 Mapper 接口
 * </p>
 *
 * @author zws
 * @since 2022-04-08
 */
@Mapper
public interface PhrHealthInfoMapper extends BaseMapper<PhrHealthInfo> {

}
