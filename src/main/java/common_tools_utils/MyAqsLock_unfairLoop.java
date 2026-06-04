package common_tools_utils;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.AbstractQueuedSynchronizer;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

public class MyAqsLock_unfairLoop implements Lock {

    private static class Sync extends AbstractQueuedSynchronizer {
        protected boolean tryAcquire(int arg){
            //尝试获取锁
            if(getExclusiveOwnerThread()==Thread.currentThread()){
                //持有锁的是当前的线程
                setState(getState()+1);
                return true;
            }
            //state==0代表没人占用，能设置为1，代表抢占成功
            //如果需要改成公平的锁，直接在这里判断队列，即可，上面那个获取的是重入，无关。
            if(compareAndSetState(0,1)){
                setExclusiveOwnerThread(Thread.currentThread());
                return true;
            }
            return false;
        }
        protected boolean tryRelease(int arg){
            if(getExclusiveOwnerThread()!=Thread.currentThread()){
                throw new IllegalMonitorStateException();
            }
            int state=getState()-arg;
            boolean free=false;
            if(state==0){
                setExclusiveOwnerThread(null);
                free=true;
            }
            setState(state);
            return free;
        }
        //共享模式的获取资源
        protected int tryAcquireShared(int arg){
            for(;;){
                int current=getState();
                int result=current-arg;
                //这里小于0就不设置资源了，证明本次获取失败，或者设置成功。
                //直接返回result这个数字，是为了更多的操作性。
                if(result<0 || compareAndSetState(current,result)){
                    return result;
                }
            }
        }

        protected boolean tryReleaseShared(int arg){
            for(;;){
                int current=getState();
                int next=current+arg;
                if(next < current){
                    //防止溢出变负数

                }
                if(compareAndSetState(current,next)){
                    return true;//释放完毕
                }
            }
        }
        @Override
        protected boolean isHeldExclusively() {
            return getExclusiveOwnerThread() == Thread.currentThread();
        }

        Condition newCondition() {
            return new ConditionObject();
        }
    }
    private final Sync sync=new Sync();
    @Override
    public void lock() {
        sync.acquire(1);
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {
        sync.acquireInterruptibly(1);
    }

    @Override
    public boolean tryLock() {
        return sync.tryAcquire(1);
    }

    @Override
    public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
        return sync.tryAcquireNanos(1, unit.toNanos(time));
    }

    @Override
    public void unlock() {
        sync.release(1);
    }

    @Override
    public Condition newCondition() {
        return sync.newCondition();
    }
}
