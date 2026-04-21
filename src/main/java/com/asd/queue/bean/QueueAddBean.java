package com.asd.queue.bean;

import lombok.Data;

/**
 * @author zhanqi
 * @since 2023/12/16 13:47
 */
@Data
public class QueueAddBean {
    private String url;
    private String data;
    private String type;
    private Long delayTime;
    private Integer retryNum=0;
    private Long retryInterval=5000l;
}
