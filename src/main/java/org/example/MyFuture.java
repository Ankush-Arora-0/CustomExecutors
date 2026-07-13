package org.example;

public class MyFuture <T>{
    public boolean isDone;
    public T result;
    public final Object lock = new Object();

    public MyFuture(){
        this.isDone = false;
        this.result = null;
    }
    public void setResult(T res){
        synchronized (lock){
            this.isDone = true;
            this.result = res;
            lock.notifyAll();
        }
    }
    public T get(){
        synchronized (lock){
            while(!isDone){
                try {
                    lock.wait();
                }
                catch (InterruptedException e){
                    e.printStackTrace();
                }
            }
            return this.result;
        }
    }
}
