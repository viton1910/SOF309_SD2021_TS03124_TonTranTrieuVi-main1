package com.demo.selenium.base;

import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.ProductServlet;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.Servlet;
import org.apache.catalina.Context;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;

import java.io.File;
import java.nio.file.Files;

/**
 * Tomcat nhung chay TRONG CUNG JVM voi test, tren mot cong tu chon (khong dung 8080).
 * Ly do: servlet dung chung DataStore voi test nen test co the goi DataStore.reset()
 * truoc moi TC (dung quy uoc trong docs/testcase.md) va khong xung dot voi server dang chiem cong 8080.
 * Servlet duoc dang ky truc tiep (khong quet annotation) de dung chung lop da nap cua test.
 */
public final class EmbeddedServer {

    private static Tomcat tomcat;
    private static int port;

    private EmbeddedServer() {
    }

    public static synchronized void start() throws Exception {
        if (tomcat != null) {
            return;
        }
        Tomcat server = new Tomcat();
        server.setBaseDir(Files.createTempDirectory("selenium-tomcat").toString());
        server.setPort(0); // cong ngau nhien con trong
        server.getConnector();

        Context ctx = server.addWebapp("", new File("src/main/webapp").getAbsolutePath());
        ((StandardContext) ctx).setParentClassLoader(EmbeddedServer.class.getClassLoader());

        register(server, ctx, "login", new LoginServlet(), "/login");
        register(server, ctx, "register", new RegisterServlet(), "/register");
        register(server, ctx, "products", new ProductServlet(), "/products");
        register(server, ctx, "logout", new LogoutServlet(), "/logout");

        server.start();
        port = server.getConnector().getLocalPort();
        tomcat = server;

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.stop();
                server.destroy();
            } catch (Exception ignored) {
                // dang tat JVM
            }
        }));
    }

    private static void register(Tomcat server, Context ctx, String name, Servlet servlet, String pattern) {
        Tomcat.addServlet(ctx, name, servlet);
        ctx.addServletMappingDecoded(pattern, name);
    }

    public static String baseUrl() {
        return "http://localhost:" + port;
    }
}
