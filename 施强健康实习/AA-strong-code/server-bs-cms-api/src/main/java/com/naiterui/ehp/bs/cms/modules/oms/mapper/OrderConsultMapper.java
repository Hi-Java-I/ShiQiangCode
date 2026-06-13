package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderConsultExcelVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderConsultVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/10/15
 * @Description:
 */
@DS(DsName.EHP)
public interface OrderConsultMapper extends BaseMapper<OrderConsultVO> {
    
    /**
     * 分页获取数据
     * @param page
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    Page<OrderConsultVO> getPage(@Param("page") IPage<OrderConsultVO> page, @Param("ew") Wrapper<OrderConsultVO> entityWrapper);
    
    /**
     * 获取全部数据
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<OrderConsultExcelVO> selectAllOrderConsult(@Param("ew") Wrapper<OrderConsultVO> entityWrapper);
}