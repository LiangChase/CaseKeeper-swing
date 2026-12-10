package com.itjiajun.ui;

import com.itjiajun.dao.ExecutionManager;
import com.itjiajun.domain.Execution;
import com.itjiajun.service.CaseKeeperService;

import javax.swing.*;
import java.awt.*;

public class ExecutionDeleteDialog extends JDialog{
    private int id;         //要删除的执行记录id，用于定位与删除操作
    private ExecutionManager executionManager;
    private CaseKeeperService caseKeeperService;

    private JLabel deletePrompt;            //删除提示词
    private JButton delete;         //删除确认键
    private JButton cancel;         //取消键

    private Execution execution;            //即将删除的用例

    public ExecutionDeleteDialog(JDialog jDialog, ExecutionManager executionManager, CaseKeeperService caseKeeperService, int id){
        super(jDialog,"执行记录删除界面",true);

        this.id = id;
        this.executionManager = executionManager;
        this.caseKeeperService = caseKeeperService;

        //整体大容器，纵向排列
        JPanel jPanel = new JPanel();
        //确定纵向排序
        jPanel.setLayout(new BoxLayout(jPanel,BoxLayout.Y_AXIS));
        //设置边距
        jPanel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        //设置界面大小
        setSize(520,150);
        //设置出现位置
        setLocationRelativeTo(jDialog);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        execution = executionManager.findExecutionByExecutionId(id);
        if (execution == null){
            JOptionPane.showMessageDialog(this,"执行记录获取失败","提示",JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }
        //第一行：显示删除提示词，让用户思考是否要真的删除此用例
        JPanel row1 = new JPanel();
        deletePrompt = new JLabel("确定要删除该执行记录吗");
        row1.add(deletePrompt);

        //第二行：显示确认和删除按钮，让用户选择是否要真的删除此用例
        JPanel row2 = new JPanel();
        delete = new JButton("确认");
        cancel = new JButton("取消");
        row2.add(delete);
        row2.add(cancel);

        delete.addActionListener(e -> deleteCase());
        cancel.addActionListener(e -> dispose());

        jPanel.add(row1);
        jPanel.add(row2);

        getContentPane().add(jPanel, BorderLayout.CENTER);
    }

    private void deleteCase(){
        try {
            caseKeeperService.deleteExecution(execution);
            JOptionPane.showMessageDialog(this,"用例删除成功","提示",JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }catch (Exception e){
            JOptionPane.showMessageDialog(this,"用例删除失败：" + e.getMessage(),"提示",JOptionPane.WARNING_MESSAGE);
        }
    }
}
