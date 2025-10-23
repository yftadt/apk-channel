package com.views;

import javax.swing.*;
import java.awt.*;

public class Views {

    public static JPanel getJPanelToBtn(JButton btn){
        JPanel frame = new JPanel();
        frame.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0; // 横向权重设为1.0，使得按钮可以横向伸展
        gbc.insets = new Insets(20, 10, 10, 10); // 根据需要设置间距
        //设置外边距
        frame.add(btn, gbc);
        return frame;
    }
    public static JButton getBtn(String btnName){
        JButton signInJB = new JButton(btnName);
        //设置内边距
        signInJB.setMargin(new Insets(15, 0, 15, 0));
        signInJB.setHorizontalAlignment(SwingConstants.CENTER);
        return signInJB;
    }
    //返回一个输入框
    public static JTextArea getJTextArea() {
        JTextArea textArea = new JTextArea(); // 创建一个可以显示2行的文本区域，每行最多20个字符
        textArea.setRows(3);
        textArea.setLineWrap(true); // 启用自动换行
        textArea.setWrapStyleWord(true); // 设置换行时保持单词的完整性
        Insets insets = new Insets(5, 10, 5, 10);
        // 应用内边距到JTextArea
        textArea.setMargin(insets);
        setFont(textArea, fontInput);
        textArea.setMinimumSize(new Dimension(380, 0));
        //textArea.setPreferredSize(new Dimension(275, 80));
        //textArea.setMaximumSize(new Dimension(275, 80));
        return textArea;
    }
    //标签字体大小
    private static int fontJLabel = 16;
    //输入框字体大小
    private static int fontInput = 17;
    //消息字体大小
    private static int fontMsg = 16;
    //返回一个标签
    public static Component getJLabel(String hint) {
        JLabel jLabel = new JLabel(hint);
        setFont(jLabel, fontJLabel);
        //jLabel.setBackground(Color.RED);
        //
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT));
        //设置外边距
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 0)); // 也可以使用这种方式设置外边距
        //
        panel.add(jLabel);
        panel.setMaximumSize(new Dimension(430, 45));
        //panel.setBackground(Color.BLACK);
        return panel;
    }
    public static void setFont(Component textArea, int size) {
        // 创建字体对象并设置字体大小
        Font font = new Font("Serif", Font.PLAIN, size);
        // 应用字体到JTextArea
        textArea.setFont(font);
    }

    //设置输入框内的滑动
    public static JScrollPane getJScrollPane(Component view) {
        JScrollPane jScrollPane = new JScrollPane(view);
        jScrollPane.setMinimumSize(new Dimension(380, 65));
        jScrollPane.setPreferredSize(new Dimension(380, 65));
        jScrollPane.setMaximumSize(new Dimension(380, 65));
        return jScrollPane;
    }
    //设置输入框 不用
    private JTextField getJTextField() {
        JTextField textArea = new JTextField(); // 创建一个可以显示2行的文本区域，每行最多20个字符
        Insets insets = new Insets(5, 10, 5, 10);
        // 应用内边距到JTextArea
        textArea.setMargin(insets);
        textArea.setPreferredSize(new Dimension(275, 80)); // 高度为100，宽度为200
        //textArea.setSize(275, 80);
        textArea.setText("123123123123123123");

        //设置滚动
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        return textArea;
    }
}
