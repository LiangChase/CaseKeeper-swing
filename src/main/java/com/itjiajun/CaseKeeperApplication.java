package com.itjiajun;

import com.itjiajun.ui.CaseDialog;
import com.itjiajun.ui.MainFrame;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;

@SpringBootApplication
public class CaseKeeperApplication {

    public static void main(String[] args) {
        //关闭无头模式，使得swing界面可以加载出来
        System.setProperty("java.awt.headless","false");
        //启动spring
        ConfigurableApplicationContext ctx = SpringApplication.run(CaseKeeperApplication.class,args);

        //从spring容器中拿出MainFrame界面，否则如果new出来，不在spring管控之下，dao接口的实现对象无法导入
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = ctx.getBean(MainFrame.class);
            mainFrame.setVisible(true);
        });
    }

}
