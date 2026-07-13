package org.example;

import java.util.LinkedList;
import java.util.Queue;

public class CachedThreadPoolExecutor extends CustomExecutors{
    private class Workers{
        Thread t;
//        boolean isFree;
        final Object workerLock = new Object();
        Runnable task;

        Workers(){
            this.task = null;
//            this.isFree = true;
            this.t = new Thread(()->{
                while(true){
                    synchronized (workerLock) {
                        while (this.task == null) {
                            try {
                                workerLock.wait(2000);
                                if (task == null){
                                    synchronized (qLock){
                                        noOfWorkers--;
                                    }
                                    return;
                                }
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
                        this.task.run();
//                        System.out.println("Executed by " + Thread.currentThread().getName());
                        synchronized (shutdownLock){
                            if(shutdown) return;
                        }
                        synchronized (workerLock){
                            this.task = null;
                        }
                        synchronized (qLock){
                            idleWorkers.offer(this);
                            qLock.notify();
                        }

                }
            });
            t.start();
        }
        public void exec(Runnable task){
            synchronized (workerLock){
                this.task = task;
                workerLock.notify();
            }
        }
    }
    private int noOfWorkers;
    Queue<Workers> idleWorkers;
    private int maxWorkers;
    private final Object qLock = new Object();
    private boolean shutdown;
    private final Object shutdownLock = new Object();
    CachedThreadPoolExecutor(){
        this.noOfWorkers =0;
        this.maxWorkers = Runtime.getRuntime().availableProcessors()-2;
        this.idleWorkers = new LinkedList<>();
        this.shutdown = false;
    }
    public void execute(Runnable task){
        Workers w;

        synchronized (qLock){
            if(idleWorkers.isEmpty() && noOfWorkers<maxWorkers){
                w = new Workers();
                noOfWorkers++;
            }
            else{
                while(idleWorkers.isEmpty()){
                    try{
                        qLock.wait();
                    }
                    catch(InterruptedException e){
                        throw new RuntimeException(e);
                    }

                }
                w = idleWorkers.poll();
            }

        }
        w.exec(task);
    }

    public void shutdown(){
        synchronized (shutdownLock){
            this.shutdown =true;
        }

    }
}
