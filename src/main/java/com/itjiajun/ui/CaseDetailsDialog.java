package com.itjiajun.ui;

import com.itjiajun.dao.TestCaseManager;
import com.itjiajun.domain.TestCase;
import com.itjiajun.service.CaseKeeperService;

import javax.swing.*;
import java.awt.*;

//展示详情窗口，当双击时触发该弹窗
public class CaseDetailsDialog extends JDialog {
    //引入dao
    TestCaseManager testCaseManager;

    //获取选择的用例id
    private int id;

    //基础输入框属性
    private JTextField caseNo;          //用例编号
    private JTextField caseTitle;           //用例标题
    private JTextField caseModule;          //用例所属模块
    private JTextField casePriority;            //用例优先级
    private JTextField executionStatus;          //执行状态

    //多行文本框属性
    private JTextArea preconditionArea;         //执行用例前置条件
    private JTextArea caseSteps;           //用例执行步骤
    private JTextArea caseExpected;            //用例预期结果

    //操作按钮
    private JButton exit;           //退出按钮，用于退出详情页

    public CaseDetailsDialog(JFrame jFrame, TestCaseManager testCaseManager, int caseid){
        super(jFrame,"用例详情",true);
        this.testCaseManager = testCaseManager;
        this.id = caseid;
        //整体大容器，纵向排列
        JPanel jPanel = new JPanel();
        //确定纵向排序
        jPanel.setLayout(new BoxLayout(jPanel,BoxLayout.Y_AXIS));
        //设置边距
        jPanel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        //设置页面大小以及出现位置
        setSize(620,450);
        setLocationRelativeTo(jFrame);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        //创建第一行容器
        JPanel row1 = new JPanel();
        //第一行元素
        caseNo = new JTextField(10);
        caseTitle = new JTextField(10);
        caseModule = new JTextField(10);
        JLabel caseNoLabel = new JLabel("用例编号");
        JLabel caseTitleLabel = new JLabel("用例标题");
        JLabel caseModuleLabel = new JLabel("用例所属模块");

        row1.add(caseNoLabel);
        row1.add(caseNo);
        row1.add(caseTitleLabel);
        row1.add(caseTitle);
        row1.add(caseModuleLabel);
        row1.add(caseModule);

        //创建第二行容器
        JPanel row2 = new JPanel();

        //第二行元素以及标签
        casePriority = new JTextField();
        executionStatus = new JTextField();
        JLabel priorityLabel = new JLabel("用例优先级");
        JLabel statusLabel = new JLabel("执行状态");

        row2.add(priorityLabel);
        row2.add(casePriority);

        //将两组内容隔开，更加美观
        row2.add(Box.createHorizontalStrut(30));

        row2.add(statusLabel);
        row2.add(executionStatus);

        //接下来的三个要素都是JTextArea，每一个都用两个JPanel类创建的row，一个放标签，一个放scroll，为了美观
        //第三行：前置条件标签
        JPanel row3 = new JPanel();
        JLabel preconditionLabel = new JLabel("用例执行前置条件");
        row3.add(preconditionLabel);
        //第四行：前置条件输入框
        JPanel row4 = new JPanel();
        preconditionArea = new JTextArea(5,40);
        preconditionArea.setEditable(true);
        JScrollPane preconditionScroll = new JScrollPane(preconditionArea);
        //强制让滚动条一直显示
        preconditionScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        //设置自动换行
        preconditionArea.setLineWrap(true);
        preconditionArea.setWrapStyleWord(true);
        row4.add(preconditionScroll);
        //第五行：用例执行步骤标签
        JPanel row5 = new JPanel();
        JLabel stepsLabel = new JLabel("用例执行步骤");
        row5.add(stepsLabel);
        //第六行：用例执行步骤输入框
        JPanel row6 = new JPanel();
        caseSteps = new JTextArea(5,40);
        caseSteps.setEditable(true);
        JScrollPane stepsScroll = new JScrollPane(caseSteps);
        //强制让滚动条一直显示
        stepsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        //设置自动换行
        caseSteps.setLineWrap(true);
        caseSteps.setWrapStyleWord(true);
        row6.add(stepsScroll);
        //第七行：用例预期结果标签
        JPanel row7 = new JPanel();
        JLabel expectLabel = new JLabel("用例预期结果");
        row7.add(expectLabel);
        //第八行：用例预期结果输入框
        JPanel row8 = new JPanel();
        caseExpected = new JTextArea(5,40);
        caseExpected.setEditable(true);
        JScrollPane expectScroll = new JScrollPane(caseExpected);
        //强制让滚动条一直显示
        expectScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        //设置自动换行
        caseExpected.setLineWrap(true);
        caseExpected.setWrapStyleWord(true);
        row8.add(expectScroll);

        JPanel row9 = new JPanel();
        exit = new JButton("退出");
        row9.add(exit);

        //给exit绑定关闭页面功能，用于退出用例详情页
        exit.addActionListener(e -> dispose());

        jPanel.add(row1);
        jPanel.add(row2);
        jPanel.add(row3);
        jPanel.add(row4);
        jPanel.add(row5);
        jPanel.add(row6);
        jPanel.add(row7);
        jPanel.add(row8);
        jPanel.add(row9);

        displayDetails();
        getContentPane().add(jPanel, BorderLayout.CENTER);
    }

    private void displayDetails(){
        TestCase testCase = testCaseManager.findCaseById(id);
        //获取详情数据并填入显示框内
        caseNo.setText(testCase.getCase_no());
        caseTitle.setText(testCase.getTitle());
        caseModule.setText(testCase.getModule());
        casePriority.setText(testCase.getPriority());
        executionStatus.setText(testCase.getStatus());
        preconditionArea.setText(testCase.getPrecondition());
        caseSteps.setText(testCase.getSteps());
        caseExpected.setText(testCase.getExpected());

        //此窗口为展示详情窗口，不需要编辑更改
        caseNo.setEditable(false);
        caseTitle.setEditable(false);
        caseModule.setEditable(false);
        casePriority.setEditable(false);
        executionStatus.setEditable(false);
        preconditionArea.setEditable(false);
        caseSteps.setEditable(false);
        caseExpected.setEditable(false);
    }
}

