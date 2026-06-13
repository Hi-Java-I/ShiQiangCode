package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bs.patient.vo.index.RecordIndexVo;

public interface IAsyRecordService {
    /**
     * 添加病例到搜索服务
     * AsyRecordService.add()
     * @Author YongYang
     * @Date 2017年6月15日
     * @since 1.0.0
     * @param recordIndex
     */
    void addToRecord(RecordIndexVo recordIndex);

    /**
     * 更新病例到搜索服务
     * AsyRecordService.update()
     * @Author YongYang
     * @Date 2017年6月15日
     * @since 1.0.0
     * @param recordIndexVo
     */
    void updateToRecord(RecordIndexVo recordIndexVo);

    /**
     * 删除病例
     * AsyRecordService.delToRecord()
     * @Author YongYang
     * @Date 2017年6月15日
     * @since 1.0.0
     * @param uuid
     * @param source
     */
    void delToRecord(String uuid, Integer source);

    /**
     * 添加失败诊疗记录
     * @Author YongYang
     * @Date 2017年6月17日
     * @since 1.0.0
     * @see com.naiterui.ehp.bs.patient.service.IAsyRecordService#addFaildRecord()
     */
    void addFaildRecord();

}
