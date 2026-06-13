package com.naiterui.ehp.bs.cms.modules.oms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.ConsultQueryDTO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureConsult;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ConsultListVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface ICureConsultService extends IService<CureConsult> {


    /**
     * 问诊分页
     *
     * @param current  当前页
     * @param size     大小
     * @param queryDTO 查询dto
     * @return {@link PageResult}<{@link ConsultListVO}>
     */
    PageResult<ConsultListVO> pageConsult(Integer current, Integer size, ConsultQueryDTO queryDTO);


    /**
     * 导出问诊excel
     *
     * @param pageParamsVO
     * @param queryDTO     查询dto
     * @param request      请求
     * @param response     响应
     * @throws IOException       ioexception
     * @throws BusinessException 业务异常
     */
    void exportExcelConsult(NewPageParamsVO pageParamsVO, ConsultQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    /**
     * 问诊详情
     *
     * @param id
     * @return
     */
    ConsultListVO detailMyConsults(Long id);

}

