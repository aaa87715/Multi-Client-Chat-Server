package org.database;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MockDataBase {

    private static final Map<String, UserVo> REGISTERS = new ConcurrentHashMap<>();

    private MockDataBase() {
    }

    public static boolean isDuplicate(String name) {
        return REGISTERS.containsKey(name);
    }

    public static void saveUser(String name, UserVo userVo) {
        REGISTERS.put(name, userVo);
    }

    public static UserVo queryUser(String name) {
        return REGISTERS.get(name);
    }


}
