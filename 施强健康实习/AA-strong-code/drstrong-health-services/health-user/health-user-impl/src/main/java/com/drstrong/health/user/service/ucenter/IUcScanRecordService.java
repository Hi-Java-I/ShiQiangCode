package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.domain.source.JumpProjectOrDoctorInfo;
import com.drstrong.health.user.domain.source.UcUserSourceInfo;
import com.drstrong.health.user.dto.request.UcScanAccompanyRequest;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.drstrong.health.user.entity.UcScanRecordEntity;

import java.util.List;

/**
 * <p>
 * 用户扫码记录表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-11
 */
public interface IUcScanRecordService extends IService<UcScanRecordEntity> {
    void recordScan(UcUserSourceInfo ucUserSourceInfo);

    /**
     * 查询最后一次的扫码来源
     *
     * @author liuqiuyi
     * @date 2025/3/4 20:13
     */
    UcScanRecordResponse queryLastScanRecord(String unionId, Integer source);

    UcScanRecordResponse queryLastScanListRecord(String unionId, List<Integer> sources);

    /**
     * 查询今日的扫码来源
     *
     * @param unionId
     * @return
     */
    List<UcScanRecordResponse> queryTodayScanRecord(String unionId);

    /**
     * 查询接收的扫码来源列表
     *
     * @param request
     * @return
     */
    List<UcScanRecordResponse> queryReceiveScanRecordList(UcScanAccompanyRequest request);

    UcScanRecordEntity queryLastRecordByUcUserIdAndSource(Long ucUserId, Integer source);

    JumpProjectOrDoctorInfo  JumpProjectOrDoctorInfo(Long ucUserId, Integer source);

    /**
     * unionId必传 其他可选
     * @param sources
     * @param unionId
     * @param limit
     * @return
     */
    List<UcScanRecordEntity> getUcScanRecordEntityList(List<Integer> sources, String unionId, Integer limit);

    /**
     * 根据unionId查询扫码记录
     *
     * @author liuqiuyi
     * @date 2025/8/28 9:54
     */
    List<Long> listScanRecordIdByUnionId(String unionId);

    /**
     * 根据主键id更新信息
     *
     * @author liuqiuyi
     * @date 2025/8/28 10:10
     */
    boolean updateScanRecordEntityByIds(List<Long> ids, String unionId, String openId);

    UcScanRecordResponse queryLastSmartScan(String remark, List<Integer> sources);
}
