package com.asd.queue.service;

import com.asd.queue.bean.Message;
import com.asd.queue.bean.QueueAddBean;
import com.hazelcast.config.Config;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;

import java.util.UUID;
import java.util.concurrent.DelayQueue;

public class DelayQueueService {
    public static final String MASTER_NAME = "master";
    public static Config config = new Config();
    public static HazelcastInstance hazelcastInstance = Hazelcast.newHazelcastInstance(config);
    public static IMap<String, String> configMap = hazelcastInstance.getMap("config");
    public static IMap<String, Integer> deadLetterMap = hazelcastInstance.getMap("dead_letter");
    public static IMap<String, Message> messageMap = hazelcastInstance.getMap("delayedMessages");
    public static DelayQueue<Message> delayQueue = new DelayQueue<>();


    /**
     * 新增任务
     * @param queueAddBean
     * @return
     */
    public static Message add(QueueAddBean queueAddBean) {
        String uuid = UUID.randomUUID().toString();
        Message message = new Message(uuid, queueAddBean.getUrl(), queueAddBean.getDelayTime(), queueAddBean.getData(), queueAddBean.getType(),queueAddBean.getRetryNum(),queueAddBean.getRetryInterval());
        delayQueue.put(message);
        messageMap.put(uuid, message);
        return message;
    }

    /**
     * 删除任务
     * @param uuid
     */
    public static void remove(String uuid) {
        Message message= messageMap.get(uuid);
        delayQueue.remove(message);
        messageMap.remove(message.getUuid());
    }
}
