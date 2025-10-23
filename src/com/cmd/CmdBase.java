package com.cmd;

import java.io.*;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Created by guom on 2020/1/7.
 */
public class CmdBase {
    public static final int CMD_RUN_START = 199;//执行开始
    public static final int CMD_RUN_ING = 200;//执行中
    public static final int CMD_RUN_LOADING = 201;//卡住了
    public static final int CMD_RUN_COMPLETE = 202;//执行完成
    public static final int CMD_RUN_ERROR = 400;//执行出错
    public static final int CMD_RUN_TIME_OUT = 401;//耗时结束 不一定结束掉，只是尝试结束

    //执行状态
    private int cmdState = CMD_RUN_COMPLETE;
    private Process process = null;
    private OnCmdBack back;
    //命令结束状态 0：是正常结束
    int processState = -1;

    /**
     * @return true 执行cmd处于结束状态
     */
    public boolean isCmdRunEnd() {
        return cmdState == CMD_RUN_COMPLETE || cmdState == CMD_RUN_ERROR || cmdState == CMD_RUN_TIME_OUT;
    }

    //运行cmd命令
    protected void onRunCmd(String cmd, OnCmdBack onCmdBack) {
        onRun(cmd, null, onCmdBack);
    }

    protected void onRunCmd(String cmd, File file, OnCmdBack onCmdBack) {
        if (!isCmdRunEnd()) {
            System.out.println(cmd1 + "有命令在执行---state=" + cmdState);
            return;
        }

        onRun(cmd, file, onCmdBack);
    }

    private String cmd1 = "cmd1_";

    /**
     * @param cmd       cmd命令
     * @param file      命令工具所在的文件夹
     * @param onCmdBack 回调
     */
    private void onRun(String cmd, File file, OnCmdBack onCmdBack) {
        back = onCmdBack;
        System.out.println(cmd1 + "执行命令：\n" + cmd);
        try {
            processState = -1;
            setBack(CMD_RUN_START, "执行开始", "执行开始");
            Runtime run = Runtime.getRuntime();
            if (file == null) {
                process = run.exec(cmd);
            } else {
                process = run.exec(cmd, null, file);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String msgRes = "";
            String temp = reader.readLine();
            while (temp != null) {
                if (msgRes.isEmpty()) {
                    msgRes = temp;
                } else {
                    msgRes += "\n" + temp;
                }
                setBack(CMD_RUN_ING, msgRes, temp);
                System.out.println(cmd1 + "命令输出===>" + temp);
                temp = reader.readLine();
            }
            if (isCmdRunEnd()) {
                System.out.println(cmd2 + "因为其它原因结束了");
                return;
            }
            System.out.println(cmd1 + "命令输出===> 等待结束");
            isProcessWaitFor = true;
            //等待子线程结束 返回0 是正常结束
            processState = process.waitFor();
            //isr.close();
            System.out.println(cmd1 + "命令输出===>执行完成 processState=" + processState);
            setBack(CMD_RUN_COMPLETE, msgRes + "\n执行完成", "执行完成");
        } catch (IOException e) {
            setBack(CMD_RUN_COMPLETE, cmd1 + "执行错误1" + e.getMessage(), "执行完成");
        } catch (InterruptedException e) {
            setBack(CMD_RUN_COMPLETE, cmd1 + "执行错误2" + e.getMessage(), "执行完成");
        }
    }

    private String cmd2 = "cmd2_";

    /**
     * @param cmd        执行的命令
     * @param file       命令工具所在的文件夹
     * @param dataKeys   cmd 输出的参数名称
     * @param dataValues 向cmd输入的值
     * @param onCmdBack  回调
     */
    protected void onRunCmd2(String cmd, File file, ArrayList<String> dataKeys, ArrayList<String> dataValues, OnCmdBack onCmdBack) {
        if (!isCmdRunEnd()) {
            System.out.println(cmd2 + "有命令在执行---" + cmdState);
            return;
        }
        onRun2(cmd, file, dataKeys, dataValues, onCmdBack);
    }

    private void onRun2(String cmd, File file, ArrayList<String> dataKeys, ArrayList<String> dataValues, OnCmdBack onCmdBack) {
        back = onCmdBack;
        System.out.println(cmd2 + "执行命令：\n" + cmd);
        processState = -1;
        setBack(CMD_RUN_START, "执行开始", "执行开始");
        Runtime run = Runtime.getRuntime();
        try {

            if (file == null) {
                process = run.exec(cmd);
            } else {
                process = run.exec(cmd, null, file);
            }
            String msgRes = "";
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String temp = reader.readLine();
            while (temp != null) {
                if (msgRes.isEmpty()) {
                    msgRes = temp;
                } else {
                    msgRes += "\n" + temp;
                }
                setBack(CMD_RUN_ING, msgRes, temp);
                System.out.println(cmd2 + "输出===>" + temp);
                //
                int j = -1;
                for (int i = 0; i < dataKeys.size(); i++) {
                    String key = dataKeys.get(i);
                    if (temp.contains(key)) {
                        j = i;
                        dataKeys.remove(j);
                        System.out.println(cmd2 + "dataKeys匹配到===>" + temp);
                        break;
                    }
                }
                if (j >= 0) {
                    String value = dataValues.get(j);
                    msgRes += "\n" + value;
                    setBack(CMD_RUN_ING, msgRes, temp);
                    System.out.println(cmd2 + "dataValues取值写入：" + value);
                    dataValues.remove(j);
                    //
                    BufferedWriter bout = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
                    bout.write(value);
                    bout.newLine();
                    bout.flush();
                }
                //
                temp = reader.readLine();
                System.out.println(cmd2 + "输出2===>" + temp);
            }
            if (isCmdRunEnd()) {
                System.out.println(cmd2 + "因为其它原因结束了");
                return;
            }
            System.out.println(cmd1 + "命令输出===> 等待结束");
            isProcessWaitFor = true;
            //返回 0为正常结束
            processState = process.waitFor();
            System.out.println(cmd2 + "命令输出===>执行完成 processState=" + processState);
            setBack(CMD_RUN_COMPLETE, msgRes + "\n执行完成", "执行完成");
        } catch (IOException e) {
            setBack(CMD_RUN_ERROR, cmd2 + "执行错误3" + e.getMessage(), "执行完成");
        } catch (InterruptedException e) {
            setBack(CMD_RUN_ERROR, cmd2 + "执行错误4" + e.getMessage(), "执行完成");
        }
    }

    private String str;
    //每次命令输出变化，会覆盖 overCount 都要+1
    private int overCount;
    private String cacheMsg;

    /**
     * @param state   cmd命令执行过程状态
     * @param msg     cmd 执行命令完整消息
     * @param msgLing cmd 执行命令最近一行消息
     */
    private void setBack(int state, String msg, String msgLing) {
        switch (state) {
            case CMD_RUN_START:
                //命令执行开始
                onTimeStart();
                break;
            case CMD_RUN_ING:
                //执行中
                if (str == null && msgLing != null) {
                    overCount += 1;
                }
                if (str != null && !str.equals(msgLing)) {
                    overCount += 1;
                }
                break;
            case CMD_RUN_LOADING:
                //卡住了
                back.onCmdResult(state, cacheMsg + "\n...记录时间：" + chnageTimeCount + " ...." + msgLing);
                return;
            case CMD_RUN_COMPLETE:
                //执行完成
            case CMD_RUN_ERROR:
                //执行出错
                onTimeEnd();
                break;
            case CMD_RUN_TIME_OUT:
                //超时
                break;
        }
        str = msgLing;
        cacheMsg = msg;
        cmdState = state;
        back.onCmdResult(state, msg);
    }

    //结束命令
    protected void onCmdEnd() {
        if (process == null) {
            return;
        }
        if (timer != null && !isProcessWaitFor) {
            //已倒计时的方式结束掉
            processWaitForTime = 10;
            isProcessWaitFor = true;
        } else {
            process.destroy();
        }
    }

    //超时结束 进程
    private void onTimeOutEnd(int type) {
        if (process == null) {
            return;
        }
        switch (type) {
            case 1:
                //命令超时5分钟结束
                System.out.println(tag + "...超时结束...总耗时：" + timeCount + "s" + " ...记录时间：" + chnageTimeCount);
                setBack(CMD_RUN_TIME_OUT, cacheMsg + "\n...超时结束...总耗时：" + timeCount + "s" + " ...记录时间：" + chnageTimeCount,
                        "超时结束");
                break;
            case 2:
                //调用process.waitFor 等待10s超时结束
                System.out.println(tag + "...调用process.waitFor 等待10s超时结束...总耗时：" + timeCount + "s");
                setBack(CMD_RUN_TIME_OUT, cacheMsg + "\n调用process.waitFor 等待10s超时结束...总耗时：" + timeCount + "s",
                        "超时结束");
                break;
        }
        //这个方法会向子进程发送一个终止信号，尝试中断子进程的执行。但请注意，这不一定能立即停止子进程
        process.destroy();

    }

    public interface OnCmdBack {
        void onCmdResult(int state, String res);
    }

    private Timer timer;
    private int timeCount = 0;
    private String tag = "计时_";
    //记录 overCount
    private int chnageOverCount = -1;
    //记录 timeCount
    private int chnageTimeCount = 0;
    //true 线程等待结束，10s内未结束的话，自动结束掉
    private boolean isProcessWaitFor;
    //线程等待结束，10s内未结束的话，自动结束掉
    private int processWaitForTime = 10;

    private void onTimeStart() {
        if (timer != null) {
            System.out.println(tag + "开始?已经在开始中");
            return;
        }
        timer = new Timer();
        System.out.println(tag + "开始");
        // 延迟0毫秒后，定时执行任务，之后每1000毫秒执行一次
        timer.schedule(new TimerTask() {
            public void run() {
                timeCount += 1;
                //&&&  调用process.waitFor后 10后超时自动结束 （防卡住）
                if (isProcessWaitFor) {
                    processWaitForTime -= 1;
                    setBack(CMD_RUN_LOADING, "", "结束到计时：" + processWaitForTime);
                    if (processWaitForTime <= 0) {
                        onTimeOutEnd(2);
                    }
                    return;
                }
                //&&& cmd输出日志，5分钟内 没有变化，自动结束 （防卡住）
                if (chnageOverCount != overCount) {
                    chnageOverCount = overCount;
                    chnageTimeCount = timeCount;
                }
                int count = (timeCount - chnageTimeCount);
                if (count > 10) {
                    setBack(CMD_RUN_LOADING, "", "" + count);
                }
                if (count > 5 * 60) {
                    //大于五分钟的时候 自动结束掉这个 cmd命令
                    onTimeOutEnd(1);
                }
                System.out.println(tag + ": " + timeCount);
            }
        }, 0, 1000);
    }

    private void onTimeEnd() {
        if (timer == null) {
            System.out.println(tag + "未实例化");
            return;
        }
        timer.cancel();
        timer = null;
        timeCount = 0;
        chnageOverCount = -1;
        chnageTimeCount = 0;
        processWaitForTime = 10;
        isProcessWaitFor = false;
        System.out.println(tag + ": 结束 " + timeCount);
    }
}
