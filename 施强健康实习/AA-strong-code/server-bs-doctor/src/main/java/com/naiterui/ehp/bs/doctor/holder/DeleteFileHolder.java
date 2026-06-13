package com.naiterui.ehp.bs.doctor.holder;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.doctor.utils.RedisUtils;

/**
 * 本方法可以在事物提交，事物回滚的时候，保证文件能正确的在磁盘上删除文件
 * @author 王泽浩
 * @since 1.0.0
 */
public class DeleteFileHolder {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeleteFileHolder.class);

    private static final String BASE_DELETE_FILE_REDIS = "naiterui-dr|delete_file_flag";

    /**
     * redis key 前缀
     */
    private static final String WILL_DELETE_FILE_REDIS = BASE_DELETE_FILE_REDIS;

    /**
     * 删除文件 redis key
     */
    private static final String DELETE_FILE_REDIS = "naiterui|delete_file";

    /**
     * WILL_DELETE_FILE_REDIS + DELETC_FILE_DB
     */
    private static final String DELETC_FILE_DB = "DB_";

    /**
     * WILL_DELETE_FILE_REDIS + DELETC_FILE_WILL
     */
    private static final String DELETC_FILE_WILL = "WILL2DB_";

    /**
     * 确认是否可以删除
     */
    private static final String CONFIRM_DELETC_FILE = "_CONFIRM";

    /**
     * 上传的基础目录
     */
    private static final String BASE_PATH = ConfigUtil.getString("baseUpload");

    /**
     * 将要在数据库存取的图片
     * @param doctorId 医生ID
     * @param path 图片相对路径
     */
    public static void putWill2DbPath(long doctorId, String path) {
        if (StringUtils.isNotEmpty(path)) {
            String redisKey = getWill2DbRedisKey(doctorId);
            setPath(redisKey, path);
        }
    }

    /**
     * 数据库将要删除的图片
     * @param doctorId 医生ID
     * @param path 图片相对路径
     */
    public static void putDbPath(long doctorId, String path) {
        if (StringUtils.isNotEmpty(path)) {
            String redisKey = getDbRedisKey(doctorId);
            setPath(redisKey, path);
        }
    }

    /**
     * 确认该医生数据库查询出来的图片可以删除
     * @param doctorId 医生ID
     */
    public static void confirmDbPathDel(long doctorId) {

        // 确认删除,
        String redisKey = getDbRedisKey(doctorId);
        convert(redisKey);

        // 清除将要保存数据库的redis
        RedisUtils.delete(getWill2DbRedisKey(doctorId));

    }

    /**
     * 确认该医生上传的图片可以删除
     * @param doctorId 医生ID
     */
    public static void confirmWill2DbPathDel(long doctorId) {

        // 确认删除,
        String redisKey = getWill2DbRedisKey(doctorId);
        convert(redisKey);

        // 清除将要保存数据库的redis
        RedisUtils.delete(getDbRedisKey(doctorId));

    }

    /**
     * 将需要删除的文件，放到确认删除的队列中
     * @param redisKey
     */
    private static void convert(String redisKey) {

        Long llen = RedisUtils.llen(redisKey);

        if (llen != null) {

            for (long i = 0; i < llen; i++) {

                String path = RedisUtils.lpop(redisKey);

                setPath(DELETE_FILE_REDIS, path);

            }

        }
        // 清除将要保存数据库的redis
        RedisUtils.delete(redisKey);
    }

    // 获取数据库存储的图片，redis key
    private static String getDbRedisKey(long doctorId) {
        return WILL_DELETE_FILE_REDIS + DELETC_FILE_DB + doctorId;
    }

    // 获取将要在数据库保存的图片，redis key
    private static String getWill2DbRedisKey(long doctorId) {
        return WILL_DELETE_FILE_REDIS + DELETC_FILE_WILL + doctorId;
    }

    // 设置路径
    private static void setPath(String redisKey, String path) {
        RedisUtils.lpush(redisKey, path);
    }

}
