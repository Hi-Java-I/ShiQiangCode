package com.naiterui.ehp.bs.cms.modules.app.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.dto.CooperationDeptHospitalDTO;
import com.naiterui.ehp.bs.cms.modules.app.entity.BsHospitalDept;
import com.naiterui.ehp.bs.cms.modules.app.vo.BsHospitalDeptVO;

import java.util.List;


/**
 * <p>
 * 66 医院 部门 关联表 服务类
 * </p>
 *
 * @author cf
 * @since 2022-09-20
 */
public interface IBsHospitalDeptService extends IService<BsHospitalDept> {

    /**
     * 新增
     * @param bsHospitalDeptVO
     * @return
     */
    CommonResponse<Void> add(BsHospitalDeptVO bsHospitalDeptVO);

    /**
     * 列表展示
     * @param bsHospitalDeptVO
     * @return
     */
    CommonResponse<Page<BsHospitalDeptVO>> list(BsHospitalDeptVO bsHospitalDeptVO);

    /**
     * 逻辑删
     * @param id
     * @return
     */
    CommonResponse<Void> delete(Long id);

    List<CooperationDeptHospitalDTO> getCooperationHospitals(List<Long> deptIdList);
}
