package com.sign.manager;

import com.file.FileUtile;
import com.sign.bean.ApkUnBean;
import com.sign.bean.SignInBean;
import com.sign.command.ApkManager2;
import com.sign.listener.CmdMsgable;
import com.sign.listener.SignApkable;
import com.sign.command.SignDataControls;
import com.views.Views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 面板ui
 */
public class SignInUI {
    private SignApkable inputData;

    public SignInUI(SignDataControls inputData) {
        inputData.setSignIn(this);
        this.inputData = inputData;
    }

    public void showView() {
        // 创建一个窗口
        JFrame frame = new JFrame("apk重新签名");
        frame.setLayout(new BorderLayout());
        // frame.setLayout(new FlowLayout());
        JScrollPane jScrollPaneLeft = new JScrollPane(getLeftUi());
        jScrollPaneLeft.setPreferredSize(new Dimension(400, 0)); // 设置宽度为200像素
        frame.add(BorderLayout.WEST, jScrollPaneLeft);
        //放在中间
        JScrollPane jScrollPane = new JScrollPane(getCenterUi());
        jScrollPane.setPreferredSize(new Dimension(430, 0)); // 设置宽度为200像素
        frame.add(BorderLayout.CENTER, jScrollPane);
        //东边
        Component rightView = getRightUi();
        rightView.setPreferredSize(new Dimension(250, 0)); // 设置宽度为200像素
        frame.add(BorderLayout.EAST, rightView);
        //南边
        //frame.add(BorderLayout.SOUTH, getButton());
        // 设置窗口的关闭行为
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // 设置窗口的大小并显示
        frame.setSize(1110, 750);
        frame.setVisible(true);
        //
        setApkData();
        setApkUn();
    }


    //设置签名数据
    private void setApkData() {
        Object bean = FileUtile.getObj(FileUtile.sign_file);
        if (bean == null) {

            return;
        }
        SignInBean signInBean = (SignInBean) bean;
        signerInput.setText(signInBean.signerPath);
        noSignApkInput.setText(signInBean.noSignApkInputPath);
        signApkInput.setText(signInBean.signApkInputPath);
        signFileInput.setText(signInBean.signFileInputPath);
        signNameInput.setText(signInBean.signNameInputPath);
        signPwdInput.setText(signInBean.signPwdInputPath);
    }

    private ApkUnBean apkUnBean;


    //解包打包数据
    private void setApkUn() {
        Object bean = FileUtile.getObj(FileUtile.apk_un);
        if (bean == null) {
            apkUnBean = new ApkUnBean();
            return;
        }
        apkUnBean = (ApkUnBean) bean;
        apkInput.setText(apkUnBean.apkPath);
        unApkFileInput.setText(apkUnBean.unApkFilePath);
        packFileInput.setText(apkUnBean.fileToApkFilePath);
        noApkInput.setText(apkUnBean.noSignApkPath);
    }

    private void saveApkUn() {
        FileUtile.saveObj(apkUnBean, FileUtile.apk_un);
    }

    //要反编译的apk，编译后地址,待打包的apk文件地址,待签名的apk
    JTextArea apkInput, unApkFileInput, packFileInput, noApkInput;

    //获取左侧ui
    private Component getLeftUi() {
        // 创建主面板并设置布局为垂直布局
        JPanel frame = new JPanel();
        frame.setLayout(new BoxLayout(frame, BoxLayout.Y_AXIS));
        frame.add(Views.getJLabel("请输入apk地址"));
        apkInput = Views.getJTextArea();
        frame.add(Views.getJScrollPane(apkInput));
        //
        frame.add(Views.getJLabel("请输入apk反编译后地址"));
        unApkFileInput = Views.getJTextArea();
        frame.add(Views.getJScrollPane(unApkFileInput));
        //
        JButton btn = Views.getBtn("反编译");
        onUnApkClick(btn);
        frame.add(Views.getJPanelToBtn(btn));
        //
        frame.add(Views.getJLabel("请输入要生成apk的文件夹地址"));
        packFileInput = Views.getJTextArea();
        frame.add(Views.getJScrollPane(packFileInput));
        frame.add(Views.getJLabel("请输入要生成的apk地址（待签名）"));
        noApkInput = Views.getJTextArea();
        frame.add(Views.getJScrollPane(noApkInput));
        //
        JButton apkCompile = Views.getBtn("编译APK");
        onCompileApkClick(apkCompile);
        frame.add(Views.getJPanelToBtn(apkCompile));
        return frame;
    }

    //  反编译按钮
    private void onUnApkClick(JButton btn) {
        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String apkPath = apkInput.getText().trim();
                if (!FileUtile.isExists(apkPath)) {
                    setMsg("apk地址输入有误");
                    return;
                }
                String unApkFile = unApkFileInput.getText().toString().trim();
                if (!FileUtile.isFile(unApkFile)) {
                    setMsg("反编译存放地址有误");
                    return;
                }
                apkUnBean.apkPath = apkPath;
                apkUnBean.unApkFilePath = unApkFile;
                packFileInput.setText(unApkFile);
                saveApkUn();
                //耗时操作
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        ApkManager2.getInstance().setCmdMsgListener(cmdMsgListener)
                                .onApkUnzZip(apkPath, unApkFile);
                    }
                }).start();
            }
        });
    }

    // 编译成APK
    private void onCompileApkClick(JButton btn) {
        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String unApkFile = packFileInput.getText().trim();
                if (!FileUtile.isExists(unApkFile)) {
                    setMsg("apk文件夹地址输入有误");
                    return;
                }
                String noSignApkPath = noApkInput.getText().toString().trim();
                if (!FileUtile.isFile(unApkFile)) {
                    setMsg("未签名APK存放地址有误");
                    return;
                }
                apkUnBean.fileToApkFilePath = unApkFile;
                apkUnBean.noSignApkPath = noSignApkPath;
                saveApkUn();
                //耗时操作
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        ApkManager2.getInstance()
                                .setCmdMsgListener(cmdMsgListener)
                                .onFileToApk(noSignApkPath, unApkFile);
                    }
                }).start();
            }
        });

    }

    JTextArea signerInput, noSignApkInput, signApkInput, signFileInput, signNameInput, signPwdInput;

    //中间
    private JPanel getCenterUi() {
        // 创建主面板并设置布局为垂直布局
        JPanel frame = new JPanel();
        frame.setLayout(new BoxLayout(frame, BoxLayout.Y_AXIS));
        //apksigner地址
        frame.add(Views.getJLabel("请输入apksigner地址"));
        //
        signerInput = Views.getJTextArea();
        frame.add(Views.getJScrollPane(signerInput));
        //
        //frame.add(Box.createRigidArea(new Dimension(0, 10))); // 间隔
        //
        frame.add(Views.getJLabel("请输入待签名的APK地址"));
        noSignApkInput = Views.getJTextArea(); // 20列宽
        frame.add(Views.getJScrollPane(noSignApkInput));
        //
        //frame.add(Box.createRigidArea(new Dimension(0, 10))); // 间隔
        //
        frame.add(Views.getJLabel("请输入签名之后的APK存放地址"));
        signApkInput = Views.getJTextArea(); // 20列宽
        frame.add(Views.getJScrollPane(signApkInput));
        //
        //frame.add(Box.createRigidArea(new Dimension(0, 10))); // 间隔
        //
        frame.add(Views.getJLabel("请输入签名文件"));
        signFileInput = Views.getJTextArea(); // 20列宽
        frame.add(Views.getJScrollPane(signFileInput));
        //
        //frame.add(Box.createRigidArea(new Dimension(0, 10))); // 间隔
        //
        frame.add(Views.getJLabel("请输入签名别名"));
        signNameInput = Views.getJTextArea(); // 20列宽
        frame.add(Views.getJScrollPane(signNameInput));
        //
        //frame.add(Box.createRigidArea(new Dimension(0, 10))); // 间隔
        //
        frame.add(Views.getJLabel("请输入签名密码"));
        signPwdInput = Views.getJTextArea(); // 20列宽
        frame.add(Views.getJScrollPane(signPwdInput));
        //
        return frame;
    }

    //获取右侧ui
    private Component getRightUi() {
        // 创建主面板并设置布局为垂直布局
        JPanel frame = new JPanel();
        frame.setLayout(new BorderLayout());
        JScrollPane jScrollPane = new JScrollPane(getMsgView2());
        frame.add(BorderLayout.CENTER, jScrollPane);
        frame.add(BorderLayout.SOUTH, getBtns());
        return frame;
    }

    private Component getBtns() {
        JPanel frame = new JPanel();
        frame.setLayout(new BoxLayout(frame, BoxLayout.Y_AXIS));
        frame.add(getSignInButton());
        frame.add(getSignMsgButton());
        return frame;
    }

    //标签字体大小
    private int fontJLabel = 16;
    //输入框字体大小
    private int fontInput = 17;
    //消息字体大小
    private int fontMsg = 16;

    //签名按钮
    private JPanel getSignInButton() {
        JPanel frame = new JPanel();
        frame.setLayout(new GridBagLayout());
        JButton signInJB = new JButton("立即签名");
        //设置内边距
        signInJB.setMargin(new Insets(15, 0, 15, 0));
        signInJB.setHorizontalAlignment(SwingConstants.CENTER);
        //
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0; // 横向权重设为1.0，使得按钮可以横向伸展
        gbc.insets = new Insets(20, 10, 10, 10); // 根据需要设置间距
        //设置外边距
        frame.add(signInJB, gbc);
        signInJB.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String signerPath = signerInput.getText().toString().trim();
                if (!FileUtile.isExists(signerPath)) {
                    setMsg("apksigner地址输入有误");
                    return;
                }
                String noSignApkInputPath = noSignApkInput.getText().toString().trim();
                if (!FileUtile.isExists(noSignApkInputPath)) {
                    setMsg("待签名的APK地址输入有误");
                    return;
                }
                String signApkInputPath = signApkInput.getText().toString().trim();
                if (!FileUtile.isFile(signApkInputPath)) {
                    setMsg("要存放签名APK地址输入有误");
                    return;
                }
                String signFileInputPath = signFileInput.getText().toString().trim();
                if (!FileUtile.isExists(signFileInputPath)) {
                    setMsg("签名文件输入有误");
                    return;
                }
                //别名
                String signNameInputPath = signNameInput.getText().toString().trim();
                if (signNameInputPath.equals("")) {
                    setMsg("别名输入有误");
                    return;
                }
                //密码
                String signPwdInputPath = signPwdInput.getText().toString().trim();
                if (signPwdInputPath.equals("")) {
                    setMsg("密码输入有误");
                    return;
                }
                // 这里编写点击按钮后想要执行的代码
                //System.out.println("Button was clicked!");
                SignInBean bean = new SignInBean();
                bean.signerPath = signerPath;
                bean.noSignApkInputPath = noSignApkInputPath;
                bean.signApkInputPath = signApkInputPath;
                bean.signFileInputPath = signFileInputPath;
                bean.signNameInputPath = signNameInputPath;
                bean.signPwdInputPath = signPwdInputPath;
                boolean isSave = FileUtile.saveObj(bean, FileUtile.sign_file);
                System.out.println("保存数据成功？" + isSave);
                setMsg("开始签名");
                //apksigner地址,待签名apk，签名apk存放地址，签名文件，签名别名，签名密码
                ApkManager2.getInstance().setCmdMsgListener(cmdMsgListener)
                        .onSignApk(signerPath, noSignApkInputPath, signApkInputPath, signFileInputPath,
                                signNameInputPath, signPwdInputPath);

               /* new Thread(new Runnable() {
                    @Override
                    public void run() {
                        inputData.onSignApk(signerPath, noSignApkInputPath, signApkInputPath, signFileInputPath,
                                signNameInputPath, signPwdInputPath);
                    }
                }).start();*/
            }
        });
        return frame;
    }

    //获取签名文件信息按钮
    private JPanel getSignMsgButton() {
        JPanel frame = new JPanel();
        frame.setLayout(new GridBagLayout());
        JButton signInJB = new JButton("获取签名信息");
        signInJB.setHorizontalAlignment(SwingConstants.CENTER);
        //设置内边距
        signInJB.setMargin(new Insets(15, 0, 15, 0));
        //
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0; // 横向权重设为1.0，使得按钮可以横向伸展
        gbc.insets = new Insets(0, 10, 20, 10); // 根据需要设置间距
        //设置外边距
        frame.add(signInJB, gbc);
        signInJB.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String signFileInputPath = signFileInput.getText().toString().trim();
                if (!FileUtile.isExists(signFileInputPath)) {
                    setMsg("签名文件输入有误");
                    return;
                }

                //密码
                String signPwdInputPath = signPwdInput.getText().toString().trim();
                if (signPwdInputPath.equals("")) {
                    setMsg("密码输入有误");
                    return;
                }
                //别名
                String signName = signNameInput.getText().toString().trim();
                if (signName.equals("")) {
                    setMsg("请输入别名");
                    return;
                }

                setMsg("开始获取签名信息签名");
                //签名文件，签名别名，签名密码
                ApkManager2.getInstance().setCmdMsgListener(cmdMsgListener)
                        .onRedSignFile(signFileInputPath, signPwdInputPath,signName,signPwdInputPath);
                /*new Thread(new Runnable() {
                    @Override
                    public void run() {
                        inputData.onRedSignFile(signFileInputPath, signPwdInputPath);
                    }
                }).start();*/
            }
        });
        return frame;
    }

    private JTextArea msgArea;

    private Component getMsgView2() {
        msgArea = new JTextArea(); // 创建一个可以显示2行的文本区域，每行最多20个字符
        msgArea.setRows(3);
        msgArea.setLineWrap(true); // 启用自动换行
        msgArea.setWrapStyleWord(true); // 设置换行时保持单词的完整性
        msgArea.setEditable(false);//禁止输入
        Insets insets = new Insets(5, 10, 5, 10);
        // 应用内边距到JTextArea
        msgArea.setMargin(insets);
        setFont(msgArea, fontMsg);
        return msgArea;
    }

    private void setFont(Component textArea, int size) {
        // 创建字体对象并设置字体大小
        Font font = new Font("Serif", Font.PLAIN, size);
        // 应用字体到JTextArea
        textArea.setFont(font);
    }

    public void setMsg(String msg) {
        //msgJJLabel.setText(msg);
        msgArea.setText(msg);
    }

    private CmdMsgable cmdMsgListener = new CmdMsgListener();

    class CmdMsgListener implements CmdMsgable {

        @Override
        public void onCmdMsgable(int state, String res) {
            setMsg(res);
        }
    }
}
