package com.example.btproxy;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class MainActivity extends Activity {

    private static final int PORT = 5000;
    private TextView logView;
    private ServerSocket server;
    private volatile boolean running = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logView = new TextView(this);
        logView.setPadding(32, 64, 32, 32);
        logView.setTextSize(16);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(logView);
        setContentView(scroll);

        log("BT Proxy shuru hua.");
        log("Port " + PORT + " par PC ka intezar hai...");
        startServer();
    }

    private void startServer() {
        new Thread(() -> {
            try {
                server = new ServerSocket(PORT, 5, InetAddress.getByName("127.0.0.1"));
                while (running) {
                    Socket client = server.accept();
                    log("PC connect hua.");
                    handleClient(client);
                    log("PC disconnect hua.");
                }
            } catch (Exception e) {
                if (running) {
                    log("Error: " + e.getMessage());
                }
            }
        }).start();
    }

    private void handleClient(Socket client) {
        try (Socket c = client;
             BufferedReader in = new BufferedReader(new InputStreamReader(c.getInputStream()));
             PrintWriter out = new PrintWriter(c.getOutputStream(), true)) {
            String line;
            while ((line = in.readLine()) != null) {
                log("PC se aaya: " + line);
                if (line.equals("ping")) {
                    out.println("pong from phone");
                } else {
                    out.println("unknown command: " + line);
                }
            }
        } catch (Exception e) {
            log("Client error: " + e.getMessage());
        }
    }

    private void log(String msg) {
        runOnUiThread(() -> logView.append(msg + "\n"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        running = false;
        try {
            if (server != null) server.close();
        } catch (Exception ignored) {
        }
    }
}
