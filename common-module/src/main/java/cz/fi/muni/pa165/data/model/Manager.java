package cz.fi.muni.pa165.data.model;

import cz.fi.muni.pa165.data.enums.UserRole;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(of = "id")
public class Manager implements Serializable {

    private UUID id;

    private String firstName;

    private String lastName;

    private String userName;

    private String email;

    private UserRole role;

    private Team team;
}