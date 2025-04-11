package cz.fi.muni.pa165.data.model;

import cz.fi.muni.pa165.data.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Entity
@Table(name = "managers")
public class Manager extends BaseEntity implements Serializable {

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "user_name", nullable = false, unique = true)
    private String userName;

    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @OneToOne(mappedBy = "manager", cascade = CascadeType.ALL)
    @ToString.Exclude
    private Team team;

    public boolean equals(Object o) {
        if (!(o instanceof Manager manager)) return false;
        return Objects.equals(getEmail(), manager.getEmail());
    }

    public int hashCode() {
        return Objects.hashCode(getEmail());
    }
}