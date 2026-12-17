package com.itjiajun.ui;

import com.itjiajun.dao.ExecutionManager;
import com.itjiajun.domain.Execution;

import javax.swing.*;
import java.awt.*;

public class ExecutionDetailsDialog extends JDialog{
    private ExecutionManager executionManager;          //查找execution
    private int id;         //执行记录execution的id
    private String caseTitle;           //获取用例标题用于展示

    private JTextField caseId;          //用例id
    private JTextField result;           //执行结果
    private JTextArea remark;           //执行备注

    private JButton exit;         //退出按钮

    private Execution execution;            //选中的执行记录

    public ExecutionDetailsDialog(JDialog jDialog, ExecutionManager executionManager,int id,String caseTitle) {
        super(jDialog, "执行记录详情", true);
        this.id = id;
        this.executionManager = executionManager;
        this.caseTitle = caseTitle;

        //第一行：显示用例的id，以及执行的结果
        caseId = new JTextField();
        result = new JTextField();

        remark = new JTextArea(3, 40);           //让用户选择是否修改用例执行的备注
        JScrollPane remarkScrollPane = new JScrollPane(remark);
        //强制让滚动条一直显示
        remarkScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        //设置自动换行
        remark.setLineWrap(true);
        remark.setWrapStyleWord(true);

        execution = executionManager.findExecutionByExecutionId(id);
        if (execution == null) {
            JOptionPane.showMessageDialog(this, "执行记录获取失败", "提示", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        caseId.setText(Integer.toString(execution.getCase_id()));
        remark.setText(execution.getRemark());
        result.setText(execution.getResult());

        caseId.setEditable(false);
        caseId.setFocusable(false);
        remark.setEditable(false);
        result.setEditable(false);

        setTitle("执行记录 “" + id + " | " + caseTitle + "” 详情---" + execution.getExecuted_at());

        //整体大容器，纵向排列
        JPanel jPanel = new JPanel();
        //确定纵向排序
        jPanel.setLayout(new BoxLayout(jPanel, BoxLayout.Y_AXIS));
        //设置边距
        jPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        //设置页面大小以及出现位置
        setSize(420, 250);
        setLocationRelativeTo(jDialog);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        //第一行结果展示
        JPanel row1 = new JPanel();
        JLabel caseNoLabel = new JLabel("用例ID");
        row1.add(caseNoLabel);
        row1.add(caseId);
        row1.add(Box.createHorizontalStrut(10));
        JLabel resultLabel = new JLabel("执行结果");
        row1.add(resultLabel);
        row1.add(result);

        //第二行：展示备注标签
        JPanel row2 = new JPanel();
        JLabel remarkLabel = new JLabel("用例执行备注：");
        row2.add(remarkLabel);

        //第三行：备注展示框
        JPanel row3 = new JPanel();
        row3.add(remark);

        //第四行：按钮
        JPanel row4 = new JPanel();
        exit = new JButton("退出");
        row4.add(exit);

        exit.addActionListener(e -> dispose());

        jPanel.add(row1);
        jPanel.add(row2);
        jPanel.add(row3);
        jPanel.add(row4);

        getContentPane().add(jPanel, BorderLayout.CENTER);
    }
}
