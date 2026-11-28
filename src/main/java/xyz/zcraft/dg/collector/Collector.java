package xyz.zcraft.dg.collector;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Scanner;

public class Collector {
    static void main(String[] args) throws Exception {
        var config = new Properties();
        try (var reader = Files.newBufferedReader(Path.of("config.properties"))) {
            config.load(reader);
        }
        var url = URI.create(config.getProperty("controller.url", ""));
        try (var client = new ControllerClient(url, config.getProperty("controller.token", ""));
             var input = new Scanner(System.in)) {
            System.out.println("输入 damage 3.5 或 death，每行提交一个事件。输入 quit 退出。");
            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                if (line.equals("quit")) break;
                Event<?> event;
                try {
                    event = MinecraftCommands.parse(line);
                } catch (IllegalArgumentException ex) {
                    System.err.println("用法：damage <非负数> 或 death");
                    continue;
                }
                try {
                    var response = client.send(event);
                    System.out.println(response.statusCode() + " " + response.body());
                } catch (IOException ex) {
                    System.err.println("上报失败：" + ex);
                }
            }
        }
    }
}
