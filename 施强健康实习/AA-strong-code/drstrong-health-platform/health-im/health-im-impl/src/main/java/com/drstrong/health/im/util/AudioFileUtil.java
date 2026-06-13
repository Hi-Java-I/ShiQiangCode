package com.drstrong.health.im.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ws.schild.jave.EncoderException;
import ws.schild.jave.MultimediaObject;

import java.net.MalformedURLException;
import java.net.URL;


/**
 * @author admin
 */
@Component
@Slf4j
public class AudioFileUtil {
    public static long getVoiceDuration(String fileUrl) {
        long duration = 0;
        try {
            URL url = new URL(fileUrl);
            MultimediaObject multimediaObject = new MultimediaObject(url);
            duration = (multimediaObject.getInfo().getDuration()) / 1000;
        } catch (EncoderException | MalformedURLException e) {
            log.error("音频时长获取异常,fileUrl:{},e:{}", fileUrl, e);
            duration = 3;
            return duration;
        }
        return duration;
    }

}


