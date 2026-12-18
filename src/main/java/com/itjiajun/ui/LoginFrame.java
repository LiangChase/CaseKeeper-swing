package com.itjiajun.ui;

import com.itjiajun.dao.UserManager;
import com.itjiajun.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;

import java.awt.*;

import static com.itjiajun.tool.PasswordTool.encrypt;

@Component
//登录界面，只有登录成功了才能进入业务板块
public class LoginFrame extends JFrame {
    @Autowired
    private UserManager userManager;            //操作用户数据dao，用于登录与注册

    private JTextField username;            //用户名输入框
    private JPasswordField password;            //密码输入框
    private JButton login;          //登录按钮
    private JButton register;           //注册按钮

    @Autowired
    private MainFrame mainFrame;            //系统业务主界面，登录成功后进入

    public LoginFrame(){
        //整体大容器，纵向排列
        JPanel jPanel = new JPanel();
        //确定纵向排序
        jPanel.setLayout(new BoxLayout(jPanel,BoxLayout.Y_AXIS));
        //设置边距
        jPanel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        //设置页面大小
        setSize(450,250);
        //设置打开位置在中间
        setLocationRelativeTo(null);
        //设置标题
        setTitle("登录页面");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        //第一行：登录输入框
        JPanel row1 = new JPanel();
        JLabel usernameLabel = new JLabel("用户名:",SwingConstants.RIGHT);
        usernameLabel.setPreferredSize(new Dimension(60,25));
        username = new JTextField(20);
        row1.add(usernameLabel);
        row1.add(username);
        row1.setMaximumSize(new Dimension(320, 10000));            //控制高度空间，优化前端表现

        //第二行：密码输入框
        JPanel row2 = new JPanel();
        JLabel passwordLabel = new JLabel("密  码:",SwingConstants.RIGHT);
        passwordLabel.setPreferredSize(new Dimension(60,25));
        password = new JPasswordField(20);
        row2.add(passwordLabel);
        row2.add(password);
        row2.setMaximumSize(new Dimension(320, 10000));            //控制高度空间，优化前端表现

        //第三行：登录/注册按钮
        JPanel row3 = new JPanel();
        register = new JButton("注册");
        login = new JButton("登录");
        register.addActionListener(e -> registerFunction());
        login.addActionListener(e -> loginFunction());
        row3.add(register);
        row3.add(login);

        jPanel.add(row1);
        jPanel.add(row2);
        jPanel.add(row3);

        password.addActionListener(e -> loginFunction());           //使得密码输入之后回车就可以登录

        getContentPane().add(jPanel, BorderLayout.CENTER);
    }
    //登录功能方法
    private void loginFunction(){
        String loginUsername = username.getText().trim();
        String loginPassword = new String(password.getPassword());
        User user = userManager.selectUserByUsername(loginUsername);
        if (user == null){
            JOptionPane.showMessageDialog(this,"用户不存在，请注册","提示",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String salt = user.getSalt();
        String verifyPassword = encrypt(loginPassword,salt);
        //确认用户存在后，比较密码是否正确，正确就登入并进入系统，否则停留在登录界面
        if (verifyPassword.equals(user.getPassword())){
            JOptionPane.showMessageDialog(this,"用户“" + loginUsername + "”登录成功","提示",JOptionPane.INFORMATION_MESSAGE);
            this.dispose();
            mainFrame.setVisible(true);
        }
        else {
            JOptionPane.showMessageDialog(this,"密码错误，请输入正确密码","提示",JOptionPane.WARNING_MESSAGE);
        }
    }

    //注册功能方法
    private void registerFunction(){
        RegisterDialog registerDialog = new RegisterDialog(this,userManager);
        registerDialog.setVisible(true);
    }
}
