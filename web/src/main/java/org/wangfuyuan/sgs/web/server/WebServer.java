package org.wangfuyuan.sgs.web.server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

import org.wangfuyuan.sgs.web.api.GameAPI;

public class WebServer {
    private static final int PORT = 8080;
    private static final String STATIC_DIR = "web/src/main/resources/static";
    private HttpServer server;

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", new StaticFileHandler());
        server.createContext("/api", new ApiHandler());

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("三国杀Web服务器已启动: http://localhost:" + PORT);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();

            if (path.equals("/") || path.equals("")) {
                path = "/index.html";
            }

            File file = new File(STATIC_DIR + path);

            if (!file.exists() || file.isDirectory()) {
                String response = "404 - 页面未找到";
                exchange.sendResponseHeaders(404, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            String contentType = getContentType(path);
            exchange.getResponseHeaders().set("Content-Type", contentType);

            exchange.sendResponseHeaders(200, file.length());
            OutputStream os = exchange.getResponseBody();
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[1024];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                os.write(buffer, 0, len);
            }
            fis.close();
            os.close();
        }

        private String getContentType(String path) {
            if (path.endsWith(".html"))
                return "text/html; charset=UTF-8";
            if (path.endsWith(".css"))
                return "text/css; charset=UTF-8";
            if (path.endsWith(".js"))
                return "application/javascript; charset=UTF-8";
            if (path.endsWith(".png"))
                return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg"))
                return "image/jpeg";
            if (path.endsWith(".gif"))
                return "image/gif";
            return "application/octet-stream";
        }
    }

    class ApiHandler implements HttpHandler {
        private GameAPI gameAPI = new GameAPI();

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equals(method)) {
                exchange.sendResponseHeaders(200, -1);
                return;
            }

            String response = gameAPI.handleRequest(method, path, exchange);

            byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, responseBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(responseBytes);
            os.close();
        }
    }

    public static void main(String[] args) {
        try {
            WebServer server = new WebServer();
            server.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("正在关闭服务器...");
                server.stop();
            }));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
