package org.server.core;

import org.main.core.ICommunicationComponent;
import org.server.core.communucation.CommunicateRunnable;
import org.server.core.communucation.status.imp.UnauthorizeStatus;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;

import static org.server.resource.ConfigurationFields.*;


public final class ServerMain implements ICommunicationComponent {

    private static final ExecutorService ES = Executors.newFixedThreadPool(POOL_SIZE);
    private static final AtomicInteger SOCKET_COUNT = new AtomicInteger(0);
    private static final int LOG_INTERVAL_MILLISECOND = 1000 * 60 * 30;
    private static final ConcurrentHashMap<String, CommunicateRunnable> activeUsers = new ConcurrentHashMap<>();
    private ServerSocket serverSocket;

    public static void incSocketCount() {
        SOCKET_COUNT.incrementAndGet();

    }

    public static void decSocketCount() {
        SOCKET_COUNT.decrementAndGet();
    }

    public static int nowTotleConnection() {
        return SOCKET_COUNT.get();

    }

    public static void addActiveUser(String userName, CommunicateRunnable runnable) {
        activeUsers.put(userName, runnable);
    }

    public static void removeActiveUser(String userName) {
        activeUsers.remove(userName);
    }

    public static CommunicateRunnable getActiveUsers(String name) {
        return activeUsers.get(name);
    }

    public static int activeUserCount() {
        return activeUsers.size();
    }

    @Override
    public void init() throws IOException {
        serverSocket = new ServerSocket(SERVER_PORT);
        serverSocket.setSoTimeout(SO_TIME_OUT);
        ES.execute(() -> {
            while (true) {
                try {
                    logServer();
                    Thread.sleep(LOG_INTERVAL_MILLISECOND);
                } catch (InterruptedException e) {
                    continue;
                }
            }
        });
    }

    @Override
    public void mainProcess() throws IOException {
        while (true) {
            Socket accept = serverSocket.accept();
            CommunicateRunnable con = new CommunicateRunnable(accept);
            con.setStatus(new UnauthorizeStatus());
            ES.execute(con);

        }

    }

    private void logServer() {
        if (ES instanceof ThreadPoolExecutor tpe) {
            int poolSize = tpe.getPoolSize();          // 線程池大小
            int activeCount = tpe.getActiveCount();    // 活躍執行緒數量
            long completedTasks = tpe.getCompletedTaskCount(); // 已完成任務數量
            long taskCount = tpe.getTaskCount();       // 任務總數量（已完成 + 未完成）

            System.out.println("ThreadPool Size: " + poolSize);
            System.out.println("Active Threads: " + activeCount);
            System.out.println("Completed Tasks: " + completedTasks);
            System.out.println("Total Tasks: " + taskCount);
        } else {
            System.out.println("ExecutorService is not a ThreadPoolExecutor, cannot log details.");
        }
    }

    @Override
    public void destroy() throws IOException {
        if (serverSocket != null)
            serverSocket.close();
    }

}
