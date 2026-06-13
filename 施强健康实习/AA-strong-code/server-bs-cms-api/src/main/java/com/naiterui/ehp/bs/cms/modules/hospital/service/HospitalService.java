package com.naiterui.ehp.bs.cms.modules.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bs.cms.modules.common.entity.Hospital;
import com.naiterui.ehp.bs.cms.modules.hospital.vo.HospitalSourceVo;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/4/24 17:32
 */
public interface HospitalService extends IService<Hospital> {
    /**
     * 根据id查询
     *
     * @author liuqiuyi
     * @date 2023/4/24 17:37
     */
    HospitalVO queryById(Long id);

    /**
     * 根据id查询
     *
     * @author liuqiuyi
     * @date 2024/2/20 16:47
     */
    List<HospitalVO> listHospitalByIds(Set<Long> ids);

    /**
     * 根据医院ID获取号源配置信息
     * @param hospId
     * @return
     */
    HospitalSourceVo queryByHospitalId(Long hospId);

    /**
     * 根据ids和类型查询医院配置信息
     * @param ids  医院id集合
     * @param type 对接his病历
     * @return 返回医院信息
     */
    List<HospitalVO> queryHospitalConfigByIdsAndType(@RequestParam("ids") Set<Long> ids, @RequestParam("type") String type);
}
