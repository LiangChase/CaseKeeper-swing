package com.itjiajun.ui;

import com.itjiajun.dao.TestCaseManager;
import com.itjiajun.domain.TestCase;

import javax.swing.*;
import java.awt.*;

public class CaseEditDialog extends JDialog{
    //引入dao，编写增加用例函数
    TestCaseManager testCaseManager;

    private int id;         //用于接受并定位要修改的用例
    //基础输入框属性
    private JTextField caseNo;          //用例编号
    private JTextField caseTitle;           //用例标题
    private JTextField caseModule;          //用例所属模块

    //下拉选择框属性
    private JComboBox<String> casePriority;            //用例优先级：高/中/低
    private JComboBox<String> executionStatus;          //执行状态

    //多行文本框属性
    private JTextArea preconditionArea;         //执行用例前置条件
    private JTextArea caseSteps;           //用例执行步骤
    private JTextArea caseExpected;            //用例预期结果

    //操作按钮
    private JButton save;           //保存用例修改
    private JButton cancel;         //取消修改用例

    public CaseEditDialog(JFrame jFrame, TestCaseManager testCaseManager,int id){
        super(jFrame,"用例修改操作界面",true);
        this.testCaseManager = testCaseManager;
        this.id = id;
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
        //创建下拉框选项数组
        String[] priorities = {"高","中","低"};
        String[] status = {"未执行","通过","未通过"};

        //第二行元素以及标签
        casePriority = new JComboBox<String>(priorities);
        executionStatus = new JComboBox<String>(status);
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

        //创建“确认”和“取消”按钮
        JPanel row9 = new JPanel();
        save = new JButton("确认");
        cancel = new JButton("取消");
        row9.add(save);
        row9.add(cancel);

        //给删除键添加关闭界面的功能，取消意味着添加取消，那添加用例功能界面也可以关闭了
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> updateCase());

        //给输入框填入用例原本的信息
        TestCase testCase = testCaseManager.findCaseById(id);
        if (testCase == null){
            JOptionPane.showMessageDialog(this,"用例获取失败","提示",JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }
        caseNo.setText(testCase.getCase_no());
        caseTitle.setText(testCase.getTitle());
        caseModule.setText(testCase.getModule());
        casePriority.setSelectedItem(testCase.getPriority());
        executionStatus.setSelectedItem(testCase.getStatus());
        preconditionArea.setText(testCase.getPrecondition());
        caseSteps.setText(testCase.getSteps());
        caseExpected.setText(testCase.getExpected());

        jPanel.add(row1);
        jPanel.add(row2);
        jPanel.add(row3);
        jPanel.add(row4);
        jPanel.add(row5);
        jPanel.add(row6);
        jPanel.add(row7);
        jPanel.add(row8);
        jPanel.add(row9);

        getContentPane().add(jPanel, BorderLayout.CENTER);
    }

    private void updateCase(){
        //提取输入或选择的内容
        String no = caseNo.getText().trim();
        String title = caseTitle.getText().trim();
        String module = caseModule.getText().trim();
        String priority = (String)casePriority.getSelectedItem();
        String status = (String)executionStatus.getSelectedItem();
        String precondition = preconditionArea.getText().trim();
        String steps = caseSteps.getText().trim();
        String expected = caseExpected.getText().trim();

        //case_no和title是一个用例的门面，必要有值，所以这里要进行校验和拦截
        if(no == null||no.isBlank()||title == null||title.isBlank()){
            //出现修改成空字符串的情况下，要拦截并警告
            JOptionPane.showMessageDialog(this,"用例和编号不能为空！","提示",JOptionPane.WARNING_MESSAGE);
            return;
        }

        //提交修改
        try {
            testCaseManager.updateCase(id, no, title, module, priority, precondition, steps, expected,status);
            JOptionPane.showMessageDialog(this,"用例修改成功","提示",JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }catch (Exception e){
            JOptionPane.showMessageDialog(this,"用例修改失败：" + e.getMessage(),"提示",JOptionPane.WARNING_MESSAGE);
        }
    }
}
