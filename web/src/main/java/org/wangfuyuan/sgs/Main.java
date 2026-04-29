package org.wangfuyuan.sgs;

import org.wangfuyuan.sgs.web.server.WebServer;

import java.io.IOException;

public class Main {
    public static String version = "1.0.0";
    public static boolean isFinished = false;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("      三国杀 Web版 v" + version);
        System.out.println("========================================");
        System.out.println();
        
        try {
            WebServer server = new WebServer();
            server.start();
            
            System.out.println();
            System.out.println("请在浏览器中访问: http://localhost:8080");
            System.out.println();
            System.out.println("按 Ctrl+C 停止服务器");
            
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println();
                System.out.println("正在关闭服务器...");
                server.stop();
                System.out.println("服务器已关闭");
            }));

        } catch (IOException e) {
            System.err.println("启动服务器失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
