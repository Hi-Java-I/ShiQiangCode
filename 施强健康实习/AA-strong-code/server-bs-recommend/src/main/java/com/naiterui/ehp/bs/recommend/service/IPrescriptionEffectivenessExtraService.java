package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionEffectivenessExtra;
import com.naiterui.ehp.bs.recommend.dto.DetermineEffectivenessDTO;

import java.util.Date;


public interface IPrescriptionEffectivenessExtraService extends IService<PrescriptionEffectivenessExtra> {

    void doSystemDeterminingExtraSave(MedicationRecom recom);

    void updateEffectivenessExtra(DetermineEffectivenessDTO dto, Long userId, Integer role);

    void saveOrUpdateEffectivenessExtra(String serialNumber, Integer determineResult, Long userId, Integer role);

    void removePrescriptionEffectivenessExtra(String serialNumber);

    void dealHistory(int batchSize, Long startId, Long endId);

    void dealCompensationData(int batchSize, Date startTime, Date endTime);

    void dealHistoryV2(int batchSize);

    void repairHistory(int batchSize);
}
