package com.naiterui.ehp.bs.cms.modules.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.utils.RedisKeysUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dict;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DictMapper;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements IDictService {
    @Value("${ehp.temppath}")
    private String tempUploadPath;

    @Resource
    RedisKeysUtils redisKeysUtils;

    @Override
//    @CacheEvict(value = CacheConstants.DICT, allEntries = true, key = "#entity.type")
    public boolean save(Dict entity) {
        boolean save = super.save(entity);
        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.DICT));
        return save;
    }

    @Override
//    @Cacheable(value = CacheConstants.DICT, key = "#type")
    public List<DictVO> queryVueList(String type) {
        return this.baseMapper.getByType(type);
    }

    @Override
    public List<Dict> queryList() {
        QueryWrapper<Dict> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("created_at");
        queryWrapper.orderByAsc("order_num");
        List<Dict> dicts = super.list(queryWrapper);
        return BaseTree.listToTree(dicts);
    }

    @Override
//    @CacheEvict(value = CacheConstants.DICT, allEntries = true, key = "#dict.type")
    public boolean updateById(Dict dict) {
        Preconditions.checkNotNull(dict.getId(), "字典ID不能为null");
        boolean update = super.updateById(dict);
        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.DICT));
        return update;
    }

    @Override
//    @CacheEvict(value = CacheConstants.DICT, allEntries = true)
    public boolean removeByIds(Collection<? extends Serializable> idList) {
        boolean flag = super.removeByIds(idList);
        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.DICT));
        return flag;
    }

    @Override
    public String upload(MultipartFile file) throws IOException {
        String fileName = UUID.randomUUID() + "." + file.getOriginalFilename().split("\\.")[1];
        String imgHost = DictUtil.getNameByTypeAndCode("img_host_type", "2");
        FileUtils.copyInputStreamToFile(file.getInputStream(), new File(tempUploadPath + "temp/" + fileName));
        return imgHost + "temp/" + fileName;
    }
}
