package com.naiterui.ehp.bs.cms.modules.maintain.service;

import cn.strong.common.base.Result;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.cooperation.hospital.analyse.dto.HospitalIdNameDTO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.maintain.request.HospitalQuery;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.AllExistUnitVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.CmsCityVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.ModifyUnitVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.SimpleUnitVO;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/4/21 下午7:09
 * @since 1.0.0
 */
public interface IUnitService {

    /**
     * 分页参数
     * @param pageParamsVO
     * @return
     */
    PageVO<AllExistUnitVO> getAllExistUnit(PageParamsVO pageParamsVO);

    /**
     * 获取省市区
     */
    List<CmsCityVO> getCity();

    /**
     * 根据医院名字搜索医院
     * @param name
     * @return
     */
    List<AllExistUnitVO> getExistUnitByCondition(String name);

    List<SimpleUnitVO> getSimpleExistUnitByCondition(String name);

    /**
     * 根据医院名字搜索医院并分页
     * @param hospitalName
     * @param pageNo
     * @param pageSize
     * @return
     */
    PageVO<AllExistUnitVO> getExistUnitByConditionPagination(String hospitalName,Integer pageNo,Integer pageSize);

    /**
     * 根据医院ID搜索医院
     * @param unitId
     * @return
     */
    AllExistUnitVO getExistUnitById(Integer unitId);


    /**
     * 根据医院ID批量搜索医院
     * @param unitIds
     * @return
     */
    List<AllExistUnitVO> getExistUnitsById(List<Integer> unitIds);




    /**
     * 修改医院
     * @param modifyUnitVO
     * @return
     */
    void modifyUnit(ModifyUnitVO modifyUnitVO) throws BusinessException;

    /**
     * 根据id 查询 医院名称
     * @param ids
     * @return
     */
    List<HospitalIdNameDTO> getHospitalNameByIds(@RequestBody List<Long> ids);

    PageResult<AllExistUnitVO> pageExistUnitByName(HospitalQuery hospitalQuery);

    ResponseVO<Result> saveOrUpdateUnit(ModifyUnitVO modifyUnitVO) ;

    List<SimpleUnitVO> getSimpleUnitBySourceType(Integer sourceType);
}
