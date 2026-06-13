package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.dto.ConsultQueryDTO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureConsult;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ConsultListVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@DS(DsName.EHP)
public interface CureConsultMapper extends BaseMapper<CureConsult> {

    /**
     * 分页获取问诊订单
     *
     * @param page 分页对象,xml中可以从里面进行取值,传递参数 Page 即自动分页,必须放在第一位(你可以继承Page实现自己的分页对象)
     * @param queryDTO
     * @return
     */
    @Transactional(readOnly = true)
    IPage<ConsultListVO> pageConsult(Page<?> page, @Param("queryDTO") ConsultQueryDTO queryDTO);



    /**
     * 问诊订单详情
     * @param id
     * @return
     */
    ConsultListVO detailMyConsults(Long id);
}
