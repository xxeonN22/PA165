package cz.fi.muni.pa165.data.model;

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
public class Manager implements Serializable {

    private Long id;

    private String firstName;

    private String lastName;

    private String userName;

    private String email;

    private UserRole role;

    private Team team;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Manager manager)) return false;
        return Objects.equals(getEmail(), manager.getEmail());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getEmail());
    }
}