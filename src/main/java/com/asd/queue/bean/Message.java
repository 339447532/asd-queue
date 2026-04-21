package com.asd.queue.bean;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

/**
 * @author zhanqi
 * @since 2023/12/15 16:11
 */
public class Message implements Delayed, Serializable {
    private static final long serialVersionUID = 1580175879713296211l;
    //uuid
    private String uuid;
    //回调接口地址
    private String url;
    private String data;
    private String type;
    private Integer retryNum;
    private Long retryInterval;
    private Long delayTime;

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }


    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getRetryNum() {
        return retryNum;
    }

    public void setRetryNum(Integer retryNum) {
        this.retryNum = retryNum;
    }

    public Long getRetryInterval() {
        return retryInterval;
    }

    public void setRetryInterval(Long retryInterval) {
        this.retryInterval = retryInterval;
    }

    public Long getDelayTime() {
        return delayTime;
    }

    public void setDelayTime(Long delayTime) {
        this.delayTime = delayTime;
    }

    public Message(String uuid, String url, Long delayTime, String data, String type, Integer retryNum,Long retryInterval) {
        this.uuid = uuid;
        this.url = url;
        this.delayTime = System.currentTimeMillis() + delayTime;
        this.data = data;
        this.type = type;
        this.retryNum = retryNum;
        this.retryInterval = retryInterval;
    }


    @Override
    public long getDelay(TimeUnit unit) {
        long diff = delayTime - System.currentTimeMillis();
        return unit.convert(diff, TimeUnit.MILLISECONDS);
    }

    @Override
    public int compareTo(Delayed o) {
        if (this.delayTime < ((Message) o).delayTime) {
            return -1;
        } else if (this.delayTime > ((Message) o).delayTime) {
            return 1;
        }
        return 0;
    }

    @Override
    public String toString() {
        return "Message{" +
                "uuid='" + uuid + '\'' +
                ", url='" + url + '\'' +
                ", data='" + data + '\'' +
                ", type='" + type + '\'' +
                ", retryNum=" + retryNum +
                ", retryInterval=" + retryInterval +
                ", delayTime=" + delayTime +
                '}';
    }
}
