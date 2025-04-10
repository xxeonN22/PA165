package cz.fi.muni.pa165.user.data.model;

import cz.fi.muni.pa165.data.enums.UserRole;
import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class User implements Serializable {

    private Long id;

    private String firstName;

    private String lastName;

    private String userName;

    private String email;

    private String password;

    private UserRole role;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof User user)) return false;
        return Objects.equals(getEmail(), user.getEmail());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getEmail());
    }
}