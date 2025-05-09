package cz.fi.muni.pa165.user.util;

import cz.fi.muni.pa165.user.data.Manager;

public class UserDataFactory {

    public static Manager createManager(String firstName, String lastName, String email) {
        return Manager.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .teamId(null)
                .build();
    }
}
