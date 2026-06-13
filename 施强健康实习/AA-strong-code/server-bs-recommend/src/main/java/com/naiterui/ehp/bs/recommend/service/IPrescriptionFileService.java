package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionFile;

import java.util.List;

/**
 * <p>
 * 处方相关文件表 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
public interface IPrescriptionFileService extends IService<PrescriptionFile> {

    /**
     * 查询线下处方图片
     *
     * @param presOfflineId
     * @param presType  0: 线上  1：线下
     * @return
     */
    List<String> getPrescriptionPicUrlsByPresIdAndType(Long presOfflineId, int presType);
}
