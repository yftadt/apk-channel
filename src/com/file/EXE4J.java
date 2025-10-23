package com.file;

import java.io.File;

public class EXE4J {
    /**
     * @return true  同级目录下有jre
     */
    public static boolean isExe4j() {
        String jrePath = new File("").getAbsolutePath() + "\\jre";
        return FileUtile.isExists(jrePath);
    }

    /**
     * @return true 有命令目录
     */
    public static boolean isCmdFile() {
        String cmdPath = new File("").getAbsolutePath() + "\\jre\\bin";
        return FileUtile.isExists(cmdPath);
    }

    /**
     * @return com.file 获取命目录
     */
    public static File getCmdFile() {
        String cmdPath = new File("").getAbsolutePath() + "\\jre\\bin";
        return new File(cmdPath);
    }
}
