import java.io.*;
import java.nio.charset.*;

public class ConvertEncoding {
    public static void main(String[] args) throws Exception {
        String[] files = {
            "c:/work/JavaSanguosha/sanguosha20130613/sanguosha20130613/src/org/wangfuyuan/sgs/gui/family/Panel_FamilyMain.java",
            "c:/work/JavaSanguosha/sanguosha20130613/sanguosha20130613/src/org/wangfuyuan/sgs/gui/select/Panel_Select.java",
            "c:/work/JavaSanguosha/sanguosha20130613/sanguosha20130613/src/org/wangfuyuan/sgs/family/FamilyRole.java",
            "c:/work/JavaSanguosha/sanguosha20130613/sanguosha20130613/src/org/wangfuyuan/sgs/family/ChatMessage.java",
            "c:/work/JavaSanguosha/sanguosha20130613/sanguosha20130613/src/org/wangfuyuan/sgs/family/Family.java",
            "c:/work/JavaSanguosha/sanguosha20130613/sanguosha20130613/src/org/wangfuyuan/sgs/family/FamilyBattle.java",
            "c:/work/JavaSanguosha/sanguosha20130613/sanguosha20130613/src/sanguosha20130613/src/org/wangfuyuan/sgs/Main.java"
        };

        for (String file : files) {
            File f = new File(file);
            if (f.exists()) {
                System.out.println("Checking: " + file);
                String content = readFile(file, StandardCharsets.UTF_8);
                if (content.contains("族长") || content.contains("家族")) {
                    System.out.println("  UTF-8 OK, converting to GBK...");
                    writeFile(file, content, Charset.forName("GBK"));
                } else {
                    System.out.println("  Trying GBK...");
                    content = readFile(file, Charset.forName("GBK"));
                    if (content.contains("族长") || content.contains("家族")) {
                        System.out.println("  GBK OK");
                    } else {
                        System.out.println("  WARNING: Chinese not found!");
                    }
                }
            } else {
                System.out.println("File not found: " + file);
            }
        }
    }

    private static String readFile(String path, Charset charset) throws Exception {
        byte[] bytes = java.nio.file.Files.readAllBytes(new File(path).toPath());
        return new String(bytes, charset);
    }

    private static void writeFile(String path, String content, Charset charset) throws Exception {
        java.nio.file.Files.write(new File(path).toPath(), content.getBytes(charset));
    }
}
