package com.itjiajun.ui;

import com.itjiajun.dao.UserManager;
import com.itjiajun.domain.User;

import javax.swing.*;
import java.awt.*;

import static com.itjiajun.tool.PasswordTool.createUserSalt;
import static com.itjiajun.tool.PasswordTool.encrypt;

public class RegisterDialog extends JDialog {
    private UserManager userManager;            //操作用户数据的dao
    //个人信息
    private JTextField username;            //注册用户名
    private JPasswordField password;            //注册密码

    //按钮
    private JButton confirm;            //确认按钮，绑定注册方法
    private JButton cancel;         //取消按钮，绑定关闭窗口方法

    public RegisterDialog(JFrame jFrame, UserManager userManager){
        super(jFrame,"注册界面",true);
        this.userManager = userManager;

        //整体大容器，纵向排列
        JPanel jPanel = new JPanel();
        //确定纵向排序
        jPanel.setLayout(new BoxLayout(jPanel,BoxLayout.Y_AXIS));
        //设置边距
        jPanel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        //设置页面大小以及出现位置
        setSize(380,200);
        setLocationRelativeTo(jFrame);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        //第一行：用户名输入
        JPanel row1 = new JPanel();
        JLabel usernameLabel = new JLabel("用户名:",SwingConstants.RIGHT);
        username = new JTextField(20);
        usernameLabel.setPreferredSize(new Dimension(60,25));
        row1.add(usernameLabel);
        row1.add(username);

        //第二行：密码输入
        JPanel row2 = new JPanel();
        JLabel passwordLabel = new JLabel("密 码:",SwingConstants.RIGHT);
        password = new JPasswordField(20);
        passwordLabel.setPreferredSize(new Dimension(60,25));
        row2.add(passwordLabel);
        row2.add(password);

        //第三行：按钮加入
        JPanel row3 = new JPanel();
        cancel = new JButton("取消");
        confirm = new JButton("确认");
        row3.add(cancel);
        row3.add(confirm);
        //按钮绑定方法
        cancel.addActionListener(e -> dispose());
        confirm.addActionListener(e -> registerUser());

        //将三行加入到大容器中
        jPanel.add(row1);
        jPanel.add(row2);
        jPanel.add(row3);

        getContentPane().add(jPanel, BorderLayout.CENTER);
    }

    private void registerUser(){
        String registerUsername = username.getText().trim();
        String registerPassword = new String(password.getPassword());
        String salt = createUserSalt();         //生成专属盐

        if (registerUsername == null || registerUsername.trim().isEmpty() || registerPassword == null || registerPassword.trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"用户注册失败：用户名和密码不能为空","提示",JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            User user = userManager.selectUserByUsername(registerUsername);
            if (user != null ){
                JOptionPane.showMessageDialog(this,"用户注册失败：该用户已存在","提示",JOptionPane.WARNING_MESSAGE);
                return;
            }
            registerPassword = encrypt(registerPassword,salt);
            int line = userManager.createUser(registerUsername, registerPassword, salt);
            if (line == 1){
                JOptionPane.showMessageDialog(this,"用户“" + registerUsername + "”注册成功","提示",JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
            else {
                JOptionPane.showMessageDialog(this,"用户注册失败","提示",JOptionPane.WARNING_MESSAGE);
            }
        }
        catch (RuntimeException e){
            if (e.getMessage().contains("密码加密失败")){
                JOptionPane.showMessageDialog(this,"用户注册失败：密码加密失败","提示",JOptionPane.WARNING_MESSAGE);
            }
            else {
                JOptionPane.showMessageDialog(this,"用户注册失败：" + e.getMessage(),"提示",JOptionPane.WARNING_MESSAGE);
            }
        }
        catch (Exception e){
            JOptionPane.showMessageDialog(this,"用户注册失败：" + e.getMessage(),"提示",JOptionPane.WARNING_MESSAGE);
        }
    }
}
