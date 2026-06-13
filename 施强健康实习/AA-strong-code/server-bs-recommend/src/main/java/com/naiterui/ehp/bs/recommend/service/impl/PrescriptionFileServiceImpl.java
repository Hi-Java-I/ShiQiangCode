package com.naiterui.ehp.bs.recommend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionFile;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionFileMapper;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionFileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 处方相关文件表 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
@Service
public class PrescriptionFileServiceImpl extends ServiceImpl<PrescriptionFileMapper, PrescriptionFile> implements IPrescriptionFileService {

    @Value("${file.pre.fix}")
    private String filePrefix;

    @Override
    public List<String> getPrescriptionPicUrlsByPresIdAndType(Long presOfflineId, int presType) {
        AssertUtils.notNull(presOfflineId, "处方id不能为空");
        List<PrescriptionFile> fileList = this.list(Wrappers.<PrescriptionFile>lambdaQuery()
                .eq(PrescriptionFile::getBusinessId, presOfflineId)
                .eq(PrescriptionFile::getBusinessType, PrescriptionConstant.PRES_OFFLINE)
                .select(PrescriptionFile::getFileUrl));

        List<String> collect = fileList.stream().map(PrescriptionFile::getFileUrl).collect(Collectors.toList());
        return replaceUrlAddPrefix(collect);
    }


    /**
     * 加前缀
     *
     * @param picUrls
     * @return
     */
    private List<String> replaceUrlAddPrefix(List<String> picUrls) {
        List<String> list = new ArrayList<>();
        for (String url : picUrls) {
            if (!url.contains(filePrefix)) {
                // 不包含前缀  为相对路径时，加上前缀
                list.add(filePrefix + url);
            } else {
                // 否则不加前缀
                list.add(url);
            }
        }
        return list;
    }
}
