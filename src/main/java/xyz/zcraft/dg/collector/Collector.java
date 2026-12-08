package xyz.zcraft.dg.collector;

import xyz.zcraft.dg.controller.ControllerClient;
import xyz.zcraft.dg.controller.data.Operation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Collector {
    static void main() throws Exception {
        try (var client = new ControllerClient(Path.of("controller.properties"));
             var input = new Scanner(System.in)) {
            System.out.println("输入 damage 3.5 或 death，每行提交一个事件。输入 quit 退出。");
            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                if (line.equals("quit")) break;
                List<Operation> operations;
                try {
                    operations = MinecraftCommands.parse(line, client.channel(), client.intensities());
                } catch (IllegalArgumentException ex) {
                    System.err.println("用法：damage <非负数> 或 death");
                    continue;
                }
                try {
                    client.send(operations).ifPresent(response ->
                            System.out.println(response.statusCode() + " " + new String(response.body(), StandardCharsets.UTF_8)));
                } catch (IOException ex) {
                    System.err.println("上报失败：" + ex);
                }
            }
        }
    }
}
