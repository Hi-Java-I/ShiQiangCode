package com.naiterui.ehp.bs.recommend.mapper;

import com.naiterui.ehp.bs.recommend.vo.ConsultDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author xialiang
 * @Description
 * @date Created in 9:18 2021/8/23
 */
@Mapper
public interface ConsultMapper {
    /**
     * 查询订单详情
     */
    ConsultDetailVO getConsultDetailVO(@Param("id") Long id);
}
