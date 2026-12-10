package com.itjiajun.ui;

import com.itjiajun.dao.ExecutionManager;
import com.itjiajun.dao.TestCaseManager;
import com.itjiajun.domain.TestCase;
import com.itjiajun.service.CaseKeeperService;

import javax.swing.*;
import java.awt.*;

public class CaseExecuteStatus extends JDialog {
    private TestCaseManager testCaseManager;            //引入dao，提供数据库操作通道。调用updateCaseStatus()
    private CaseKeeperService caseKeeperService;        //映入业务方法，包装两个方法，做到一个错，全都不落实的防御部署

    private int id;         //用例id，用于绑定将要执行修改状态的用例

    private JTextArea caseSteps;            //展示用例执行步骤，让用户手动执行
    private JTextArea remark;           //用例执行备注，用于添加执行历史表
    private JComboBox<String> executionStatus;          //用例执行状态，由用户根据执行结果去选择

    private JButton change;         //改变按钮，确定要修改状态，并调用updateCaseStatus()
    private JButton cancel;         //取消按钮，取消修改状态的操作

    public CaseExecuteStatus(JFrame jFrame, TestCaseManager testCaseManager, CaseKeeperService caseKeeperService,int id){
        super(jFrame,"用例执行状态操作界面",true);
        this.testCaseManager = testCaseManager;
        this.caseKeeperService = caseKeeperService;
        this.id = id;

        //界面总容器，纵向排列
        JPanel jPanel = new JPanel();
        jPanel.setLayout(new BoxLayout(jPanel,BoxLayout.Y_AXIS));
        //设置边距
        jPanel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        //设置界面大小与出现位置
        setSize(520,350);
        setLocationRelativeTo(jFrame);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        //第一行：添加Label指引用户去执行用例
        JPanel row1 = new JPanel();
        JLabel stepsLabel = new JLabel("请根据用例执行步骤手动执行用例，并根据结果选择用例执行状态：");
        row1.add(stepsLabel);
       //第二行：展示用例执行步骤
        JPanel row2 = new JPanel();
        caseSteps = new JTextArea(5,40);             //创建caseSteps用于查询用例执行步骤，指引用户成功执行用例
        JScrollPane stepsScrollPane = new JScrollPane(caseSteps);
        //强制让滚动条一直显示
        stepsScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        //设置自动换行
        caseSteps.setLineWrap(true);
        caseSteps.setWrapStyleWord(true);
        caseSteps.setEditable(false);
        row2.add(stepsScrollPane);

        //第三行：让用户输入执行备注
        JPanel row3 = new JPanel();
        JLabel remarkLabel = new JLabel("用例执行备注");
        row3.add(remarkLabel);
        //第四行：给用户输入备注的输入框
        JPanel row4 = new JPanel();
        remark = new JTextArea(3,40);           //让用户添加用例执行的备注
        JScrollPane remarkScrollPane = new JScrollPane(remark);
        //强制让滚动条一直显示
        remarkScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        //设置自动换行
        remark.setLineWrap(true);
        remark.setWrapStyleWord(true);
        row4.add(remarkScrollPane);

        //第五行：状态修改栏，让用户根据用例执行结果选择状态
        JPanel row5 = new JPanel();
        JLabel statusLabel = new JLabel("执行后，用例状态为：");
        String[] statusArray = {"通过","未通过"};
        executionStatus = new JComboBox<String>(statusArray);
        row5.add(statusLabel);
        row5.add(executionStatus);

        //获取选中的用例，再获取里面的steps值
        TestCase testCase = testCaseManager.findCaseById(id);
        if (testCase == null){
            JOptionPane.showMessageDialog(this,"用例获取失败","提示",JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }
        caseSteps.setText(testCase.getSteps());

        //第六行：确定与取消按钮
        JPanel row6 = new JPanel();
        change = new JButton("确定");
        cancel = new JButton("取消");
        row6.add(change);
        row6.add(cancel);

        change.addActionListener(e -> ExecuteToUpdateStatus());
        cancel.addActionListener(e -> dispose());

        //全部装到界面总容器中
        jPanel.add(row1);
        jPanel.add(row2);
        jPanel.add(row3);
        jPanel.add(row4);
        jPanel.add(row5);
        jPanel.add(row6);

        getContentPane().add(jPanel, BorderLayout.CENTER);
    }

    private void ExecuteToUpdateStatus(){
        //获取用户选择的状态，还要去添加改用例的执行历史记录
        try {
            String status = (String) executionStatus.getSelectedItem();
            String execution_remark = remark.getText().trim();

            caseKeeperService.executeCase(id,status,execution_remark);

            JOptionPane.showMessageDialog(this,"用例执行状态设置成功，执行已记录","提示",JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }catch (Exception e){
            JOptionPane.showMessageDialog(this,"用例执行状态设置失败：" + e.getMessage(),"提示",JOptionPane.WARNING_MESSAGE);
        }
    }
}
