package com.naiterui.ehp.bs.cms.modules.sys.service;

import java.io.IOException;
import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dict;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 数据字典
 */
public interface IDictService extends IService<Dict> {

    List<DictVO> queryVueList(String type);

    List<Dict> queryList();

    String upload(MultipartFile file) throws IOException;
}
