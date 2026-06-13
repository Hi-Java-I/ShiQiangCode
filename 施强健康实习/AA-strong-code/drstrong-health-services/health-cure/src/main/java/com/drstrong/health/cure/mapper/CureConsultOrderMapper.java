package com.drstrong.health.cure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.cure.dto.ConsultOrderQueryDTO;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.vo.consult.ConsultOrderListVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * 问诊订单 Mapper 接口
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
@Repository
public interface CureConsultOrderMapper extends BaseMapper<CureConsultOrder> {

    /**
     * 分页获取问诊订单
     *
     * @param page 分页对象,xml中可以从里面进行取值,传递参数 Page 即自动分页,必须放在第一位(你可以继承Page实现自己的分页对象)
     * @param queryDTO
     * @return
     */
    IPage<ConsultOrderListVO> listConsultOrder(Page<?> page, @Param("queryDTO") ConsultOrderQueryDTO queryDTO);

}
