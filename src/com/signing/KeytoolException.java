package com.signing;

public class KeytoolException extends Exception {
    /** default serial uid */
    private static final long serialVersionUID = 1L;
    private String mJavaHome = null;
    private String mCommandLine = null;

    KeytoolException(String message) {
        super(message);
    }

    KeytoolException(String message, Throwable t) {
        super(message, t);
    }

    KeytoolException(String message, String javaHome, String commandLine) {
        super(message);

        mJavaHome = javaHome;
        mCommandLine = commandLine;
    }

    public String getJavaHome() {
        return mJavaHome;
    }

    public String getCommandLine() {
        return mCommandLine;
    }

}
