package com.itjiajun.ui;

import com.itjiajun.dao.TestCaseManager;
import com.itjiajun.domain.TestCase;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CaseFindDialog extends JDialog {
    private JTextField caseNo;          //用例编号输入框
    private JTextField title;           //用例标题输入框
    private JButton findByCaseNo;           //通过编号查找用例按钮
    private JButton findByTitle;            //通过标题查找用例按钮
    private JButton findByCaseNoAndTitle;           //通过编号和标题查找用例按钮
    private TestCaseManager testCaseManager;            //操作用例的dao，用于查找
    private List<TestCase> resultList;          //用于保存查询结果

    public CaseFindDialog(JFrame jFrame, TestCaseManager testCaseManager){
        super(jFrame,"查询界面",true);
        this.testCaseManager = testCaseManager;

        //整体大容器，纵向排列
        JPanel jPanel = new JPanel();
        //确定纵向排序
        jPanel.setLayout(new BoxLayout(jPanel,BoxLayout.Y_AXIS));
        //设置边距
        jPanel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        //设置页面大小以及出现位置
        setSize(520,200);
        setLocationRelativeTo(jFrame);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        //第一行：填写caseNo和title
        JPanel row1 = new JPanel();
        JLabel caseNoLabel = new JLabel("用例编号:");
        caseNo = new JTextField(20);
        row1.add(caseNoLabel);
        row1.add(caseNo);

        //第二行：填写title
        JPanel row2 = new JPanel();
        JLabel titleLabel = new JLabel("用例标题:");
        title = new JTextField(20);
        row2.add(titleLabel);
        row2.add(title);

        //第三行：查找选项按钮
        JPanel row3 = new JPanel();
        findByCaseNo = new JButton("根据编号查询用例");
        findByTitle = new JButton("根据标题查询用例");
        findByCaseNoAndTitle = new JButton("根据编号和标题查询用例");
        row3.add(findByCaseNo);
        row3.add(findByTitle);
        row3.add(findByCaseNoAndTitle);
        //给每个按钮绑定查询方法
        findByCaseNo.addActionListener(e -> findCaseByCaseNo());
        findByTitle.addActionListener(e -> findCaseByTitle());
        findByCaseNoAndTitle.addActionListener(e -> findCaseByCaseNoAndTitle());

        jPanel.add(row1);
        jPanel.add(row2);
        jPanel.add(row3);

        getContentPane().add(jPanel, BorderLayout.CENTER);
    }

    public List<TestCase> getResultList(){
        return resultList;
    }

    private void findCaseByCaseNo(){
        String find_no = caseNo.getText();
        if (find_no.trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"请填写用例编号","提示",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        resultList = testCaseManager.fuzzySearchByCaseNo(find_no);
        dispose();
    }
    private void findCaseByTitle(){
        String find_title = title.getText();
        if (find_title.trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"请填写用例标题","提示",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        resultList = testCaseManager.fuzzySearchByTitle(find_title);
        dispose();
    }
    private void findCaseByCaseNoAndTitle(){
        String find_no = caseNo.getText();
        String find_title = title.getText();
        if (find_no.trim().isEmpty() || find_title.trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"请填写用例编号和用例标题","提示",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        resultList = testCaseManager.fuzzySearchByCaseNoAndTitle(find_no,find_title);
        dispose();
    }
}
