package com.asd.queue.config;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.asd.queue.bean.Message;
import com.asd.queue.service.DelayQueueService;
import com.hazelcast.cluster.Cluster;
import com.hazelcast.cluster.Member;
import com.hazelcast.cluster.MembershipEvent;
import com.hazelcast.cluster.MembershipListener;
import com.hazelcast.map.IMap;
import io.jooby.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author zhanqi
 * @since 2023/12/16 15:22
 */
@Slf4j
public class StartRunnable implements SneakyThrows.Runnable {
    Cluster cluster = DelayQueueService.hazelcastInstance.getCluster();
    ExecutorService cachedThreadPool = Executors.newFixedThreadPool(32);
    Boolean isRun = false;

    @Override
    public void tryRun() {
        cluster.addMembershipListener(new MembershipListener() {
            @Override
            public void memberAdded(MembershipEvent membershipEvent) {
                System.out.println(membershipEvent);
            }

            @Override
            public void memberRemoved(MembershipEvent membershipEvent) {
                if (!cluster.getMembers().contains(DelayQueueService.configMap.get(DelayQueueService.MASTER_NAME))) {
                    processDelayedMessages(cluster, DelayQueueService.configMap, DelayQueueService.messageMap, DelayQueueService.delayQueue);

                }
            }
        });
    }

    @Override
    public void run() {
        SneakyThrows.Runnable.super.run();
        Set<Member> clusterMembers = cluster.getMembers();
        Member localMember = cluster.getLocalMember();

        String voteClusterUuid = clusterMembersVote(clusterMembers);
        String localMemberUuid = localMember.getUuid().toString();

        if (localMemberUuid.equals(voteClusterUuid)) {
            isRun = true;
            exeProcessMessage();
        }
    }

    /**
     * 选举
     *
     * @param clusterMembers
     * @return
     */
    public String clusterMembersVote(Set<Member> clusterMembers) {
        List<Member> hosts = new ArrayList<>(clusterMembers);
        Collections.sort(hosts, (p1, p2) -> {
            Integer p1Host = Integer.valueOf(p1.getAddress().getHost().replaceAll("\\.", ""));
            Integer p2Host = Integer.valueOf(p2.getAddress().getHost().replaceAll("\\.", ""));
            return p2Host - p1Host;
        });
        System.out.println(hosts);
        return hosts.get(0).getUuid().toString();
    }

    /**
     * 执行队列
     *
     * @param cluster
     * @param masterMap
     * @param messageMap
     * @param delayQueue
     */
    public void processDelayedMessages(Cluster cluster, IMap<String, String> masterMap, IMap<String, Message> messageMap, DelayQueue<Message> delayQueue) {
        Set<Member> clusterMembers = cluster.getMembers();
        Member localMember = cluster.getLocalMember();

        String voteClusterUuid = clusterMembersVote(clusterMembers);
        String localMemberUuid = localMember.getUuid().toString();

        if (localMemberUuid.equals(voteClusterUuid)) {
            masterMap.put(DelayQueueService.MASTER_NAME, localMember.getUuid().toString());

            for (String uuid : messageMap.keySet()) {
                Message message = messageMap.get(uuid);
                delayQueue.put(message);
            }
            exeProcessMessage();
        }else {
            isRun=false;
        }
    }

    private void exeProcessMessage(){
        CompletableFuture.runAsync(() -> {
            while (isRun) {
                sleep(50);
                try {
                    Message message = DelayQueueService.delayQueue.take();
                    cachedThreadPool.execute(() -> processMessage(message,  DelayQueueService.messageMap, DelayQueueService.delayQueue));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("执行异常：{}", e.getMessage());
                }
            }
        });
    }
    private static void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void processMessage(Message message, IMap<String, Message> messageMap, DelayQueue<Message> delayQueue) {
        try {
            HttpResponse httpResponse = HttpRequest.post(message.getUrl())
                    .body(message.getData())
                    .timeout(1000*10)
                    .execute();

            if (httpResponse.getStatus() == 200) {
                String body = httpResponse.body();
                if (!JSON.isValidObject(body)) {
                    throw new RuntimeException("body里面的不是json字符串");
                }
                JSONObject json = JSON.parseObject(body);
                if (json.getInteger("code") == 200) {
                    messageMap.remove(message.getUuid());
                    DelayQueueService.deadLetterMap.remove(message.getUuid());
                    log.info("执行成功！！ 对象：{}", message);
                } else {
                    throw new RuntimeException("code返回值不等于200");
                }
            } else {
                throw new RuntimeException("请求异常!! status:" + httpResponse.getStatus() + " body:" + httpResponse.body());
            }

        } catch (Exception e) {
            log.error("执行异常：{} 对象：{}", e.getMessage(), message);
            Integer retryNum = DelayQueueService.deadLetterMap.get(message.getUuid());
            retryNum = retryNum == null ? 1 : retryNum + 1;
            if (message.getRetryNum() - retryNum > 0) {
                message.setRetryNum(retryNum-1);
                message.setDelayTime(System.currentTimeMillis() +message.getRetryInterval());
                delayQueue.add(message);
                messageMap.put(message.getUuid(),message);
                DelayQueueService.deadLetterMap.put(message.getUuid(), retryNum);
            } else {
                messageMap.remove(message.getUuid());
            }
        }
    }
}
