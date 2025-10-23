package com.sign.listener;

/**
 * cmd命令 输出
 */
public interface CmdMsgable {
    //命令完成状态，命令输出结果
    void onCmdMsgable(int state, String res);

}
