package common_tools_utils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SnowflakeIdGenerator {
    //TODO：一个生产可用的简单全局ID生成器，基于雪花算法。

    //起始的时间戳
    private static final long Epoch=1735689600000L;

    //机器ID和序列号的最大占用位数，前者为了校验机器是否有效，后者用于校验本毫秒内的生产是否到达上线了
    private static final int WORKER_BITS=10;
    private static final int SEQUENCE_BITS=12;

    //直接通过位运算得到最大值
    //左移对应的位数，相当于x2x2
    private static final long MAX_WORKER_ID = (1 << WORKER_BITS) - 1;   // 0~1023
    private static final long MAX_SEQUENCE  = (1 << SEQUENCE_BITS) - 1; // 0~4095

    private long workerId=0;          // 当前机器ID（0~1023）
    private long lastTimestamp = -1L;      // 上一次生成ID的时间戳
    private long sequence = 0L;

    /*
     * 构造方法
     * @param workerId 机器ID，分布式环境下保证每台实例不同即可
     */
    public SnowflakeIdGenerator(long workerId) {
        //判断机器id是否正确。
        if (workerId < 0 || workerId > MAX_WORKER_ID) {
            throw new IllegalArgumentException("workerId 必须在 0~1023 之间");
        }
        this.workerId = workerId;
    }
    public synchronized long nextId(){
        long currentTimeStamp=timeGet();
        if(currentTimeStamp<lastTimestamp){
            //如果当前时间，小于上一次生产id的时间，代表发生了时钟回拨，我们拒绝生成。
            log.error("发生了时钟回拨，拒绝生成");
        }
        if(currentTimeStamp==lastTimestamp){
            //同一秒内的序列号生成
            //循环生成，保证sequence+1一定位于max的范围之内
            sequence=(sequence+1) & MAX_SEQUENCE;
            //所以如果等于0了，证明达到了最大，等待
            if (sequence == 0) {
                currentTimeStamp=waitNextMillis(lastTimestamp);
            }
        }else{
            //假设到了新的一毫秒，我们重置序列号
            sequence=0L;
        }
        //更新参数
        lastTimestamp = currentTimeStamp;
        //拼接返回，没有什么特殊的，就是放到对应的位置上就可以了，时间戳偏移22
        return ((currentTimeStamp-Epoch)<<(WORKER_BITS+SEQUENCE_BITS)) | (workerId<<WORKER_BITS) | sequence;
    }

    /*
     * 等待到下一毫秒
     */
    private long waitNextMillis(long lastTimestamp) {
        long timestamp = timeGet();//获取当前的时间
        while (timestamp <= lastTimestamp) {//假设当前时间还跟上一次在统一毫秒甚至小于，我们就继续等待。
            timestamp = timeGet();//一直等待
        }
        //return即可
        return timestamp;
    }

    /*
     * 获取当前时间戳（毫秒）
     */
    private long timeGet() {
        return System.currentTimeMillis();
    }
}
