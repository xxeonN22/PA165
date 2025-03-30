package cz.fi.muni.pa165.team.data.model;

import cz.fi.muni.pa165.team.data.enums.UserRole;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Setter
@Getter
public class Manager implements Serializable {

    private UUID id;
    private String firstName;
    private String lastName;
    private String userName;
    private String email;
    private UserRole role;
    private Team team;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Manager manager)) return false;
        return Objects.equals(getEmail(), manager.getEmail());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEmail());
    }

    @Override
    public String toString() {
        return "Manager{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", userName='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", team=" + (team != null ? team.getName() : "null") +
                '}';
    }
}
