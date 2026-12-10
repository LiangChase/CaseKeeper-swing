package com.itjiajun.ui;

import com.itjiajun.dao.ExecutionManager;
import com.itjiajun.domain.Execution;
import com.itjiajun.service.CaseKeeperService;

import javax.swing.*;
import java.awt.*;

public class ExecutionEditDialog extends JDialog{
    private ExecutionManager executionManager;          //查找并修改execution
    private CaseKeeperService caseKeeperService;        //包装方法，形成业务方法，保证多个操作要么同时成功要么同时失败
    private int id;         //执行记录execution的id

    private JComboBox<String> result;           //执行结果
    private JTextArea remark;           //执行备注

    private JButton modify;         //修改按钮
    private JButton cancel;         //取消按钮

    private Execution execution;            //选中的执行记录

    public ExecutionEditDialog(JDialog jDialog, ExecutionManager executionManager,CaseKeeperService caseKeeperService,int id){
        super(jDialog,"执行记录编辑界面",true);
        this.id = id;
        this.executionManager = executionManager;
        this.caseKeeperService = caseKeeperService;

        String[] options = {"通过","未通过"};
        result = new JComboBox<>(options);

        remark = new JTextArea(3,40);           //让用户选择是否修改用例执行的备注
        JScrollPane remarkScrollPane = new JScrollPane(remark);
        //强制让滚动条一直显示
        remarkScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        //设置自动换行
        remark.setLineWrap(true);
        remark.setWrapStyleWord(true);

        execution = executionManager.findExecutionByExecutionId(id);
        if (execution == null){
            JOptionPane.showMessageDialog(this,"执行记录获取失败","提示",JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        remark.setText(execution.getRemark());
        result.setSelectedItem(execution.getResult());

        //整体大容器，纵向排列
        JPanel jPanel = new JPanel();
        //确定纵向排序
        jPanel.setLayout(new BoxLayout(jPanel,BoxLayout.Y_AXIS));
        //设置边距
        jPanel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        //设置页面大小以及出现位置
        setSize(420,250);
        setLocationRelativeTo(jDialog);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        //第一行结果修改
        JPanel row1 = new JPanel();
        JLabel resultLabel = new JLabel("执行结果");
        row1.add(resultLabel);
        row1.add(result);

        //第二行：修改备注标签
        JPanel row2 = new JPanel();
        JLabel remarkLabel = new JLabel("用例执行备注：");
        row2.add(remarkLabel);

        //第三行：备注输入框
        JPanel row3 = new JPanel();
        row3.add(remark);

        //第四行：按钮
        JPanel row4 = new JPanel();
        modify = new JButton("确定");
        cancel = new JButton("取消");
        row4.add(modify);
        row4.add(cancel);

        modify.addActionListener(e -> modifyExecution());
        cancel.addActionListener(e -> dispose());

        jPanel.add(row1);
        jPanel.add(row2);
        jPanel.add(row3);
        jPanel.add(row4);

        getContentPane().add(jPanel, BorderLayout.CENTER);
    }

    private void modifyExecution(){
        try {
            String execution_result = (String) result.getSelectedItem();
            String execution_remark = remark.getText();
            caseKeeperService.modifyExecutionResult(execution,id,execution_result,execution_remark);
            JOptionPane.showMessageDialog(this,"用例执行记录修改成功","提示",JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }catch (Exception e){
            JOptionPane.showMessageDialog(this,"用例执行记录修改失败：" + e.getMessage(),"提示",JOptionPane.WARNING_MESSAGE);
        }
    }


}
