package org.database;

public class UserVo {

    private final String name;
    private final String pwd;
    private final String sid;
    private final String salt;


    public UserVo(String sid, String name, String pwd, String salt) {
        this.name = name;
        this.pwd = pwd;
        this.sid = sid;
        this.salt = salt;
    }


    public String getName() {
        return name;
    }


    public String getPwd() {
        return pwd;
    }

    public String getSid() {
        return sid;
    }

    public String getSalt() {
        return salt;
    }
}
