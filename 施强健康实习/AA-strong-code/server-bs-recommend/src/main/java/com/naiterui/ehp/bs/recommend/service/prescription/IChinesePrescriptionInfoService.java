package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.naiterui.ehp.bs.recommend.bean.prescription.ChinesePrescriptionInfoEntity;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 中药处方扩展信息表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
public interface IChinesePrescriptionInfoService extends IService<ChinesePrescriptionInfoEntity> {


    /**
     * 保存、更新协定方扩展信息
     *
     * @param dto
     */
    void saveOrUpdateChineseProtocolPrescriptionInfo(ProtocolPrescriptionDTO dto);

    /**
     * 通过处方编号删除处方扩展信息
     *
     * @param prescriptionSn
     */
    void delByPrescriptionSn(String prescriptionSn);

    void batchDelByPrescriptionSn(List<String> prescriptionSnList);


    /**
     * 通过处方编号查询
     *
     * @param prescriptionSn
     * @return
     */
    ChinesePrescriptionInfoEntity queryByPrescriptionSn(String prescriptionSn);


    /**
     * 通过处方编号批量查询
     *
     * @param prescriptionSnList
     * @return
     */
    List<ChinesePrescriptionInfoEntity> queryByPrescriptionSnList(List<String> prescriptionSnList);

    void batchSaveChineseProtocolPrescriptionInfo(String bussinessSn, ProtocolPrescriptionDTO dto);

    Map<String, ChinesePrescriptionInfoEntity> queryMapByPrescriptionSnList(List<String> prescriptionSnList);

    Map<String, ChinesePrescriptionInfoVO> queryChinesePrescriptionVOMapByPrescriptionSnList(List<String> prescriptionSnList);
}
