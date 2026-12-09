package com.itjiajun.ui;

import com.itjiajun.dao.TestCaseManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
public class MainFrame extends JFrame{
    //映入测试用例dao操作方法，给用例添加界面提供sql数据库操作通道
    @Autowired
    TestCaseManager testCaseManager;

    private JToolBar tools;         //工具栏
    private JButton add_Case;           //增加用例按钮
    private JButton update_Case;            //修改用例按钮
    private JButton sub_Case;           //减少用例按钮
    private JButton execute;            //执行按钮（人工手动执行，后选择通过或未通过，未点击时，用例状态为“未执行”）

    private JTable showCases;           //用例展示表格

    private JLabel statusBar;           //状态栏，显示当前有多少个用例了

    public MainFrame(){
        //基本大框架设定
        setTitle("测试用例管理工具");           //设置标题
        setSize(920,650);           //设计尺寸
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);                //设置打开位置在中间

        tools = new JToolBar("工具栏");
        add_Case = new JButton("添加用例");
        update_Case = new JButton("更新用例");
        sub_Case = new JButton("删除用例");
        execute = new JButton("执行用例");
        tools.add(add_Case);
        tools.add(update_Case);
        tools.add(sub_Case);
        tools.add(execute);

        getContentPane().add(tools, BorderLayout.NORTH);

        add_Case.addActionListener(e ->  add_panel());
    }


    //添加用例界面函数，绑定添加用例按钮，点击后触发CaseDialog用例添加操作界面
    private void add_panel(){
        CaseDialog caseDialog = new CaseDialog(this,testCaseManager);
        caseDialog.setVisible(true);
    }
}
