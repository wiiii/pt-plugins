package com.wiiii.pt.plugins.utils;

import com.wiiii.pt.plugins.entity.Users;

public class UserContext {

    private static final ThreadLocal<Users> userContext = ThreadLocal.withInitial(Users::new);

    public static Users get() {
        return userContext.get();
    }

    public static void set(Users context) {
        userContext.set(context);
    }

    public static void clear() {
        userContext.remove();
    }

}
