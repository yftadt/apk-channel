package com.sign.listener;

/**
 * 连续命令接口
 */
public interface CmdLinkable {
    //命令完成状态，命令输出结果
    void onCmdState(int state, String res);

}
