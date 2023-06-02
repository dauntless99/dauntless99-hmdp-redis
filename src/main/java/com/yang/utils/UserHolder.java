package com.yang.utils;

import com.yang.domian.dto.UserDTO;

/**
 * <p>
 *  存储用户线程
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
public class UserHolder {
    private static final ThreadLocal<UserDTO> TL = new ThreadLocal<>();

    public static void saveUser(UserDTO user){
        TL.set(user);
    }

    public static UserDTO getUser(){
        return TL.get();
    }

    public static void removeUser(){
        TL.remove();
    }
}
